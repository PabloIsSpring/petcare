package com.facens.petcare.dto.request;

import java.time.LocalDateTime;

public record ConsultaRequest(
        Long animalId,
        Long veterinarioId,
        LocalDateTime inicio,
        LocalDateTime fim,
        String motivo
) {
}
