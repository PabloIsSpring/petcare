package com.facens.petcare.dto.response;

import java.util.List;

public record ProntuarioResponse(
        Long id,
        AnimalProntuarioResponse animal,
        String observacoesGerais,
        List<ConsultaResponse> historicoConsultas
) {
    public record AnimalProntuarioResponse(
            Long animalId,
            String animalNome
    ) {
    }
}
