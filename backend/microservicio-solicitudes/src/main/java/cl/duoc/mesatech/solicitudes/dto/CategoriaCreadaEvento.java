package cl.duoc.mesatech.solicitudes.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

import java.time.Instant;
import java.util.UUID;

public record CategoriaCreadaEvento(
        @NotNull UUID eventId,
        @NotBlank @Pattern(regexp = "categoria\\.creada") String tipoEvento,
        @NotNull Instant fechaEvento,
        @NotNull @Positive Long categoriaId,
        @NotBlank @Size(max = 150) String nombre
) {
}