package com.facens.petcare.dto.response;

public record TutorResponse(
        Long id,
        String nome,
        String cpf,
        String telefone,
        String email,
        AnimalTutorResponse animal
) {
    public record AnimalTutorResponse(
            Long animalId
    ) {
    }
}
