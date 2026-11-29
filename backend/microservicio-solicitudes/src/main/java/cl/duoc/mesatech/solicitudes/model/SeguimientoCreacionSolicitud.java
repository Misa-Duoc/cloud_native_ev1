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
@Table(name = "seguimiento_creacion_solicitudes")
public class SeguimientoCreacionSolicitud {

    public enum Resultado {
        ATENCION_PREFERENTE,
        ATENCION_NORMAL
    }

    @Id
    @Column(name = "event_id", length = 36)
    private String eventId;

    @Column(name = "solicitud_id", nullable = false)
    private Long solicitudId;

    @Column(nullable = false, length = 50)
    private String prioridad;

    @Column(name = "fecha_evento", nullable = false)
    private Instant fechaEvento;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private Resultado resultado;

    protected SeguimientoCreacionSolicitud() {
    }

    public SeguimientoCreacionSolicitud(
            String eventId, Long solicitudId, String prioridad,
            Instant fechaEvento, Resultado resultado) {
        this.eventId = eventId;
        this.solicitudId = solicitudId;
        this.prioridad = prioridad;
        this.fechaEvento = fechaEvento;
        this.resultado = resultado;
    }
}