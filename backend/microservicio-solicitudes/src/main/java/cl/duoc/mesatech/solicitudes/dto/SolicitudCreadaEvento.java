// --------------------------- Kafka ---------------------------

package cl.duoc.mesatech.solicitudes.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

import java.time.Instant;
import java.util.UUID;

public record SolicitudCreadaEvento(
        @NotNull UUID eventId,
        @NotNull @Positive Long solicitudId,
        @NotNull Instant fechaEvento,
        @NotBlank @Size(max = 50) String prioridad
) {
}