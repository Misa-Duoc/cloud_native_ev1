// --------------------------- Kafka ---------------------------

package cl.duoc.mesatech.solicitudes.publisher;

import cl.duoc.mesatech.solicitudes.dto.SolicitudCreadaEvento;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;
import tools.jackson.databind.json.JsonMapper;

import cl.duoc.mesatech.solicitudes.dto.SolicitudEstadoCambiadoEvento;
import java.util.UUID;

@Component
public class SolicitudKafkaPublisher {

    private static final Logger log = LoggerFactory.getLogger(SolicitudKafkaPublisher.class);

    private final KafkaTemplate<String, String> kafkaTemplate;
    private final JsonMapper jsonMapper;
    private final String topicoSolicitudCreada;
    private final String topicoEstadoCambiado;

    public SolicitudKafkaPublisher(
            KafkaTemplate<String, String> kafkaTemplate,
            JsonMapper jsonMapper,
            @Value("${app.kafka.topic.solicitud-creada}") String topicoSolicitudCreada,
            @Value("${app.kafka.topic.solicitud-estado-cambiado}") String topicoEstadoCambiado) {
        this.kafkaTemplate = kafkaTemplate;
        this.jsonMapper = jsonMapper;
        this.topicoSolicitudCreada = topicoSolicitudCreada;
        this.topicoEstadoCambiado = topicoEstadoCambiado;
    }

    public void publicar(SolicitudCreadaEvento evento) {
        enviar(topicoSolicitudCreada, evento.solicitudId(), evento.eventId(), evento);
    }

    public void publicar(SolicitudEstadoCambiadoEvento evento) {
        enviar(topicoEstadoCambiado, evento.solicitudId(), evento.eventId(), evento);
    }

    private void enviar(String topico, Long solicitudId, UUID eventId, Object evento) {
        String key = solicitudId.toString();

        try {
            String json = jsonMapper.writeValueAsString(evento);
            kafkaTemplate.send(topico, key, json).whenComplete((resultado, error) -> {
                if (error != null) {
                    log.error("Publicación Kafka fallida topic={} key={} eventId={} error={}",
                            topico, key, eventId, error.getClass().getSimpleName());
                    return;
                }

                var metadata = resultado.getRecordMetadata();
                log.info("Publicación Kafka confirmada topic={} partition={} offset={} key={} eventId={}",
                        metadata.topic(), metadata.partition(), metadata.offset(), key, eventId);
            });
        } catch (RuntimeException error) {
            log.error("No se pudo iniciar el envío Kafka topic={} key={} eventId={} error={}",
                    topico, key, eventId, error.getClass().getSimpleName());
        }
    }
}