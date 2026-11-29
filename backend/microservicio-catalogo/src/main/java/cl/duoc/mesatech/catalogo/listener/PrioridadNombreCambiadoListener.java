// --------------------------- Kafka ---------------------------

package cl.duoc.mesatech.catalogo.listener;

import cl.duoc.mesatech.catalogo.dto.PrioridadNombreCambiadoEvento;
import cl.duoc.mesatech.catalogo.service.SeguimientoNombrePrioridadServicio;
import jakarta.validation.Validator;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.support.KafkaHeaders;
import org.springframework.messaging.handler.annotation.Header;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.stereotype.Component;

import java.util.ArrayList;

@Component
public class PrioridadNombreCambiadoListener {

    private static final Logger log =
            LoggerFactory.getLogger(PrioridadNombreCambiadoListener.class);

    private final Validator validator;
    private final SeguimientoNombrePrioridadServicio seguimientoServicio;

    public PrioridadNombreCambiadoListener(
            Validator validator,
            SeguimientoNombrePrioridadServicio seguimientoServicio) {
        this.validator = validator;
        this.seguimientoServicio = seguimientoServicio;
    }

    @KafkaListener(
            topics = "${app.kafka.topic.prioridad-nombre-cambiado}",
            groupId = "${app.kafka.group.prioridad-nombre-cambiado}",
            concurrency = "${app.kafka.concurrency.prioridad-nombre-cambiado}")
    public void consumir(
            @Payload PrioridadNombreCambiadoEvento evento,
            @Header(KafkaHeaders.GROUP_ID) String grupo,
            @Header(KafkaHeaders.RECEIVED_TOPIC) String topico,
            @Header(KafkaHeaders.RECEIVED_PARTITION) int particion,
            @Header(KafkaHeaders.OFFSET) long offset,
            @Header(name = KafkaHeaders.RECEIVED_KEY, required = false) String clave) {

        var errores = new ArrayList<String>();
        validator.validate(evento).forEach(error ->
                errores.add(error.getPropertyPath() + ": " + error.getMessage()));

        if (errores.isEmpty()) {
            if (!evento.prioridadId().toString().equals(clave)) {
                errores.add("clave: debe coincidir con prioridadId");
            }

            if (evento.nombreAnterior().equals(evento.nombreNuevo())) {
                errores.add("nombreNuevo: debe diferir de nombreAnterior");
            }
        }

        String claveLog = clave != null && clave.matches("[0-9]{1,19}") ? clave : "-";

        if (!errores.isEmpty()) {
            log.warn("grupo={} topico={} particion={} offset={} clave={} eventId={} resultado=RECHAZADO errores={}",
                    grupo, topico, particion, offset, claveLog, evento.eventId(), errores);
            return;
        }

        var resultado = seguimientoServicio.registrar(evento);
        log.info("grupo={} topico={} particion={} offset={} clave={} eventId={} resultado={}",
                grupo, topico, particion, offset, claveLog, evento.eventId(), resultado);
    }
}