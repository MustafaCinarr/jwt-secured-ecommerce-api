package com.mustafacinar.ecommerce.application.cart;
import com.mustafacinar.ecommerce.api.cart.dto.ChangeCartItemQuantityRequest.Action;
import com.mustafacinar.ecommerce.api.cart.dto.CartItemResponse;
import com.mustafacinar.ecommerce.api.cart.dto.CartResponse;
import com.mustafacinar.ecommerce.domain.cart.Cart;
import com.mustafacinar.ecommerce.domain.cart.CartItem;
import com.mustafacinar.ecommerce.domain.customer.Customer;
import com.mustafacinar.ecommerce.domain.product.Product;
import com.mustafacinar.ecommerce.infrastructure.persitence.CartRepository;
import com.mustafacinar.ecommerce.infrastructure.persitence.CustomerRepository;
import com.mustafacinar.ecommerce.infrastructure.persitence.ProductRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class CartService {

    private final CartRepository cartRepository;
    private final CustomerRepository customerRepository;
    private final ProductRepository productRepository;

    @Transactional
    public CartResponse getCart(Long customerId) {
        Cart cart = cartRepository.findByCustomerId(customerId)
                .orElseGet(() -> createCartIfMissing(customerId));
        return toResponse(cart);
    }

    @Transactional
    public CartResponse addProductToCart(Long customerId, Long productId, int quantity) {
        if (quantity <= 0) throw new IllegalArgumentException("quantity must be >= 1");

        Cart cart = cartRepository.findByCustomerId(customerId)
                .orElseGet(() -> createCartIfMissing(customerId));

        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new IllegalArgumentException("Product not found: " + productId));

        if (Boolean.FALSE.equals(product.getActive())) {
            throw new IllegalArgumentException("Product is not active: " + productId);
        }

        // Sepete eklerken de stok kontrolü yapalım (daha düzgün UX)
        int currentQty = cart.getItems().stream()
                .filter(i->i.getProduct().getId().equals(productId))
                .map(CartItem::getQuantity)
                .findFirst()
                .orElse(0);

        int newQty = currentQty + quantity;
        if (product.getStock() < newQty) {
            throw new IllegalArgumentException("Not enough stock. Stock=" + product.getStock() + ", requested=" + newQty);
        }

        Optional<CartItem> existing = cart.getItems().stream()
                .filter(i-> i.getProduct().getId().equals(productId))
                .findFirst();

        if (existing.isPresent()) {
            CartItem item = existing.get();
            item.setQuantity(newQty);
            // Sepette fiyat sabitlemek istiyorsan unitPrice aynı kalsın; burada değiştirmiyoruz.
        } else {
            CartItem item = new CartItem();
            item.setCart(cart);
            item.setProduct(product);
            item.setQuantity(quantity);
            item.setUnitPrice(product.getPrice());
            cart.getItems().add(item);
        }

        cart.recalculateTotal();
        Cart saved = cartRepository.save(cart);
        return toResponse(saved);
    }

    @Transactional
    public CartResponse removeProductFromCart(Long customerId, Long productId, int quantity) {
        if (quantity <= 0) throw new IllegalArgumentException("quantity must be >= 1");

        Cart cart = cartRepository.findByCustomerId(customerId)
                .orElseThrow(() -> new IllegalArgumentException("Cart not found for customer:" + customerId));

        CartItem item = cart.getItems().stream()
                .filter(i->i.getProduct().getId().equals(productId))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Product not in cart: " + productId));

        int newQty = item.getQuantity() - quantity;

        if (newQty > 0) {
            item.setQuantity(newQty);
        } else {
            cart.getItems().remove(item); // orphanRemoval=true ise DB'den de silinir
        }

        cart.recalculateTotal();
        Cart saved = cartRepository.save(cart);
        return toResponse(saved);
    }

    @Transactional
    public CartResponse emptyCart(Long customerId) {
        Cart cart = cartRepository.findByCustomerId(customerId)
                .orElseThrow(() -> new IllegalArgumentException("Cart not found for customer: " + customerId));

        cart.getItems().clear();
        cart.recalculateTotal();

        Cart saved = cartRepository.save(cart);
        return toResponse(saved);
    }

    //---------------------helpers-------------------------------------

    private Cart createCartIfMissing(long customerId) {
        Customer customer = customerRepository.findById(customerId)
                .orElseThrow(()-> new IllegalArgumentException("Customer not found: " + customerId));

        if (customer.getCart() != null) {
            // bazen customer üzerinden cart var ama repo query bulamamış olabilir
            return customer.getCart();
        }

        Cart cart = new Cart();
        customer.attachCart(cart);
        customerRepository.save(customer);
        return cart;
    }

    private CartResponse toResponse(Cart cart) {
        var items = cart.getItems().stream()
                .map(i->new CartItemResponse(
                        i.getProduct().getId(),
                        i.getProduct().getName(),
                        i.getUnitPrice(),
                        i.getQuantity(),
                        i.getLineTotal()
                ))
                .toList();

        return new CartResponse(
                cart.getId(),
                cart.getCustomer().getId(),
                cart.getTotalPrice(),
                items
        );
    }

    @Transactional
    public CartResponse changeItemQuantity(Long customerId, Long productId, Action action) {

        Cart cart = cartRepository.findByCustomerId(customerId)
                .orElseThrow(() -> new IllegalArgumentException("Cart not found for customer:" + customerId));

        CartItem item = cart.getItems().stream()
                .filter(i->i.getProduct().getId().equals(productId))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Product not in cart: " + productId));

        if (action == Action.INC) {
            // Stok kontrol (race condition'a daha dayanıklı olsun diye kilitleyerek)
            Product p = productRepository.findByIdForUpdate(productId)
                    .orElseThrow(() -> new IllegalArgumentException("Product not found: " + productId));

            if (Boolean.FALSE.equals(p.getActive())) {
                throw new IllegalArgumentException("Product is not active: " + productId);
            }

            int newQty = item.getQuantity() + 1;

            if (p.getStock() < newQty) {
                throw new IllegalArgumentException(
                        "Not enough stock. productId=" + productId +
                        " stock=" + p.getStock() +
                        " requested=" + newQty
                );
            }

            item.setQuantity(newQty);

        }else { //DEC
            if (item.getQuantity() <= 1) {
                throw new IllegalArgumentException(
                        "Quantity cannot be decrased below 1. Use remove endpoint to delete the item."
                );
            }
            item.setQuantity(item.getQuantity()-1);
        }

        // Sepet toplamını güncelle ve kaydet
        cart.recalculateTotal();
        Cart saved = cartRepository.save(cart);
        return toResponse(saved);
    }

    @Transactional
    public CartResponse updateItemQuantity(Long customerId, Long productId, int quantity) {
        if (quantity <= 0) throw new IllegalArgumentException("quantity must be >= 1");

        Cart cart = cartRepository.findByCustomerId(customerId)
                .orElseThrow(() -> new IllegalArgumentException("Cart not found for customer:" + customerId));

        CartItem item = cart.getItems().stream()
                .filter(i -> i.getProduct().getId().equals(productId))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Product not in cart: " + productId));

        Product p = productRepository.findByIdForUpdate(productId)
                .orElseThrow(() -> new IllegalArgumentException("Product not found: " + productId));

        if (Boolean.FALSE.equals(p.getActive())) {
            throw new IllegalArgumentException("Product is not active: " + productId);
        }

        if (p.getStock() < quantity) {
            throw new IllegalArgumentException(
                    "Not enough stock. productId=" + productId +
                            " stock=" + p.getStock() +
                            " requested=" + quantity
            );
        }

        item.setQuantity(quantity);

        cart.recalculateTotal();
        Cart saved = cartRepository.save(cart);
        return toResponse(saved);
    }
}
