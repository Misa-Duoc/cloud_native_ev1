// --------------------------- Kafka ---------------------------

package cl.duoc.mesatech.solicitudes.service;

import cl.duoc.mesatech.solicitudes.dto.SolicitudCreadaEvento;
import cl.duoc.mesatech.solicitudes.model.SeguimientoCreacionSolicitud;
import cl.duoc.mesatech.solicitudes.model.SeguimientoCreacionSolicitud.Resultado;
import cl.duoc.mesatech.solicitudes.repository.SeguimientoCreacionRepositorio;
import org.springframework.stereotype.Service;

@Service
public class SeguimientoCreacionServicio {

    private final SeguimientoCreacionRepositorio repositorio;

    public SeguimientoCreacionServicio(SeguimientoCreacionRepositorio repositorio) {
        this.repositorio = repositorio;
    }

    public Resultado registrar(SolicitudCreadaEvento evento) {
        String prioridad = evento.prioridad().trim();
        Resultado resultado = "ALTA".equalsIgnoreCase(prioridad)
                ? Resultado.ATENCION_PREFERENTE
                : Resultado.ATENCION_NORMAL;

        repositorio.save(new SeguimientoCreacionSolicitud(
                evento.eventId().toString(),
                evento.solicitudId(),
                prioridad,
                evento.fechaEvento(),
                resultado
        ));

        return resultado;
    }
}