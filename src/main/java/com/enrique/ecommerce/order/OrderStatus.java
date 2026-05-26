package com.enrique.ecommerce.order;

/** Estados de una orden. Transiciones válidas se definen en M4.3. */
public enum OrderStatus {
    PENDIENTE,
    PAGADA,
    ENVIADA,
    ENTREGADA,
    CANCELADA
}
