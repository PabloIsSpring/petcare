package com.facens.petcare.dto.request;

import java.time.LocalDate;

public record VacinacaoRequest(
        Long animalId,
        String nomeVacina,
        LocalDate dataAplicacao,
        LocalDate dataProximaDose,
        String lote,
        String observacoes
) {
}
