package com.facens.petcare.dto.request;

public record TutorRequest(
        String nome,
        String cpf,
        String telefone,
        String email
) {
}
