// --------------------------- Kafka ---------------------------

package cl.duoc.mesatech.solicitudes.service;

import cl.duoc.mesatech.solicitudes.dto.SolicitudEstadoCambiadoEvento;
import cl.duoc.mesatech.solicitudes.model.SeguimientoEstadoSolicitud;
import cl.duoc.mesatech.solicitudes.model.SeguimientoEstadoSolicitud.Resultado;
import cl.duoc.mesatech.solicitudes.repository.SeguimientoEstadoRepositorio;
import org.springframework.stereotype.Service;

@Service
public class SeguimientoEstadoServicio {

    private final SeguimientoEstadoRepositorio repositorio;

    public SeguimientoEstadoServicio(SeguimientoEstadoRepositorio repositorio) {
        this.repositorio = repositorio;
    }

    public Resultado registrar(SolicitudEstadoCambiadoEvento evento) {
        Resultado resultado = switch (evento.estadoNuevo()) {
            case RESUELTA, CERRADA -> Resultado.SALIO_DE_ATENCION;
            default -> Resultado.CONTINUA_EN_SEGUIMIENTO;
        };

        repositorio.save(new SeguimientoEstadoSolicitud(
                evento.eventId().toString(),
                evento.solicitudId(),
                evento.fechaEvento(),
                evento.estadoAnterior(),
                evento.estadoNuevo(),
                resultado
        ));

        return resultado;
    }
}