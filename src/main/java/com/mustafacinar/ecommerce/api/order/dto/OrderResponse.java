package com.mustafacinar.ecommerce.api.order.dto;

import java.math.BigDecimal;
import java.util.List;

public record OrderResponse(
        String orderCode,
        String status,
        BigDecimal totalPrice,
        List<OrderItemResponse> items
) {
}
