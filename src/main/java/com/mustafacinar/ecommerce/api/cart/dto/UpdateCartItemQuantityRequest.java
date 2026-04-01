package com.mustafacinar.ecommerce.api.cart.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

public record UpdateCartItemQuantityRequest(
        @NotNull Long customerId,
        @NotNull Long productId,
        @NotNull @Min(1) Integer quantity
) {
}
