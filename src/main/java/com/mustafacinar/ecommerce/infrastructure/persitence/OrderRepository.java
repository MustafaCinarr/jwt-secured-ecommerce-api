package com.mustafacinar.ecommerce.infrastructure.persitence;

import com.mustafacinar.ecommerce.domain.order.Order;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface OrderRepository extends JpaRepository<Order,Long> {

    // Sipariş koduyla arama (GetOrderForCode)
    @EntityGraph(attributePaths = {"items"})
    Optional<Order> findByOrderCode(String orderCode);

    // Bir müşterinin tüm siparişleri (GetAllOrdersForCustomer)
    @EntityGraph(attributePaths = {"items"})
    List<Order> findAllByCustomerIdOrderByIdDesc(Long customerId);

}
