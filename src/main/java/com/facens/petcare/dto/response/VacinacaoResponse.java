package com.facens.petcare.dto.response;

import java.time.LocalDate;

public record VacinacaoResponse(
        Long id,
        AnimalVacinacaoResponse animal,
        String nomeVacina,
        LocalDate dataAplicacao,
        LocalDate dataProximaDose,
        String lote,
        String observacoes
) {
    public record AnimalVacinacaoResponse(
            Long animalId,
            String animalNome
    ) {
    }
}
