package com.tienda.ms_notificaciones.messaging;

import com.tienda.ms_notificaciones.dto.EventoTransaccion;
import com.tienda.ms_notificaciones.dto.NotificacionEnviadaEvent;
import com.tienda.ms_notificaciones.kafka.EventoKafkaPublisher;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.UUID;

/**
 * Productor del hecho NOTIFICACION_ENVIADA.
 * MIGRADO de RabbitMQ (routing key notificacion.enviada) a Kafka (topico pedidos360.transacciones):
 * nadie ejecuta una tarea con este evento, solo se registra (auditoria) y se mide (dashboard).
 */
@Component
public class NotificacionPublisher {

    private final EventoKafkaPublisher kafka;
    private final String topico;

    public NotificacionPublisher(EventoKafkaPublisher kafka,
                                 @Value("${app.kafka.topicos.transacciones.nombre}") String topico) {
        this.kafka = kafka;
        this.topico = topico;
    }

    public void notificacionEnviada(NotificacionEnviadaEvent evento) {
        String clave = evento.ordenId() == null ? evento.destinatario() : String.valueOf(evento.ordenId());
        kafka.publicar(topico, clave, new EventoTransaccion(UUID.randomUUID().toString(), "NOTIFICACION_ENVIADA",
                null, evento.ordenId(), null, null, null,
                evento.estado() + " -> " + evento.destinatario() + " | " + evento.asunto(), Instant.now().toString()));
    }
}
