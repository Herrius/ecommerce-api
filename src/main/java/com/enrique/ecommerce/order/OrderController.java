package com.enrique.ecommerce.order;

import com.enrique.ecommerce.order.dto.OrderResponse;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/v1/orders")
public class OrderController {

    private final OrderService orderService;

    public OrderController(OrderService orderService) {
        this.orderService = orderService;
    }

    // Crea la orden a partir del carrito del usuario (sub del JWT).
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public OrderResponse create(@AuthenticationPrincipal Jwt jwt) {
        return orderService.createOrder(jwt.getSubject());
    }

    @GetMapping
    public List<OrderResponse> list(@AuthenticationPrincipal Jwt jwt) {
        return orderService.listMyOrders(jwt.getSubject());
    }

    @GetMapping("/{id}")
    public OrderResponse get(@AuthenticationPrincipal Jwt jwt, @PathVariable Long id) {
        return orderService.getMyOrder(jwt.getSubject(), id);
    }

    // Pago (mock): el cliente confirma su propia orden, PENDIENTE -> PAGADA.
    @PostMapping("/{id}/pay")
    public OrderResponse pay(@AuthenticationPrincipal Jwt jwt, @PathVariable Long id) {
        return orderService.pay(jwt.getSubject(), id);
    }
}
