package com.mustafacinar.ecommerce.api.customer.dto;

import jakarta.validation.constraints.NotBlank;

public record UpdateCustomerRequest(
        @NotBlank String firstName,
        @NotBlank String lastName,
        String phone
) {}
