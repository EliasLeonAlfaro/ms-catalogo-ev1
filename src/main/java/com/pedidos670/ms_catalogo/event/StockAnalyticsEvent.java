package com.pedidos670.ms_catalogo.event;

import com.fasterxml.jackson.annotation.JsonFormat;

import java.time.LocalDateTime;
import java.util.UUID;

public record StockAnalyticsEvent(

        UUID eventId,

        String eventType,

        Long pedidoId,

        Long productoId,

        Integer cantidad,

        @JsonFormat(shape = JsonFormat.Shape.STRING)
        LocalDateTime occurredAt

) {
}