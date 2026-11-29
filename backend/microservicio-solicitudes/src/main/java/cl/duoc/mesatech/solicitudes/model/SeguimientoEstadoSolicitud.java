// --------------------------- Kafka ---------------------------

package cl.duoc.mesatech.solicitudes.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.Instant;

@Entity
@Table(name = "seguimiento_estado_solicitudes")
public class SeguimientoEstadoSolicitud {

    public enum Resultado {
        SALIO_DE_ATENCION,
        CONTINUA_EN_SEGUIMIENTO
    }

    @Id
    @Column(name = "event_id", length = 36)
    private String eventId;

    @Column(name = "solicitud_id", nullable = false)
    private Long solicitudId;

    @Column(name = "fecha_evento", nullable = false)
    private Instant fechaEvento;

    @Enumerated(EnumType.STRING)
    @Column(name = "estado_anterior", nullable = false, length = 20)
    private EstadoSolicitud estadoAnterior;

    @Enumerated(EnumType.STRING)
    @Column(name = "estado_nuevo", nullable = false, length = 20)
    private EstadoSolicitud estadoNuevo;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private Resultado resultado;

    protected SeguimientoEstadoSolicitud() {
    }

    public SeguimientoEstadoSolicitud(
            String eventId,
            Long solicitudId,
            Instant fechaEvento,
            EstadoSolicitud estadoAnterior,
            EstadoSolicitud estadoNuevo,
            Resultado resultado) {
        this.eventId = eventId;
        this.solicitudId = solicitudId;
        this.fechaEvento = fechaEvento;
        this.estadoAnterior = estadoAnterior;
        this.estadoNuevo = estadoNuevo;
        this.resultado = resultado;
    }
}