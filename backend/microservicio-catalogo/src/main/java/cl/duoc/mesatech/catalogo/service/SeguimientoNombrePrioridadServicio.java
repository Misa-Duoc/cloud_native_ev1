// --------------------------- Kafka ---------------------------

package cl.duoc.mesatech.catalogo.service;

import cl.duoc.mesatech.catalogo.dto.PrioridadNombreCambiadoEvento;
import cl.duoc.mesatech.catalogo.model.SeguimientoNombrePrioridad;
import cl.duoc.mesatech.catalogo.model.SeguimientoNombrePrioridad.Resultado;
import cl.duoc.mesatech.catalogo.repository.SeguimientoNombrePrioridadRepositorio;
import org.springframework.stereotype.Service;

@Service
public class SeguimientoNombrePrioridadServicio {

    private final SeguimientoNombrePrioridadRepositorio repositorio;

    public SeguimientoNombrePrioridadServicio(SeguimientoNombrePrioridadRepositorio repositorio) {
        this.repositorio = repositorio;
    }

    public Resultado registrar(PrioridadNombreCambiadoEvento evento) {
        String anteriorSinEspacios = evento.nombreAnterior().replaceAll("(?U)\\s+", "");
        String nuevoSinEspacios = evento.nombreNuevo().replaceAll("(?U)\\s+", "");

        Resultado resultado = anteriorSinEspacios.equalsIgnoreCase(nuevoSinEspacios)
                ? Resultado.CORRECCION_DE_FORMATO
                : Resultado.REQUIERE_REVISION;

        repositorio.save(new SeguimientoNombrePrioridad(
                evento.eventId().toString(),
                evento.prioridadId(),
                evento.fechaEvento(),
                evento.nombreAnterior(),
                evento.nombreNuevo(),
                resultado
        ));

        return resultado;
    }
}