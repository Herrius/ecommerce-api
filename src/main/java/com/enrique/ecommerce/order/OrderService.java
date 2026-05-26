package com.enrique.ecommerce.order;

import com.enrique.ecommerce.cart.Cart;
import com.enrique.ecommerce.cart.CartItem;
import com.enrique.ecommerce.cart.CartService;
import com.enrique.ecommerce.catalog.Product;
import com.enrique.ecommerce.common.ConflictException;
import com.enrique.ecommerce.common.NotFoundException;
import com.enrique.ecommerce.order.dto.OrderItemResponse;
import com.enrique.ecommerce.order.dto.OrderResponse;
import com.enrique.ecommerce.user.UserNotFoundException;
import com.enrique.ecommerce.user.UserRepository;
import java.math.BigDecimal;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class OrderService {

    private final OrderRepository orderRepository;
    private final CartService cartService;
    private final UserRepository userRepository;

    public OrderService(OrderRepository orderRepository, CartService cartService, UserRepository userRepository) {
        this.orderRepository = orderRepository;
        this.cartService = cartService;
        this.userRepository = userRepository;
    }

    @Transactional
    public OrderResponse createOrder(String email) {
        Cart cart = cartService.getOrCreateCart(email);
        if (cart.getItems().isEmpty()) {
            throw new ConflictException("El carrito está vacío");
        }
        Order order = new Order(cart.getUserId());
        BigDecimal total = BigDecimal.ZERO;
        for (CartItem ci : cart.getItems()) {
            Product product = ci.getProduct();
            int qty = ci.getQuantity();
            // Re-validamos stock al confirmar (pudo cambiar desde que se agregó al carrito).
            if (product.getStock() < qty) {
                throw new ConflictException("Stock insuficiente para '" + product.getName()
                        + "': disponible " + product.getStock() + ", solicitado " + qty);
            }
            product.setStock(product.getStock() - qty); // descuenta (optimistic lock via @Version)
            // Snapshot: guardamos nombre y precio del momento en el OrderItem.
            order.addItem(new OrderItem(order, product.getId(), product.getName(), product.getPrice(), qty));
            total = total.add(product.getPrice().multiply(BigDecimal.valueOf(qty)));
        }
        order.setTotal(total);
        Order saved = orderRepository.save(order);
        cart.getItems().clear(); // vacía el carrito (orphanRemoval borra los CartItem)
        return toResponse(saved);
    }

    @Transactional(readOnly = true)
    public List<OrderResponse> listMyOrders(String email) {
        return orderRepository.findByUserIdOrderByCreatedAtDesc(userId(email)).stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public OrderResponse getMyOrder(String email, Long id) {
        Order order = orderRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Orden no encontrada: " + id));
        if (!order.getUserId().equals(userId(email))) {
            // No es del usuario actual → 404 (no revelar que existe). Admin: M4.3.
            throw new NotFoundException("Orden no encontrada: " + id);
        }
        return toResponse(order);
    }

    @Transactional
    public OrderResponse pay(String email, Long id) {
        Order order = orderRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Orden no encontrada: " + id));
        if (!order.getUserId().equals(userId(email))) {
            throw new NotFoundException("Orden no encontrada: " + id);
        }
        if (!order.getStatus().canTransitionTo(OrderStatus.PAGADA)) {
            throw new ConflictException("La orden no se puede pagar en estado " + order.getStatus());
        }
        // Pago MOCK: aquí iría la integración con Stripe (crear PaymentIntent y
        // confirmarlo). Por ahora confirmamos directo: PENDIENTE -> PAGADA.
        order.setStatus(OrderStatus.PAGADA);
        return toResponse(order);
    }

    // ---- Admin ----

    @Transactional(readOnly = true)
    public List<OrderResponse> listAll() {
        return orderRepository.findAllByOrderByCreatedAtDesc().stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional
    public OrderResponse changeStatus(Long id, OrderStatus newStatus) {
        Order order = orderRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Orden no encontrada: " + id));
        if (!order.getStatus().canTransitionTo(newStatus)) {
            throw new ConflictException("Transición inválida: " + order.getStatus() + " → " + newStatus);
        }
        order.setStatus(newStatus); // dirty checking persiste el cambio
        return toResponse(order);
    }

    private Long userId(String email) {
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new UserNotFoundException(email))
                .getId();
    }

    private OrderResponse toResponse(Order o) {
        List<OrderItemResponse> items = o.getItems().stream()
                .map(oi -> new OrderItemResponse(oi.getProductId(), oi.getProductName(), oi.getUnitPrice(),
                        oi.getQuantity(), oi.getUnitPrice().multiply(BigDecimal.valueOf(oi.getQuantity()))))
                .toList();
        return new OrderResponse(o.getId(), o.getStatus().name(), o.getTotal(), items, o.getCreatedAt());
    }
}
