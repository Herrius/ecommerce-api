package com.enrique.ecommerce.order;

import org.springframework.data.jpa.repository.JpaRepository;

public interface OrderRepository extends JpaRepository<Order, Long> {
    // Consultas (historial del cliente, gestión admin) en M4.2 / M4.3.
}
