package com.example.employeeai.order;

import com.example.employeeai.events.DomainEvent;
import com.example.employeeai.events.DomainEventPublisher;
import com.example.employeeai.exception.ApiException;
import com.example.employeeai.order.dto.OrderItemRequest;
import com.example.employeeai.order.dto.OrderMetricsResponse;
import com.example.employeeai.order.dto.OrderRequest;
import com.example.employeeai.order.dto.OrderResponse;
import com.example.employeeai.order.dto.PaymentRequest;
import com.example.employeeai.order.dto.PaymentResponse;
import com.example.employeeai.payment.PaymentSimulationService;
import com.example.employeeai.product.Product;
import com.example.employeeai.product.ProductRepository;
import jakarta.persistence.criteria.Predicate;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;

@Service
@Transactional
public class OrderService {

    private static final Logger log = LoggerFactory.getLogger(OrderService.class);
    private static final DateTimeFormatter ORDER_TIME_FORMAT = DateTimeFormatter.ofPattern("yyyyMMddHHmmss");

    private final OrderRepository orderRepository;
    private final ProductRepository productRepository;
    private final OrderMapper orderMapper;
    private final PaymentSimulationService paymentSimulationService;
    private final DomainEventPublisher eventPublisher;

    public OrderService(OrderRepository orderRepository,
                        ProductRepository productRepository,
                        OrderMapper orderMapper,
                        PaymentSimulationService paymentSimulationService,
                        DomainEventPublisher eventPublisher) {
        this.orderRepository = orderRepository;
        this.productRepository = productRepository;
        this.orderMapper = orderMapper;
        this.paymentSimulationService = paymentSimulationService;
        this.eventPublisher = eventPublisher;
    }

    @Transactional(readOnly = true)
    public Page<OrderResponse> search(OrderStatus status, PaymentStatus paymentStatus, Pageable pageable) {
        return orderRepository.findAll(specification(status, paymentStatus), pageable)
                .map(orderMapper::toResponse);
    }

    @Transactional(readOnly = true)
    public OrderResponse get(Long id) {
        return orderMapper.toResponse(findWithItems(id));
    }

    @CacheEvict(cacheNames = "productCatalog", allEntries = true)
    public OrderResponse create(OrderRequest request, String createdByEmail) {
        CustomerOrder order = new CustomerOrder();
        order.setOrderNumber(nextOrderNumber());
        order.setCustomerName(request.customerName().trim());
        order.setCustomerEmail(request.customerEmail().trim().toLowerCase(Locale.ROOT));
        order.setCreatedByEmail(createdByEmail);

        BigDecimal total = BigDecimal.ZERO;
        for (OrderItemRequest itemRequest : request.items()) {
            Product product = productRepository.findByIdForUpdate(itemRequest.productId())
                    .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Product not found"));
            if (!product.isActive()) {
                throw new ApiException(HttpStatus.BAD_REQUEST, "Product is inactive: " + product.getSku());
            }
            if (product.getStockQuantity() < itemRequest.quantity()) {
                throw new ApiException(HttpStatus.CONFLICT, "Not enough stock for " + product.getSku());
            }

            product.setStockQuantity(product.getStockQuantity() - itemRequest.quantity());
            product.touch();

            OrderItem item = new OrderItem();
            item.setProduct(product);
            item.setProductSku(product.getSku());
            item.setProductName(product.getName());
            item.setQuantity(itemRequest.quantity());
            item.setUnitPrice(product.getPrice());
            item.setLineTotal(product.getPrice().multiply(BigDecimal.valueOf(itemRequest.quantity())));
            order.addItem(item);
            total = total.add(item.getLineTotal());
        }

        order.setTotalAmount(total);
        CustomerOrder saved = orderRepository.save(order);
        publish("ORDER_CREATED", saved, Map.of("totalAmount", saved.getTotalAmount(), "createdBy", createdByEmail));
        log.info("Created order {} with total {}", saved.getOrderNumber(), saved.getTotalAmount());
        return orderMapper.toResponse(saved);
    }

