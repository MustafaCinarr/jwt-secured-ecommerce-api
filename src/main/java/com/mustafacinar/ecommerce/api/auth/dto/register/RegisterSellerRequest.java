package com.mustafacinar.ecommerce.api.auth.dto.register;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record RegisterSellerRequest(

        @NotBlank
        @Size(min = 3, max = 50)
        String username,

        @NotBlank
        @Size(min = 6, max = 100)
        String password,

        @NotBlank
        @Size(max = 100)
        String storeName,

        @NotBlank
        @Size(max = 100)
        String contactName,

        @NotBlank
        @Email
        @Size(max = 100)
        String email,

        @Size(max = 20)
        String phone
) {
}
