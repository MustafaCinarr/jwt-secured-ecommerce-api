package com.mustafacinar.ecommerce.infrastructure.persitence;

import com.mustafacinar.ecommerce.domain.seller.Seller;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface SellerRepository extends JpaRepository<Seller, Long> {

    Optional<Seller> findByAuthUserId(Long authUserId);

    boolean existsByEmail(String email);
}
