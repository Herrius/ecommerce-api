package com.enrique.ecommerce.order;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.when;

import com.enrique.ecommerce.cart.Cart;
import com.enrique.ecommerce.cart.CartService;
import com.enrique.ecommerce.common.ConflictException;
import com.enrique.ecommerce.user.UserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class OrderServiceTest {

    @Mock
    OrderRepository orderRepository;
    @Mock
    CartService cartService;
    @Mock
    UserRepository userRepository;
    @InjectMocks
    OrderService orderService;

    @Test
    void createOrder_conCarritoVacio_lanzaConflict() {
        when(cartService.getOrCreateCart("c@test.com")).thenReturn(new Cart(1L));
        assertThrows(ConflictException.class, () -> orderService.createOrder("c@test.com"));
    }
}
