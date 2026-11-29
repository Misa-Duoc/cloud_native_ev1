// --------------------------- Kafka ---------------------------

package cl.duoc.mesatech.solicitudes.repository;

import cl.duoc.mesatech.solicitudes.model.SeguimientoEstadoSolicitud;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SeguimientoEstadoRepositorio
        extends JpaRepository<SeguimientoEstadoSolicitud, String> {
}