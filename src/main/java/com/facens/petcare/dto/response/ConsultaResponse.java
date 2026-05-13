package com.facens.petcare.dto.response;

import com.facens.petcare.enums.StatusConsulta;

import java.time.LocalDateTime;

public record ConsultaResponse(
        Long id,
        AnimalConsultaResponse animal,
        VeterinarioConsultaResponse veterinario,
        ProntuarioConsultaResponse prontuario,
        LocalDateTime inicio,
        LocalDateTime fim,
        String motivo,
        String diagnostico,
        String tratamento,
        String observacoes,
        StatusConsulta status
) {
    public record AnimalConsultaResponse(
            Long animalId,
            String animalNome
    ) {
    }

    public record VeterinarioConsultaResponse(
            Long veterinarioId,
            String veterinarioNome
    ) {
    }

    public record ProntuarioConsultaResponse(
            Long prontuarioId
    ) {
    }
}
