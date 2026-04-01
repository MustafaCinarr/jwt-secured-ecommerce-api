package com.mustafacinar.ecommerce.application.auth;

import com.mustafacinar.ecommerce.api.auth.dto.LoginRequest;
import com.mustafacinar.ecommerce.api.auth.dto.LoginResponse;
import com.mustafacinar.ecommerce.api.auth.dto.register.RegisterCustomerRequest;
import com.mustafacinar.ecommerce.api.auth.dto.register.RegisterSellerRequest;
import com.mustafacinar.ecommerce.domain.auth.AuthUser;
import com.mustafacinar.ecommerce.domain.auth.Role;
import com.mustafacinar.ecommerce.domain.cart.Cart;
import com.mustafacinar.ecommerce.domain.customer.Customer;
import com.mustafacinar.ecommerce.domain.seller.Seller;
import com.mustafacinar.ecommerce.infrastructure.persitence.AuthUserRepository;
import com.mustafacinar.ecommerce.infrastructure.persitence.CustomerRepository;
import com.mustafacinar.ecommerce.infrastructure.persitence.SellerRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final AuthUserRepository authUserRepository;
    private final CustomerRepository customerRepository;
    private final SellerRepository sellerRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    @Transactional
    public void registerCustomer(RegisterCustomerRequest req) {
        validateUsernameUniqueness(req.username());
        validateCustomerEmailUniqueness(req.email());

        AuthUser savedUser = createAuthUser(req.username(), req.password(), Role.CUSTOMER);

        Customer customer = new Customer();
        customer.setFirstName(req.firstName());
        customer.setLastName(req.lastName());
        customer.setEmail(req.email());
        customer.setAuthUser(savedUser);

        Cart cart = new Cart();
        customer.attachCart(cart);

        customerRepository.save(customer);
    }

    @Transactional
    public void registerSeller(RegisterSellerRequest req) {
        validateUsernameUniqueness(req.username());
        validateSellerEmailUniqueness(req.email());

        AuthUser savedUser = createAuthUser(req.username(), req.password(), Role.SELLER);

        Seller seller = new Seller();
        seller.setStoreName(req.storeName());
        seller.setContactName(req.contactName());
        seller.setEmail(req.email());
        seller.setPhone(req.phone());
        seller.setAuthUser(savedUser);

        sellerRepository.save(seller);
    }

    private AuthUser createAuthUser(String username, String rawPassword, Role role) {
        AuthUser user = new AuthUser();
        user.setUsername(username);
        user.setPasswordHash(passwordEncoder.encode(rawPassword));
        user.setRole(role);
        user.setEnabled(true);
        return authUserRepository.save(user);
    }

    private void validateUsernameUniqueness(String username) {
        if (authUserRepository.existsByUsername(username)) {
            throw new IllegalArgumentException("Username is already exists: " + username);
        }
    }

    private void validateCustomerEmailUniqueness(String email) {
        if (customerRepository.existsByEmail(email)) {
            throw new IllegalArgumentException("Customer email already exists: " + email);
        }
    }

    private void validateSellerEmailUniqueness(String email) {
        if (sellerRepository.existsByEmail(email)) {
            throw new IllegalArgumentException("Seller email already exists: " + email);
        }
    }

    @Transactional(readOnly = true)
    public LoginResponse login(LoginRequest req) {

        AuthUser user = authUserRepository.findByUsername(req.username())
                .orElseThrow(() -> new IllegalArgumentException("Invalid username or password"));

        if (!user.getEnabled()) {
            throw new IllegalStateException("User account is disabled");
        }

        boolean matches = passwordEncoder.matches(req.password(), user.getPasswordHash());

        if (!matches) {
            throw new IllegalArgumentException("Invalid username or password");
        }

        String token = jwtService.generateToken(user);

        return new LoginResponse(
                token,
                user.getRole().name()
        );
    }

    private boolean isBlank(String s) {
        return s == null ||  s.trim().isEmpty();
    }
}
