// --------------------------- Kafka ---------------------------

package cl.duoc.mesatech.solicitudes.repository;

import cl.duoc.mesatech.solicitudes.model.SeguimientoCreacionSolicitud;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SeguimientoCreacionRepositorio
        extends JpaRepository<SeguimientoCreacionSolicitud, String> {
}