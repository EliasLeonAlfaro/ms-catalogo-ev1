package com.pedidos670.ms_catalogo.messaging;

import com.pedidos670.ms_catalogo.event.StockAnalyticsEvent;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

@Slf4j
@Component
@RequiredArgsConstructor
public class CatalogoKafkaEventListener {

    private final CatalogoKafkaProducer catalogoKafkaProducer;

    @TransactionalEventListener(
            phase = TransactionPhase.AFTER_COMMIT
    )
    public void procesarEvento(StockAnalyticsEvent event) {

        log.info(
                "Transacción de stock confirmada | eventId={} | pedidoId={} | productoId={}",
                event.eventId(),
                event.pedidoId(),
                event.productoId()
        );

        catalogoKafkaProducer.publicar(event);
    }
}