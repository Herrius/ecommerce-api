package com.enrique.ecommerce.cart;

import java.util.Optional;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CartRepository extends JpaRepository<Cart, Long> {

    // EntityGraph trae items + sus productos en la misma consulta (evita N+1 al
    // mapear el carrito). Es una sola fila de carrito, sin paginación → sin riesgo.
    @EntityGraph(attributePaths = {"items", "items.product"})
    Optional<Cart> findByUserId(Long userId);
}
