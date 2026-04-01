package com.mustafacinar.ecommerce.api.cart.dto;

import java.math.BigDecimal;
import java.util.List;

public record CartResponse(
        Long cartId,
        Long customerId,
        BigDecimal totalPrice,
        List<CartItemResponse> items
) {
}
