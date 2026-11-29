package cl.duoc.mesatech.catalogo.service;

import cl.duoc.mesatech.catalogo.dto.PrioridadDTO;
import cl.duoc.mesatech.catalogo.model.Prioridad;
import cl.duoc.mesatech.catalogo.repository.PrioridadRepositorio;
import org.springframework.stereotype.Service;

import java.util.List;

//Kafka
import cl.duoc.mesatech.catalogo.dto.PrioridadNombreCambiadoEvento;
import cl.duoc.mesatech.catalogo.publisher.PrioridadKafkaPublisher;

import java.time.Instant;
import java.util.UUID;

@Service
public class PrioridadServicio {

    //kafka
    private final PrioridadRepositorio prioridadRepositorio;
    private final PrioridadKafkaPublisher prioridadKafkaPublisher;

    public PrioridadServicio(
            PrioridadRepositorio prioridadRepositorio,
            PrioridadKafkaPublisher prioridadKafkaPublisher) {
        this.prioridadRepositorio = prioridadRepositorio;
        this.prioridadKafkaPublisher = prioridadKafkaPublisher;
    }
    //Fin kafka

    public List<Prioridad> obtenerTodas() {
        return prioridadRepositorio.findAll();
    }

    public Prioridad obtenerPorId(Long id) {
        return prioridadRepositorio.findById(id)
                .orElseThrow(() -> new RuntimeException("Prioridad no encontrada"));
    }

    public Prioridad crear(PrioridadDTO dto) {
        Prioridad prioridad = new Prioridad();
        prioridad.setNombre(dto.getNombre());
        prioridad.setDescripcion(dto.getDescripcion());
        return prioridadRepositorio.save(prioridad);
    }

    public Prioridad actualizar(Long id, PrioridadDTO dto) {
        Prioridad prioridad = obtenerPorId(id);
        String nombreAnterior = prioridad.getNombre();

        prioridad.setNombre(dto.getNombre());
        prioridad.setDescripcion(dto.getDescripcion());
        //Kafka
        Prioridad guardada = prioridadRepositorio.save(prioridad);

        if (!nombreAnterior.equals(guardada.getNombre())) {
            prioridadKafkaPublisher.publicar(new PrioridadNombreCambiadoEvento(
                    UUID.randomUUID(),
                    guardada.getId(),
                    Instant.now(),
                    nombreAnterior,
                    guardada.getNombre()
            ));
        }

        return guardada;
        //Fin kafka
    }

    public void eliminar(Long id) {
        prioridadRepositorio.deleteById(id);
    }
}