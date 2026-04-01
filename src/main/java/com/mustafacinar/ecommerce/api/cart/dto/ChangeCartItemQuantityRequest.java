package com.mustafacinar.ecommerce.api.cart.dto;

import javax.swing.*;

public record ChangeCartItemQuantityRequest(
        Long customerId,
        Long productId,
        Action action
) {
    public enum Action { INC, DEC}
}
