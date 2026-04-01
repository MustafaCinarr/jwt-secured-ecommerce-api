package com.mustafacinar.ecommerce.domain.order;

import com.mustafacinar.ecommerce.domain.base.BaseEntity;
import com.mustafacinar.ecommerce.domain.product.Product;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

@Getter
@Setter
@Entity
@Table(name = "order_items")
public class OrderItem extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "order_id", nullable = false)
    private Order order;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "product_id", nullable = false)
    private Product product;

    // Snapshot alanları (en kritik kısım)
    @Column(nullable = false, length = 120)
    private String productNameAtPurchase;

    @Column(nullable = false, precision = 19, scale = 2)
    private BigDecimal unitPriceAtPurchase;

    @Column(nullable = false)
    private Integer quantity;

    @Column(nullable = false, precision = 19, scale = 2)
    private BigDecimal lineTotal;

    private void recalculateLineTotal() {
        this.lineTotal = unitPriceAtPurchase.multiply(BigDecimal.valueOf(quantity));
    }
}
