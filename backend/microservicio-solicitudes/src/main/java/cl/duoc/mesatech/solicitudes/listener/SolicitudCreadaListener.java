// --------------------------- Kafka ---------------------------

package cl.duoc.mesatech.solicitudes.listener;

import cl.duoc.mesatech.solicitudes.dto.SolicitudCreadaEvento;
import cl.duoc.mesatech.solicitudes.service.SeguimientoCreacionServicio;
import jakarta.validation.Validator;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.support.KafkaHeaders;
import org.springframework.messaging.handler.annotation.Header;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.stereotype.Component;

@Component
public class SolicitudCreadaListener {

    private static final Logger log = LoggerFactory.getLogger(SolicitudCreadaListener.class);

    private final Validator validator;
    private final SeguimientoCreacionServicio seguimientoCreacionServicio;

    public SolicitudCreadaListener(
            Validator validator,
            SeguimientoCreacionServicio seguimientoCreacionServicio) {
        this.validator = validator;
        this.seguimientoCreacionServicio = seguimientoCreacionServicio;
    }

    @KafkaListener(
            topics = "${app.kafka.topic.solicitud-creada}",
            groupId = "${app.kafka.group.solicitud-creada}",
            concurrency = "${app.kafka.concurrency.solicitud-creada}")
    public void consumir(
            @Payload SolicitudCreadaEvento evento,
            @Header(KafkaHeaders.GROUP_ID) String grupo,
            @Header(KafkaHeaders.RECEIVED_TOPIC) String topico,
            @Header(KafkaHeaders.RECEIVED_PARTITION) int particion,
            @Header(KafkaHeaders.OFFSET) long offset,
            @Header(name = KafkaHeaders.RECEIVED_KEY, required = false) String clave) {

        var errores = validator.validate(evento).stream()
                .map(error -> error.getPropertyPath() + ": " + error.getMessage())
                .sorted()
                .toList();

        if (!errores.isEmpty()) {
            log.warn("grupo={} topico={} particion={} offset={} clave={} eventId={} resultado=RECHAZADO errores={}",
                    grupo, topico, particion, offset, clave, evento.eventId(), errores);
            return;
        }

        if (!evento.solicitudId().toString().equals(clave)) {
            log.warn("grupo={} topico={} particion={} offset={} clave={} eventId={} resultado=RECHAZADO motivo=clave_distinta_de_solicitudId",
                    grupo, topico, particion, offset, clave, evento.eventId());
            return;
        }

        var resultado = seguimientoCreacionServicio.registrar(evento);
        log.info("grupo={} topico={} particion={} offset={} clave={} eventId={} resultado={}",
                grupo, topico, particion, offset, clave, evento.eventId(), resultado);
    }
}