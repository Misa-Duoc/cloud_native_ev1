// --------------------------- Kafka ---------------------------

package cl.duoc.mesatech.catalogo.publisher;

import cl.duoc.mesatech.catalogo.dto.PrioridadNombreCambiadoEvento;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;
import tools.jackson.databind.json.JsonMapper;

@Component
public class PrioridadKafkaPublisher {

    private static final Logger log = LoggerFactory.getLogger(PrioridadKafkaPublisher.class);

    private final KafkaTemplate<String, String> kafkaTemplate;
    private final JsonMapper jsonMapper;
    private final String topico;

    public PrioridadKafkaPublisher(
            KafkaTemplate<String, String> kafkaTemplate,
            JsonMapper jsonMapper,
            @Value("${app.kafka.topic.prioridad-nombre-cambiado}") String topico) {
        this.kafkaTemplate = kafkaTemplate;
        this.jsonMapper = jsonMapper;
        this.topico = topico;
    }

    public void publicar(PrioridadNombreCambiadoEvento evento) {
        String key = evento.prioridadId().toString();

        try {
            String json = jsonMapper.writeValueAsString(evento);
            kafkaTemplate.send(topico, key, json).whenComplete((resultado, error) -> {
                if (error != null) {
                    log.error("Publicación Kafka fallida topic={} key={} eventId={} error={}",
                            topico, key, evento.eventId(), error.getClass().getSimpleName());
                    return;
                }

                var metadata = resultado.getRecordMetadata();
                log.info("Publicación Kafka confirmada topic={} partition={} offset={} key={} eventId={}",
                        metadata.topic(), metadata.partition(), metadata.offset(), key, evento.eventId());
            });
        } catch (RuntimeException error) {
            log.error("No se pudo iniciar el envío Kafka topic={} key={} eventId={} error={}",
                    topico, key, evento.eventId(), error.getClass().getSimpleName());
        }
    }
}