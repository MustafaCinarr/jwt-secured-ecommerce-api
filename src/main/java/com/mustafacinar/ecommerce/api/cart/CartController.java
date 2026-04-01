package com.mustafacinar.ecommerce.api.cart;

import com.mustafacinar.ecommerce.api.cart.dto.AddCartItemRequest;
import com.mustafacinar.ecommerce.api.cart.dto.CartResponse;
import com.mustafacinar.ecommerce.api.cart.dto.ChangeCartItemQuantityRequest;
import com.mustafacinar.ecommerce.api.cart.dto.RemoveCartItemRequest;
import com.mustafacinar.ecommerce.api.cart.dto.UpdateCartItemQuantityRequest;
import com.mustafacinar.ecommerce.application.cart.CartService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/cart")
@RequiredArgsConstructor
public class CartController {

    private final CartService cartService;

    // GetCart
    @GetMapping("/customer/{customerId}")
    public CartResponse getCart(@PathVariable Long customerId) {
        return cartService.getCart(customerId);
    }

    // AddProductToCart
    @PostMapping("/items")
    public CartResponse addItem(@RequestBody @Valid AddCartItemRequest req) {
        return cartService.addProductToCart(req.customerId(), req.productId(), req.quantity());
    }

    // RemoveProductFromCart
    @DeleteMapping("/items")
    public CartResponse removeItem(@RequestBody @Valid RemoveCartItemRequest req) {
        return cartService.removeProductFromCart(req.customerId(), req.productId(), req.quantity());
    }

    // EmptyCart
    @PostMapping("/empty/{customerId}")
    public CartResponse empty(@PathVariable Long customerId) {
        return cartService.emptyCart(customerId);
    }

    @PatchMapping("/items/quantity")
    public void changeQuantity(@RequestBody ChangeCartItemQuantityRequest request) {
        cartService.changeItemQuantity(request.customerId(), request.productId(), request.action());
    }

    // UpdateCart (set exact quantity)
    @PutMapping("/items/quantity")
    public CartResponse updateQuantity(@RequestBody @Valid UpdateCartItemQuantityRequest request) {
        return cartService.updateItemQuantity(request.customerId(), request.productId(), request.quantity());
    }
}
