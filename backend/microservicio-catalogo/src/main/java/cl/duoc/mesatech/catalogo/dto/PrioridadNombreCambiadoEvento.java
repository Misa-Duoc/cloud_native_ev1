// --------------------------- Kafka ---------------------------

package cl.duoc.mesatech.catalogo.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.time.Instant;
import java.util.UUID;
import jakarta.validation.constraints.Size;

public record PrioridadNombreCambiadoEvento(
        @NotNull UUID eventId,
        @NotNull @Positive Long prioridadId,
        @NotNull Instant fechaEvento,
        @NotBlank @Size(max = 255) String nombreAnterior,
        @NotBlank @Size(max = 255) String nombreNuevo
) {
}