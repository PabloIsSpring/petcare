package com.facens.petcare.dto.request;

import com.facens.petcare.enums.Especialidade;

public record VeterinarioRequest(
        String nome,
        String crmv,
        Especialidade especialidade
) {
}
