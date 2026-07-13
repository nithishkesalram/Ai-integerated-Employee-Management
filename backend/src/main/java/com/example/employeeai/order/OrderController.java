package com.example.employeeai.order;

import com.example.employeeai.order.dto.OrderMetricsResponse;
import com.example.employeeai.order.dto.OrderRequest;
import com.example.employeeai.order.dto.OrderResponse;
import com.example.employeeai.order.dto.PaymentRequest;
import com.example.employeeai.order.dto.PaymentResponse;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/orders")
public class OrderController {

    private final OrderService orderService;

    public OrderController(OrderService orderService) {
        this.orderService = orderService;
    }

    @GetMapping
    public Page<OrderResponse> search(@RequestParam(required = false) OrderStatus status,
                                      @RequestParam(required = false) PaymentStatus paymentStatus,
                                      @PageableDefault(size = 10, sort = "createdAt") Pageable pageable) {
        return orderService.search(status, paymentStatus, pageable);
    }

    @GetMapping("/metrics")
    public OrderMetricsResponse metrics() {
        return orderService.metrics();
    }

    @GetMapping("/{id}")
    public OrderResponse get(@PathVariable Long id) {
        return orderService.get(id);
    }

    @PostMapping
    public OrderResponse create(@Valid @RequestBody OrderRequest request, Authentication authentication) {
        return orderService.create(request, authentication.getName());
    }

    @PostMapping("/{id}/payments/simulate")
    public PaymentResponse simulatePayment(@PathVariable Long id, @Valid @RequestBody PaymentRequest request) {
        return orderService.simulatePayment(id, request);
    }

    @PostMapping("/{id}/cancel")
    @PreAuthorize("hasAnyRole('ADMIN','HR')")
    public OrderResponse cancel(@PathVariable Long id) {
        return orderService.cancel(id);
    }

    @PostMapping("/{id}/fulfill")
    @PreAuthorize("hasAnyRole('ADMIN','HR')")
    public OrderResponse fulfill(@PathVariable Long id) {
        return orderService.fulfill(id);
    }
}
