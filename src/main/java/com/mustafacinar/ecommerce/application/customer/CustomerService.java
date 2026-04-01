package com.mustafacinar.ecommerce.application.customer;

import com.mustafacinar.ecommerce.api.customer.dto.CustomerResponse;
import com.mustafacinar.ecommerce.api.customer.dto.UpdateCustomerRequest;
import com.mustafacinar.ecommerce.domain.cart.Cart;
import com.mustafacinar.ecommerce.domain.customer.Customer;
import com.mustafacinar.ecommerce.infrastructure.persitence.CustomerRepository;
import org.springframework.transaction.annotation.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class CustomerService {

    private final CustomerRepository customerRepository;

    public CustomerResponse updateMe(Long authUserId, UpdateCustomerRequest req) {
        Customer customer = customerRepository.findByAuthUserId(authUserId)
                .orElseThrow(() -> new IllegalArgumentException("Customer profile not found for authUserId=" + authUserId));

        customer.setFirstName(req.firstName());
        customer.setLastName(req.lastName());
        customer.setPhone(req.phone());

        Customer saved = customerRepository.save(customer);

        return new CustomerResponse(
                saved.getId(),
                saved.getFirstName(),
                saved.getLastName(),
                saved.getEmail(),
                saved.getPhone()
        );
    }
    @Transactional(readOnly = true)
    public CustomerResponse getMe(Long authUserId) {
        Customer c = customerRepository.findByAuthUserId(authUserId)
                .orElseThrow(()-> new IllegalArgumentException("Customer profile not found for authUserId=" + authUserId));

        return new CustomerResponse(
                c.getId(),
                c.getFirstName(),
                c.getLastName(),
                c.getEmail(),
                c.getPhone()
        );
    }

}
