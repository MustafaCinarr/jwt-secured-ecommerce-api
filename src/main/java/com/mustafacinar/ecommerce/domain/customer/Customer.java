package com.mustafacinar.ecommerce.domain.customer;

import com.mustafacinar.ecommerce.domain.auth.AuthUser;
import com.mustafacinar.ecommerce.domain.base.BaseEntity;
import com.mustafacinar.ecommerce.domain.cart.Cart;
import com.mustafacinar.ecommerce.domain.order.Order;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.util.ArrayList;
import java.util.List;

@Getter
@Setter
@Entity
@Table(name = "customers")
public class Customer extends BaseEntity {

    @Column(nullable = false, length = 80)
    private String firstName;

    @Column(nullable = false, length = 80)
    private String lastName;

    @Column(nullable = false, length = 80)
    private String email;

    @Column(length = 30)
    private String phone;

    @OneToOne(mappedBy = "customer", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    private Cart cart;

    @OneToMany(mappedBy = "customer", cascade = CascadeType.ALL, orphanRemoval = false)
    private List<Order> orders = new ArrayList<>();

    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "auth_user_id", nullable = false, unique = true)
    private AuthUser authUser;

    public void attachCart(Cart cart) {
        this.cart = cart;
        cart.setCustomer(this);
    }
}
