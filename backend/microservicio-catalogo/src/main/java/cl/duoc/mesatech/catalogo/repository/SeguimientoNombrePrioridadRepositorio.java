// --------------------------- Kafka ---------------------------

package cl.duoc.mesatech.catalogo.repository;

import cl.duoc.mesatech.catalogo.model.SeguimientoNombrePrioridad;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SeguimientoNombrePrioridadRepositorio
        extends JpaRepository<SeguimientoNombrePrioridad, String> {
}