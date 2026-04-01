package com.mustafacinar.ecommerce.api.auth.dto;

public record LoginResponse(
        String token,
        String role
) {
}
