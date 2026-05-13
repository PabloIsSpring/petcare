package com.facens.petcare.repository;

import com.facens.petcare.model.Vacinacao;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface VacinacaoRepository extends JpaRepository<Vacinacao, Long> {
    List<Vacinacao> findByAnimalIdOrderByDataAplicacaoDesc(Long animalId);
}
