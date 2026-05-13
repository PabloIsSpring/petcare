package com.facens.petcare.repository;

import com.facens.petcare.model.Prontuario;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface ProntuarioRepository extends JpaRepository<Prontuario, Long> {
    Optional<Prontuario> findByAnimalId(Long animalId);
}
