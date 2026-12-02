package com.pedidos670.ms_catalogo.messaging;

import com.pedidos670.ms_catalogo.event.StockAnalyticsEvent;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@RequiredArgsConstructor
public class CatalogoKafkaProducer {

    private final KafkaTemplate<String, Object> kafkaTemplate;

    @Value("${app.kafka.enabled:false}")
    private boolean kafkaEnabled;

    public void publicar(StockAnalyticsEvent event) {

        if (!kafkaEnabled) {

            log.debug(
                    "Publicación Kafka deshabilitada | productoId={}",
                    event.productoId()
            );

            return;
        }

        String key = String.valueOf(event.productoId());

        try {

            kafkaTemplate.send(
                    KafkaNames.CATALOGO_ANALYTICS_TOPIC,
                    key,
                    event
            ).whenComplete((result, exception) -> {

                if (exception != null) {

                    log.error(
                            "Error publicando evento Kafka de stock | eventId={} | pedidoId={} | productoId={}",
                            event.eventId(),
                            event.pedidoId(),
                            event.productoId(),
                            exception
                    );

                    return;
                }

                log.info(
                        "Evento Kafka STOCK_ACTUALIZADO publicado | topic={} | eventId={} | pedidoId={} | productoId={} | cantidad={} | partition={} | offset={}",
                        result.getRecordMetadata().topic(),
                        event.eventId(),
                        event.pedidoId(),
                        event.productoId(),
                        event.cantidad(),
                        result.getRecordMetadata().partition(),
                        result.getRecordMetadata().offset()
                );
            });

        } catch (RuntimeException exception) {

            log.error(
                    "No fue posible enviar evento Kafka de stock | eventId={} | productoId={}",
                    event.eventId(),
                    event.productoId(),
                    exception
            );
        }
    }
}