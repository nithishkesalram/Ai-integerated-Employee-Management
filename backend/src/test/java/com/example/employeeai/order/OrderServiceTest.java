package com.example.employeeai.order;

import com.example.employeeai.order.dto.OrderItemRequest;
import com.example.employeeai.order.dto.OrderRequest;
import com.example.employeeai.order.dto.PaymentRequest;
import com.example.employeeai.product.Product;
import com.example.employeeai.product.ProductRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import java.math.BigDecimal;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@ActiveProfiles("test")
class OrderServiceTest {

    @Autowired
    private OrderService orderService;

    @Autowired
    private OrderRepository orderRepository;

    @Autowired
    private ProductRepository productRepository;

    @BeforeEach
    void cleanDatabase() {
        orderRepository.deleteAll();
        productRepository.deleteAll();
    }

    @Test
    void createOrderReducesStockAndCalculatesTotal() {
        Product product = product("AI-RAG-ADDON", "AI RAG Add-on", "250.00", 5);
        productRepository.save(product);

        var response = orderService.create(new OrderRequest(
                "Acme HR",
                "buyer@example.com",
                List.of(new OrderItemRequest(product.getId(), 2))
        ), "admin@example.com");

        Product updatedProduct = productRepository.findById(product.getId()).orElseThrow();

        assertThat(response.status()).isEqualTo(OrderStatus.CREATED);
        assertThat(response.paymentStatus()).isEqualTo(PaymentStatus.PENDING);
        assertThat(response.totalAmount()).isEqualByComparingTo("500.00");
        assertThat(updatedProduct.getStockQuantity()).isEqualTo(3);
    }

    @Test
    void paymentSimulationCanFailOrder() {
        Product product = product("MCP-TOOLS", "MCP Tools", "100.00", 5);
        productRepository.save(product);
        var order = orderService.create(new OrderRequest(
                "Acme HR",
                "buyer@example.com",
                List.of(new OrderItemRequest(product.getId(), 1))
        ), "admin@example.com");

        var payment = orderService.simulatePayment(order.id(), new PaymentRequest(PaymentMethod.FAIL_TEST, "force failure"));

        assertThat(payment.orderStatus()).isEqualTo(OrderStatus.PAYMENT_FAILED);
        assertThat(payment.paymentStatus()).isEqualTo(PaymentStatus.FAILED);
        assertThat(payment.paymentReference()).startsWith("PAY-");
    }

    private Product product(String sku, String name, String price, int stockQuantity) {
        Product product = new Product();
        product.setSku(sku);
        product.setName(name);
        product.setDescription(name + " test product");
        product.setPrice(new BigDecimal(price));
        product.setStockQuantity(stockQuantity);
        product.setActive(true);
        return product;
    }
}
