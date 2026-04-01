package com.mustafacinar.ecommerce.api.order.dto;

import java.math.BigDecimal;

public record OrderItemResponse(
        String productName,
        BigDecimal unitPrice,
        Integer quantity,
        BigDecimal lineTotal
) {
}
