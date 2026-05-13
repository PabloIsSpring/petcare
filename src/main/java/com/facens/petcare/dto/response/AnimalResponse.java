package com.facens.petcare.dto.response;

import java.time.LocalDate;

public record AnimalResponse(
        Long id,
        String nome,
        String especie,
        String raca,
        LocalDate dataNascimento,
        TutorAnimalResponse tutor
) {
    public record TutorAnimalResponse(
            Long tutorId,
            String tutorNome,
            Long prontuarioId
    ) {
    }
}
