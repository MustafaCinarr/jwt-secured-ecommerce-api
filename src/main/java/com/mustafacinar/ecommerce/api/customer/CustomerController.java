package com.mustafacinar.ecommerce.api.customer;

import com.mustafacinar.ecommerce.api.customer.dto.CustomerResponse;
import com.mustafacinar.ecommerce.api.customer.dto.UpdateCustomerRequest;
import com.mustafacinar.ecommerce.application.customer.CustomerService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/customers")
@RequiredArgsConstructor
public class CustomerController {

    private final CustomerService customerService;

    @GetMapping("/me")
    public CustomerResponse me(@AuthenticationPrincipal Object principal) {
        Long authUserId = requireAuthUserId(principal);
        return customerService.getMe(authUserId);
    }

    @PutMapping("/me")
    public CustomerResponse updateMe(@AuthenticationPrincipal Object principal,
                                     @RequestBody @Valid UpdateCustomerRequest req) {
        Long authUserId = requireAuthUserId(principal);
        return customerService.updateMe(authUserId, req);
    }

    private Long requireAuthUserId(Object principal) {
        if (principal == null) throw new IllegalStateException("Unauthenticated");
        return Long.valueOf(String.valueOf(principal));
    }
}
