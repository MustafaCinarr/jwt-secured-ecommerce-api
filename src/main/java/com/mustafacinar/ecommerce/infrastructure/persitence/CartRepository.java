package com.mustafacinar.ecommerce.infrastructure.persitence;

import com.mustafacinar.ecommerce.domain.cart.Cart;
import com.mustafacinar.ecommerce.domain.customer.Customer;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface CartRepository extends JpaRepository<Cart,Long> {

    // Cart + items (+product) birlikte gelsin
    @EntityGraph(attributePaths = {"items","items.product"})
    Optional<Cart> findByCustomerId(Long customerId);

}
