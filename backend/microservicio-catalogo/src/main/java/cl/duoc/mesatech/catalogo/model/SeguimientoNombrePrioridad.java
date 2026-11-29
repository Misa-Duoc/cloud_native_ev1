// --------------------------- Kafka ---------------------------

package cl.duoc.mesatech.catalogo.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.Instant;

@Entity
@Table(name = "seguimiento_nombre_prioridades")
public class SeguimientoNombrePrioridad {

    public enum Resultado {
        CORRECCION_DE_FORMATO,
        REQUIERE_REVISION
    }

    @Id
    @Column(name = "event_id", length = 36)
    private String eventId;

    @Column(name = "prioridad_id", nullable = false)
    private Long prioridadId;

    @Column(name = "fecha_evento", nullable = false)
    private Instant fechaEvento;

    @Column(name = "nombre_anterior", nullable = false)
    private String nombreAnterior;

    @Column(name = "nombre_nuevo", nullable = false)
    private String nombreNuevo;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private Resultado resultado;

    protected SeguimientoNombrePrioridad() {
    }

    public SeguimientoNombrePrioridad(
            String eventId,
            Long prioridadId,
            Instant fechaEvento,
            String nombreAnterior,
            String nombreNuevo,
            Resultado resultado) {
        this.eventId = eventId;
        this.prioridadId = prioridadId;
        this.fechaEvento = fechaEvento;
        this.nombreAnterior = nombreAnterior;
        this.nombreNuevo = nombreNuevo;
        this.resultado = resultado;
    }
}