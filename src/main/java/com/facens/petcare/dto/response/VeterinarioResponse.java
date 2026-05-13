package com.facens.petcare.dto.response;

import com.facens.petcare.enums.Especialidade;

public record VeterinarioResponse(
        Long id,
        String nome,
        String crmv,
        Especialidade especialidade
) {
}
