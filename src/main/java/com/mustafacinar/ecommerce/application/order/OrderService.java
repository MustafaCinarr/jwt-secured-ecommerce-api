package com.mustafacinar.ecommerce.application.order;

import com.mustafacinar.ecommerce.api.order.dto.OrderItemResponse;
import com.mustafacinar.ecommerce.api.order.dto.OrderResponse;
import com.mustafacinar.ecommerce.domain.cart.Cart;
import com.mustafacinar.ecommerce.domain.cart.CartItem;
import com.mustafacinar.ecommerce.domain.order.Order;
import com.mustafacinar.ecommerce.domain.order.OrderItem;
import com.mustafacinar.ecommerce.domain.order.OrderStatus;
import com.mustafacinar.ecommerce.domain.product.Product;
import com.mustafacinar.ecommerce.infrastructure.persitence.CartRepository;
import com.mustafacinar.ecommerce.infrastructure.persitence.OrderRepository;
import com.mustafacinar.ecommerce.infrastructure.persitence.ProductRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class OrderService {

    private final CartRepository cartRepository;
    private final ProductRepository productRepository;
    private final OrderRepository orderRepository;

    /**
     * PlaceOrder = sepeti siparişe dönüştürür.
     * 1) Cart'ı getir
     * 2) Stock kontrol et
     * 3) Order + OrderItem oluştur (fiyat snapshot)
     * 4) Stok düş
     * 5) Sepeti boşalt
     */
    @Transactional
    public Order placeOrder(Long customerId) {

        // 1) Müşterinin cart'ını (items + product ile) çek
        Cart cart = cartRepository.findByCustomerId(customerId)
                .orElseThrow(() -> new IllegalArgumentException("Cart not found for customer: " + customerId));

        // 2) Sepet boşsa sipariş olmaz
        if (cart.getItems() == null || cart.getItems().isEmpty()) {
            throw new IllegalArgumentException("Cart is empty");
        }

        // 3) Önce stok kontrölü (sipariş başlamadan fail-fast)
        for (CartItem ci : cart.getItems()) {

            Long productId = ci.getProduct().getId();

            // Stock için kilitleyerek çekiyoruz
            Product p = productRepository.findByIdForUpdate(productId)
                    .orElseThrow(() -> new IllegalArgumentException("Product not found: " + productId));

            if (Boolean.FALSE.equals(p.getActive())) {
                throw new IllegalArgumentException("Product is not active: " + productId);
            }

            if (p.getStock() < ci.getQuantity()) {
                throw new IllegalArgumentException(
                        "Not enough stock. productId=" + productId +
                                " stock=" + p.getStock() +
                                " requested=" + ci.getQuantity()
                );
            }
        }

        // 4) Order oluştur
        Order order = new Order();
        order.setCustomer(cart.getCustomer());
        order.setOrderCode(UUID.randomUUID().toString()); // benzersiz sipariş kodu
        order.setStatus(OrderStatus.CREATED);

        // ÖNEMLI: Order entity içinde listesi null olmamalı.

        BigDecimal total = BigDecimal.ZERO;

        // 5) CartItem -> OrderItem dönüşümü
        for (CartItem ci : cart.getItems()) {

            Long productId = ci.getProduct().getId();

            // Ürünü tekrar kilitleyerek alıyoruz (stok düşerken tutarlılık)
            Product p = productRepository.findByIdForUpdate(productId)
                    .orElseThrow(() -> new IllegalArgumentException("Product not found: " + productId));

            int qty = ci.getQuantity();

            // Snapshot fiyat: sepete eklenirken kaydettiğin unitPrice
            BigDecimal unitPriceAtPurchase = ci.getUnitPrice();

            // Satır toplamı
            BigDecimal lineTotal = unitPriceAtPurchase.multiply(BigDecimal.valueOf(qty));

            // Order toplamı büyüt
            total = total.add(lineTotal);

            // Order toplamını büyüt
            OrderItem oi = new OrderItem();
            oi.setOrder(order);              // ilişki
            oi.setProduct(p);                // hangi ürün
            oi.setProductNameAtPurchase(p.getName()); // satın alma anındaki isim
            oi.setUnitPriceAtPurchase(unitPriceAtPurchase); // satın alma anındaki fiyat
            oi.setQuantity(qty);
            oi.setLineTotal(lineTotal);

            order.getItems().add(oi);

            // 6) Stok düş
            p.setStock(p.getStock() - qty);
            productRepository.save(p);
        }

        // 7) Order totalPrice set et
        order.setTotalPrice(total);

        // 8) Order kaydet (cascade varsa OrderItem'lar da gider)
        Order saved = orderRepository.save(order);

        // 9) Sepeti boşalt ve totalPrice'ı sıfırla
        cart.getItems().clear();
        cart.recalculateTotal(); // totalPrice = 0 olur
        cartRepository.save(cart);

        return saved;
    }

    public OrderResponse toResponse(Order order) {

        var items = order.getItems().stream()
                .map(i-> new OrderItemResponse(
                        i.getProductNameAtPurchase(),
                        i.getUnitPriceAtPurchase(),
                        i.getQuantity(),
                        i.getLineTotal()
                ))
                .toList();

        return new OrderResponse(
                order.getOrderCode(),
                order.getStatus().name(),
                order.getTotalPrice(),
                items
        );
    }

    @Transactional(readOnly = true)
    public OrderResponse getOrderForCode(String orderCode) {
        Order order = orderRepository.findByOrderCode(orderCode)
                .orElseThrow(() -> new IllegalArgumentException("Order not found: " + orderCode));
        return toResponse(order);
    }

    @Transactional(readOnly = true)
    public List<OrderResponse> getAllOrdersForCustomer(Long customerId) {
        return orderRepository.findAllByCustomerIdOrderByIdDesc(customerId).stream()
                .map(this::toResponse)
                .toList();
    }
}
