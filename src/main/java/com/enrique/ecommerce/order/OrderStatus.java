package com.enrique.ecommerce.order;

import java.util.EnumSet;
import java.util.Map;
import java.util.Set;

/** Estados de una orden y su máquina de transiciones válidas. */
public enum OrderStatus {
    PENDIENTE,
    PAGADA,
    ENVIADA,
    ENTREGADA,
    CANCELADA;

    // Transiciones permitidas. ENTREGADA y CANCELADA son estados finales.
    private static final Map<OrderStatus, Set<OrderStatus>> TRANSITIONS = Map.of(
            PENDIENTE, EnumSet.of(PAGADA, CANCELADA),
            PAGADA, EnumSet.of(ENVIADA, CANCELADA),
            ENVIADA, EnumSet.of(ENTREGADA),
            ENTREGADA, EnumSet.noneOf(OrderStatus.class),
            CANCELADA, EnumSet.noneOf(OrderStatus.class)
    );

    public boolean canTransitionTo(OrderStatus next) {
        return TRANSITIONS.get(this).contains(next);
    }
}
