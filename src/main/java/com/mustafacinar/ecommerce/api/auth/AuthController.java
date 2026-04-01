package com.mustafacinar.ecommerce.api.auth;

import com.mustafacinar.ecommerce.api.auth.dto.LoginRequest;
import com.mustafacinar.ecommerce.api.auth.dto.LoginResponse;
import com.mustafacinar.ecommerce.api.auth.dto.register.RegisterCustomerRequest;
import com.mustafacinar.ecommerce.api.auth.dto.register.RegisterSellerRequest;
import com.mustafacinar.ecommerce.application.auth.AuthService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor

public class AuthController {

    private final AuthService authService;

    @PostMapping("/register/customer")
    public void registerCustomer(@RequestBody @Valid RegisterCustomerRequest req) {
        authService.registerCustomer(req);
    }

    @PostMapping("/register/seller")
    public void registerSeller(@RequestBody @Valid RegisterSellerRequest req) {
        authService.registerSeller(req);
    }

    @PostMapping("/login")
    public LoginResponse login(@RequestBody @Valid LoginRequest request) {
        return authService.login(request);
    }
}
