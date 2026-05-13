package com.facens.petcare.repository;

import com.facens.petcare.model.Veterinario;
import org.springframework.data.jpa.repository.JpaRepository;

public interface VeterinarioRepository extends JpaRepository<Veterinario, Long> {
    boolean existsByCrmv(String crmv);
}
