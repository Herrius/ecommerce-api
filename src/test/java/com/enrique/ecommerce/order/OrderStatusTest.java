package com.enrique.ecommerce.order;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

/** La máquina de estados es lógica pura: test unitario sin Spring ni BD. */
class OrderStatusTest {

    @Test
    void pendiente_permitePagadaYCancelada() {
        assertTrue(OrderStatus.PENDIENTE.canTransitionTo(OrderStatus.PAGADA));
        assertTrue(OrderStatus.PENDIENTE.canTransitionTo(OrderStatus.CANCELADA));
        assertFalse(OrderStatus.PENDIENTE.canTransitionTo(OrderStatus.ENTREGADA));
    }

    @Test
    void pagada_soloEnviadaOCancelada() {
        assertTrue(OrderStatus.PAGADA.canTransitionTo(OrderStatus.ENVIADA));
        assertFalse(OrderStatus.PAGADA.canTransitionTo(OrderStatus.ENTREGADA));
    }

    @Test
    void estadosFinales_noTransicionan() {
        assertFalse(OrderStatus.ENTREGADA.canTransitionTo(OrderStatus.PAGADA));
        assertFalse(OrderStatus.CANCELADA.canTransitionTo(OrderStatus.PAGADA));
    }
}
