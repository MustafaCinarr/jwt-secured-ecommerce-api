package com.mustafacinar.ecommerce.domain.seller;

import com.mustafacinar.ecommerce.domain.auth.AuthUser;
import com.mustafacinar.ecommerce.domain.base.BaseEntity;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

@Entity
@Table(name = "sellers")
@Getter
@Setter
public class Seller extends BaseEntity {

    @Column(nullable = false)
    private String storeName;

    @Column(nullable = false)
    private String contactName;

    @Column(nullable = false, unique = true)
    private String email;

    private String phone;

    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(
            name = "auth_user_id",
            nullable = false,
            unique = true,
            foreignKey = @ForeignKey(name = "fk_seller_auth_user")
    )
    private AuthUser authUser;

}
