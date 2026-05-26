package com.enrique.ecommerce.cart;

import com.enrique.ecommerce.cart.dto.CartItemResponse;
import com.enrique.ecommerce.cart.dto.CartResponse;
import com.enrique.ecommerce.catalog.Product;
import com.enrique.ecommerce.catalog.ProductRepository;
import com.enrique.ecommerce.common.ConflictException;
import com.enrique.ecommerce.common.NotFoundException;
import com.enrique.ecommerce.user.UserNotFoundException;
import com.enrique.ecommerce.user.UserRepository;
import java.math.BigDecimal;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class CartService {

    private final CartRepository cartRepository;
    private final UserRepository userRepository;
    private final ProductRepository productRepository;

    public CartService(CartRepository cartRepository, UserRepository userRepository,
                       ProductRepository productRepository) {
        this.cartRepository = cartRepository;
        this.userRepository = userRepository;
        this.productRepository = productRepository;
    }

    @Transactional
    public CartResponse getCart(String email) {
        return toResponse(getOrCreateCart(email));
    }

    @Transactional
    public CartResponse addItem(String email, Long productId, int quantity) {
        Cart cart = getOrCreateCart(email);
        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new NotFoundException("Producto no encontrado: " + productId));
        CartItem existing = findItem(cart, productId);
        // Si el producto ya está en el carrito, sumamos a lo que había.
        int newQuantity = (existing != null ? existing.getQuantity() : 0) + quantity;
        ensureStock(product, newQuantity);
        if (existing != null) {
            existing.setQuantity(newQuantity);
        } else {
            cart.getItems().add(new CartItem(cart, product, quantity)); // cascade persiste
        }
        return toResponse(cart);
    }

    @Transactional
    public CartResponse updateItem(String email, Long productId, int quantity) {
        Cart cart = getOrCreateCart(email);
        CartItem item = findItem(cart, productId);
        if (item == null) {
            throw new NotFoundException("El producto " + productId + " no está en el carrito");
        }
        ensureStock(item.getProduct(), quantity);
        item.setQuantity(quantity);
        return toResponse(cart);
    }

    @Transactional
    public CartResponse removeItem(String email, Long productId) {
        Cart cart = getOrCreateCart(email);
        CartItem item = findItem(cart, productId);
        if (item != null) {
            cart.getItems().remove(item); // orphanRemoval lo borra de la BD
        }
        return toResponse(cart);
    }

    private CartItem findItem(Cart cart, Long productId) {
        return cart.getItems().stream()
                .filter(ci -> ci.getProduct().getId().equals(productId))
                .findFirst()
                .orElse(null);
    }

    private void ensureStock(Product product, int requestedQuantity) {
        if (requestedQuantity > product.getStock()) {
            throw new ConflictException("Stock insuficiente para '" + product.getName()
                    + "': disponible " + product.getStock() + ", solicitado " + requestedQuantity);
        }
    }

    // Cada usuario tiene a lo más un carrito; se crea perezosamente al primer acceso.
    // public: OrderService lo reutiliza para tomar el carrito al crear la orden.
    public Cart getOrCreateCart(String email) {
        Long userId = userRepository.findByEmail(email)
                .orElseThrow(() -> new UserNotFoundException(email))
                .getId();
        return cartRepository.findByUserId(userId)
                .orElseGet(() -> cartRepository.save(new Cart(userId)));
    }

    CartResponse toResponse(Cart cart) {
        List<CartItemResponse> items = cart.getItems().stream().map(ci -> {
            BigDecimal unitPrice = ci.getProduct().getPrice();
            BigDecimal lineTotal = unitPrice.multiply(BigDecimal.valueOf(ci.getQuantity()));
            return new CartItemResponse(ci.getProduct().getId(), ci.getProduct().getName(),
                    unitPrice, ci.getQuantity(), lineTotal);
        }).toList();
        BigDecimal total = items.stream()
                .map(CartItemResponse::lineTotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        return new CartResponse(cart.getId(), items, total);
    }
}
