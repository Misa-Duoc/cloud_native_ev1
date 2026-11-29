// --------------------------- Kafka ---------------------------

package cl.duoc.mesatech.solicitudes.listener;

import cl.duoc.mesatech.solicitudes.dto.SolicitudEstadoCambiadoEvento;
import cl.duoc.mesatech.solicitudes.service.SeguimientoEstadoServicio;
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
public class SolicitudEstadoCambiadoListener {

    private static final Logger log =
            LoggerFactory.getLogger(SolicitudEstadoCambiadoListener.class);

    private final Validator validator;
    private final SeguimientoEstadoServicio seguimientoEstadoServicio;

    public SolicitudEstadoCambiadoListener(
            Validator validator,
            SeguimientoEstadoServicio seguimientoEstadoServicio) {
        this.validator = validator;
        this.seguimientoEstadoServicio = seguimientoEstadoServicio;
    }

    @KafkaListener(
            topics = "${app.kafka.topic.solicitud-estado-cambiado}",
            groupId = "${app.kafka.group.solicitud-estado-cambiado}",
            concurrency = "${app.kafka.concurrency.solicitud-estado-cambiado}")
    public void consumir(
            @Payload SolicitudEstadoCambiadoEvento evento,
            @Header(KafkaHeaders.GROUP_ID) String grupo,
            @Header(KafkaHeaders.RECEIVED_TOPIC) String topico,
            @Header(KafkaHeaders.RECEIVED_PARTITION) int particion,
            @Header(KafkaHeaders.OFFSET) long offset,
            @Header(name = KafkaHeaders.RECEIVED_KEY, required = false) String clave) {

        var errores = new ArrayList<String>();
        validator.validate(evento).forEach(error ->
                errores.add(error.getPropertyPath() + ": " + error.getMessage()));

        if (errores.isEmpty()) {
            if (!evento.solicitudId().toString().equals(clave)) {
                errores.add("clave: debe coincidir con solicitudId");
            }

            if (!evento.estadoAnterior().puedeCambiarA(evento.estadoNuevo())) {
                errores.add("estadoNuevo: transición no permitida desde " + evento.estadoAnterior());
            }
        }

        String claveLog = clave != null && clave.matches("[0-9]{1,19}") ? clave : "-";

        if (!errores.isEmpty()) {
            log.warn("grupo={} topico={} particion={} offset={} clave={} eventId={} resultado=RECHAZADO errores={}",
                    grupo, topico, particion, offset, claveLog, evento.eventId(), errores);
            return;
        }

        var resultado = seguimientoEstadoServicio.registrar(evento);
        log.info("grupo={} topico={} particion={} offset={} clave={} eventId={} resultado={} estadoAnterior={} estadoNuevo={}",
                grupo, topico, particion, offset, claveLog, evento.eventId(), resultado,
                evento.estadoAnterior(), evento.estadoNuevo());
    }
}