// --------------------------- Kafka ---------------------------

package cl.duoc.mesatech.solicitudes.dto;

import cl.duoc.mesatech.solicitudes.model.EstadoSolicitud;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.time.Instant;
import java.util.UUID;

public record SolicitudEstadoCambiadoEvento(
        @NotNull UUID eventId,
        @NotNull @Positive Long solicitudId,
        @NotNull Instant fechaEvento,
        @NotNull EstadoSolicitud estadoAnterior,
        @NotNull EstadoSolicitud estadoNuevo
) {
}