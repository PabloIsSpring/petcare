package com.facens.petcare.repository;

import com.facens.petcare.model.Animal;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AnimalRepository extends JpaRepository<Animal, Long> {
    boolean existsByTutorId(Long tutorId);
}
