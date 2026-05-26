package com.enrique.ecommerce.cart;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import com.enrique.ecommerce.catalog.Product;
import com.enrique.ecommerce.catalog.ProductRepository;
import com.enrique.ecommerce.common.ConflictException;
import com.enrique.ecommerce.user.User;
import com.enrique.ecommerce.user.UserRepository;
import java.math.BigDecimal;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class CartServiceTest {

    @Mock
    CartRepository cartRepository;
    @Mock
    UserRepository userRepository;
    @Mock
    ProductRepository productRepository;
    @InjectMocks
    CartService cartService;

    @Test
    void addItem_conStockInsuficiente_lanzaConflict() {
        User user = mock(User.class);
        when(user.getId()).thenReturn(1L);
        when(userRepository.findByEmail("c@test.com")).thenReturn(Optional.of(user));
        when(cartRepository.findByUserId(1L)).thenReturn(Optional.of(new Cart(1L)));
        Product product = new Product("ThinkPad", null, new BigDecimal("1200.00"), 2, null);
        when(productRepository.findById(10L)).thenReturn(Optional.of(product));

        // Pide 5 con stock 2 -> debe rechazar.
        assertThrows(ConflictException.class, () -> cartService.addItem("c@test.com", 10L, 5));
    }
}
