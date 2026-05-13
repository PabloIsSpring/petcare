package com.facens.petcare.dto.request;

public record ConsultaHistoricoRequest(
        String diagnostico,
        String tratamento,
        String observacoes
) {
}
