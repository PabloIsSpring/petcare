package com.facens.petcare.repository;

import com.facens.petcare.enums.StatusConsulta;
import com.facens.petcare.model.Consulta;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDateTime;
import java.util.List;

public interface ConsultaRepository extends JpaRepository<Consulta, Long> {
    boolean existsByVeterinarioIdAndStatusNotAndInicioLessThanAndFimGreaterThan(
            Long veterinarioId,
            StatusConsulta status,
            LocalDateTime fim,
            LocalDateTime inicio
    );

    List<Consulta> findByProntuarioIdOrderByInicioDesc(Long prontuarioId);
}
