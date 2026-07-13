package com.example.employeeai.product;

import com.example.employeeai.product.dto.ProductRequest;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;

class ProductMapperTest {

    private final ProductMapper mapper = new ProductMapper();

    @Test
    void mapsProductRequestToResponseShape() {
        Product product = new Product();
        mapper.updateEntity(product, new ProductRequest(
                "hr-suite",
                "HR Suite",
                "Employee management subscription",
                new BigDecimal("4999.00"),
                12,
                null
        ));

        var response = mapper.toResponse(product);

        assertThat(response.sku()).isEqualTo("HR-SUITE");
        assertThat(response.name()).isEqualTo("HR Suite");
        assertThat(response.active()).isTrue();
        assertThat(response.stockQuantity()).isEqualTo(12);
    }
}
