package com.mustafacinar.ecommerce.infrastructure.persitence;

import com.mustafacinar.ecommerce.domain.customer.Customer;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface CustomerRepository extends JpaRepository<Customer,Long> {

    Optional<Customer> findByAuthUserId(Long authUserId);

    boolean existsByEmail(String email);
}
