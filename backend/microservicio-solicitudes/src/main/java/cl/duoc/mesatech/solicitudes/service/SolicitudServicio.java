package cl.duoc.mesatech.solicitudes.service;

import cl.duoc.mesatech.solicitudes.dto.CrearSolicitudPeticion;
import cl.duoc.mesatech.solicitudes.model.Solicitud;
import cl.duoc.mesatech.solicitudes.repository.SolicitudRepositorio;
import cl.duoc.mesatech.solicitudes.model.EstadoSolicitud;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

import cl.duoc.mesatech.solicitudes.model.CategoriaLocal;
import cl.duoc.mesatech.solicitudes.repository.CategoriaLocalRepositorio;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

//Kafka
import cl.duoc.mesatech.solicitudes.dto.SolicitudCreadaEvento;
import cl.duoc.mesatech.solicitudes.publisher.SolicitudKafkaPublisher;

import java.time.Instant;
import java.util.UUID;

import cl.duoc.mesatech.solicitudes.dto.SolicitudEstadoCambiadoEvento;

@Service
public class SolicitudServicio {

    private final SolicitudRepositorio solicitudRepositorio;
    private final CategoriaLocalRepositorio categoriaLocalRepositorio;
    private final SolicitudKafkaPublisher solicitudKafkaPublisher;

    public SolicitudServicio(
            SolicitudRepositorio solicitudRepositorio,
            CategoriaLocalRepositorio categoriaLocalRepositorio,
            SolicitudKafkaPublisher solicitudKafkaPublisher) {
        this.solicitudRepositorio = solicitudRepositorio;
        this.categoriaLocalRepositorio = categoriaLocalRepositorio;
        this.solicitudKafkaPublisher = solicitudKafkaPublisher;
    }

    public Solicitud crearSolicitud(
            CrearSolicitudPeticion peticion,
            String usuario) {

        Solicitud solicitud = new Solicitud();

        solicitud.setTitulo(peticion.getTitulo().trim());
        solicitud.setDescripcion(peticion.getDescripcion().trim());
        CategoriaLocal categoria = categoriaLocalRepositorio.findById(peticion.getCategoriaId())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.CONFLICT,
                        "La categoría aún no está disponible en Solicitudes."
                ));

        solicitud.setCategoriaId(categoria.getCategoriaId());
        solicitud.setCategoriaNombre(categoria.getNombre());
        solicitud.setPrioridad(
                peticion.getPrioridad().trim());
        solicitud.setUsuario(usuario.trim());

        //Agregado kafka
        Solicitud guardada = solicitudRepositorio.save(solicitud);

        solicitudKafkaPublisher.publicar(new SolicitudCreadaEvento(
                UUID.randomUUID(),
                guardada.getId(),
                Instant.now(),
                guardada.getPrioridad()
        ));

        return guardada;
    }

    public List<CategoriaLocal> listarCategoriasLocales() {
        return categoriaLocalRepositorio.findAll();
    }

    public List<Solicitud> listarSolicitudesDelUsuario(String usuario) {
        return solicitudRepositorio
                .findByUsuarioOrderByFechaCreacionDesc(usuario.trim());
    }

    public Optional<Solicitud> buscarSolicitud(
            Long id,
            String usuario) {

        return solicitudRepositorio
                .findByIdAndUsuario(id, usuario.trim());
    }

    public List<Solicitud> listarTodasLasSolicitudes() {
        return solicitudRepositorio
                .findAllByOrderByFechaCreacionDesc();
    }

    private void validarTransicion(
            EstadoSolicitud estadoActual,
            EstadoSolicitud nuevoEstado) {

        boolean transicionValida = estadoActual.puedeCambiarA(nuevoEstado);

        if (!transicionValida) {
            throw new IllegalStateException(
                    "No se puede cambiar el estado de "
                            + estadoActual
                            + " a "
                            + nuevoEstado
                            + ".");
        }
    }

    public Optional<Solicitud> actualizarEstado(Long id, EstadoSolicitud nuevoEstado) {
        return solicitudRepositorio.findById(id).map(solicitud -> {
            EstadoSolicitud estadoAnterior = solicitud.getEstado();
            validarTransicion(estadoAnterior, nuevoEstado);

            solicitud.setEstado(nuevoEstado);
            Solicitud guardada = solicitudRepositorio.save(solicitud);

            solicitudKafkaPublisher.publicar(new SolicitudEstadoCambiadoEvento(
                    UUID.randomUUID(),
                    guardada.getId(),
                    Instant.now(),
                    estadoAnterior,
                    guardada.getEstado()
            ));

            return guardada;
        });
    }


}