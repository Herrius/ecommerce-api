package com.enrique.ecommerce.cart;

import com.enrique.ecommerce.cart.dto.CartItemResponse;
import com.enrique.ecommerce.cart.dto.CartResponse;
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

    public CartService(CartRepository cartRepository, UserRepository userRepository) {
        this.cartRepository = cartRepository;
        this.userRepository = userRepository;
    }

    @Transactional
    public CartResponse getCart(String email) {
        return toResponse(getOrCreateCart(email));
    }

    // Cada usuario tiene a lo más un carrito; se crea perezosamente al primer acceso.
    Cart getOrCreateCart(String email) {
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