    public PaymentResponse simulatePayment(Long id, PaymentRequest request) {
        CustomerOrder order = findWithItems(id);
        if (order.getPaymentStatus() == PaymentStatus.PAID) {
            throw new ApiException(HttpStatus.CONFLICT, "Order is already paid");
        }
        if (order.getStatus() == OrderStatus.CANCELLED || order.getStatus() == OrderStatus.FULFILLED) {
            throw new ApiException(HttpStatus.CONFLICT, "Order cannot be paid in status " + order.getStatus());
        }

        PaymentSimulationService.PaymentResult result = paymentSimulationService.simulate(order, request);
        order.setPaymentReference(result.reference());
        if (result.approved()) {
            order.setStatus(OrderStatus.PAID);
            order.setPaymentStatus(PaymentStatus.PAID);
            publish("PAYMENT_SUCCEEDED", order, Map.of("paymentReference", result.reference(), "method", request.paymentMethod()));
        } else {
            order.setStatus(OrderStatus.PAYMENT_FAILED);
            order.setPaymentStatus(PaymentStatus.FAILED);
            publish("PAYMENT_FAILED", order, Map.of("paymentReference", result.reference(), "method", request.paymentMethod()));
        }
        order.touch();
        CustomerOrder saved = orderRepository.save(order);
        return new PaymentResponse(saved.getId(), saved.getOrderNumber(), saved.getStatus(),
                saved.getPaymentStatus(), saved.getPaymentReference(), result.message());
    }

    @CacheEvict(cacheNames = "productCatalog", allEntries = true)
    public OrderResponse cancel(Long id) {
        CustomerOrder order = findWithItems(id);
        if (order.getStatus() == OrderStatus.FULFILLED) {
            throw new ApiException(HttpStatus.CONFLICT, "Fulfilled orders cannot be cancelled");
        }
        if (order.getStatus() == OrderStatus.CANCELLED) {
            return orderMapper.toResponse(order);
        }
        for (OrderItem item : order.getItems()) {
            if (item.getProduct() != null) {
                Product product = productRepository.findByIdForUpdate(item.getProduct().getId())
                        .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Product not found"));
                product.setStockQuantity(product.getStockQuantity() + item.getQuantity());
                product.touch();
            }
        }
        order.setStatus(OrderStatus.CANCELLED);
        if (order.getPaymentStatus() == PaymentStatus.PAID) {
            order.setPaymentStatus(PaymentStatus.REFUNDED);
        }
        order.touch();
        publish("ORDER_CANCELLED", order, Map.of("paymentStatus", order.getPaymentStatus()));
        return orderMapper.toResponse(orderRepository.save(order));
    }

    public OrderResponse fulfill(Long id) {
        CustomerOrder order = findWithItems(id);
        if (order.getPaymentStatus() != PaymentStatus.PAID) {
            throw new ApiException(HttpStatus.CONFLICT, "Only paid orders can be fulfilled");
        }
        order.setStatus(OrderStatus.FULFILLED);
        order.touch();
        publish("ORDER_FULFILLED", order, Map.of("paymentReference", order.getPaymentReference()));
        return orderMapper.toResponse(orderRepository.save(order));
    }

    @Transactional(readOnly = true)
    public OrderMetricsResponse metrics() {
        List<CustomerOrder> orders = orderRepository.findAll();
        long paid = orders.stream().filter(order -> order.getPaymentStatus() == PaymentStatus.PAID).count();
        long pending = orders.stream().filter(order -> order.getPaymentStatus() == PaymentStatus.PENDING).count();
        long failed = orders.stream().filter(order -> order.getPaymentStatus() == PaymentStatus.FAILED).count();
        BigDecimal revenue = orders.stream()
                .filter(order -> order.getPaymentStatus() == PaymentStatus.PAID)
                .map(CustomerOrder::getTotalAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        return new OrderMetricsResponse(orders.size(), paid, pending, failed, revenue);
    }

    private CustomerOrder findWithItems(Long id) {
        return orderRepository.findWithItemsById(id)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Order not found"));
    }

    private Specification<CustomerOrder> specification(OrderStatus status, PaymentStatus paymentStatus) {
        return (root, criteriaQuery, cb) -> {
            List<Predicate> predicates = new ArrayList<>();
            if (status != null) {
                predicates.add(cb.equal(root.get("status"), status));
            }
            if (paymentStatus != null) {
                predicates.add(cb.equal(root.get("paymentStatus"), paymentStatus));
            }
            return cb.and(predicates.toArray(Predicate[]::new));
        };
    }

    private String nextOrderNumber() {
        return "ORD-" + LocalDateTime.now().format(ORDER_TIME_FORMAT) + "-"
                + UUID.randomUUID().toString().substring(0, 6).toUpperCase(Locale.ROOT);
    }

    private void publish(String type, CustomerOrder order, Map<String, Object> payload) {
        eventPublisher.publish(new DomainEvent(type, "ORDER", order.getOrderNumber(), Instant.now(), payload));
    }
}
