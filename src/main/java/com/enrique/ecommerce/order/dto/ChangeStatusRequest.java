package com.enrique.ecommerce.order.dto;

import com.enrique.ecommerce.order.OrderStatus;
import jakarta.validation.constraints.NotNull;

// El enum se deserializa del string del JSON (p. ej. "PAGADA"). @NotNull rechaza
// valores ausentes; un valor no válido del enum ya da 400 al deserializar.
public record ChangeStatusRequest(@NotNull OrderStatus status) {
}
