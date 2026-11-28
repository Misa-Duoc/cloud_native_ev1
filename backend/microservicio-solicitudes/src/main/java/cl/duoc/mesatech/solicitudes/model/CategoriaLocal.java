package cl.duoc.mesatech.solicitudes.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.Instant;

@Entity
@Table(name = "categorias_locales")
public class CategoriaLocal {

    @Id
    @Column(name = "categoria_id")
    private Long categoriaId;

    @Column(nullable = false, length = 150)
    private String nombre;

    @Column(name = "event_id", nullable = false, length = 36)
    private String eventId;

    @Column(name = "fecha_evento", nullable = false)
    private Instant fechaEvento;

    protected CategoriaLocal() {
    }

    public CategoriaLocal(Long categoriaId, String nombre, String eventId, Instant fechaEvento) {
        this.categoriaId = categoriaId;
        this.nombre = nombre;
        this.eventId = eventId;
        this.fechaEvento = fechaEvento;
    }

    public Long getCategoriaId() {
        return categoriaId;
    }

    public String getNombre() {
        return nombre;
    }
}