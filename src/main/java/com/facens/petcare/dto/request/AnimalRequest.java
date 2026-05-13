package com.facens.petcare.dto.request;

import java.time.LocalDate;

public record AnimalRequest(
        String nome,
        String especie,
        String raca,
        LocalDate dataNascimento,
        Long tutorId
) {
}
