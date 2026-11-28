package cl.duoc.mesatech.catalogo.dto;

import java.time.Instant;
import java.util.UUID;

public record CategoriaCreadaEvento(
        UUID eventId,
        String tipoEvento,
        Instant fechaEvento,
        Long categoriaId,
        String nombre
) {
}