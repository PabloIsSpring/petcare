package com.facens.petcare.service;

import com.facens.petcare.dto.request.ConsultaHistoricoRequest;
import com.facens.petcare.dto.request.ConsultaRequest;
import com.facens.petcare.dto.response.ConsultaResponse;
import com.facens.petcare.enums.StatusConsulta;
import com.facens.petcare.exceptions.BusinessException;
import com.facens.petcare.exceptions.ResourceNotFoundException;
import com.facens.petcare.model.Animal;
import com.facens.petcare.model.Consulta;
import com.facens.petcare.model.Veterinario;
import com.facens.petcare.repository.ConsultaRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class ConsultaService {

    private final ConsultaRepository consultaRepository;
    private final AnimalService animalService;
    private final VeterinarioService veterinarioService;

    public ConsultaService(
            ConsultaRepository consultaRepository,
            AnimalService animalService,
            VeterinarioService veterinarioService
    ) {
        this.consultaRepository = consultaRepository;
        this.animalService = animalService;
        this.veterinarioService = veterinarioService;
    }

    @Transactional
    public ConsultaResponse criar(ConsultaRequest request) {
        validarAgendamento(request);
        if (consultaRepository.existsByVeterinarioIdAndStatusNotAndInicioLessThanAndFimGreaterThan(
                request.veterinarioId(),
                StatusConsulta.CANCELADA,
                request.fim(),
                request.inicio()
        )) {
            throw new BusinessException("Conflito de agenda: o veterinario ja possui consulta neste horario.");
        }

        Animal animal = animalService.buscarEntidade(request.animalId());
        Veterinario veterinario = veterinarioService.buscarEntidade(request.veterinarioId());

        Consulta consulta = new Consulta();
        consulta.setAnimal(animal);
        consulta.setVeterinario(veterinario);
        consulta.setProntuario(animal.getProntuario());
        consulta.setInicio(request.inicio());
        consulta.setFim(request.fim());
        consulta.setMotivo(request.motivo());
        consulta.setStatus(StatusConsulta.AGENDADA);

        return toResponse(consultaRepository.save(consulta));
    }

    public List<ConsultaResponse> listar() {
        return consultaRepository.findAll().stream().map(this::toResponse).toList();
    }

    public ConsultaResponse buscarPorId(Long id) {
        return toResponse(buscarEntidade(id));
    }

    @Transactional
    public ConsultaResponse registrarHistorico(Long id, ConsultaHistoricoRequest request) {
        Consulta consulta = buscarEntidade(id);
        if (consulta.getStatus() == StatusConsulta.CANCELADA) {
            throw new BusinessException("Nao e possivel registrar historico em consulta cancelada.");
        }

        consulta.setDiagnostico(request.diagnostico());
        consulta.setTratamento(request.tratamento());
        consulta.setObservacoes(request.observacoes());
        consulta.setStatus(StatusConsulta.REALIZADA);
        return toResponse(consultaRepository.save(consulta));
    }

    public ConsultaResponse cancelar(Long id) {
        Consulta consulta = buscarEntidade(id);
        consulta.setStatus(StatusConsulta.CANCELADA);
        return toResponse(consultaRepository.save(consulta));
    }

    public void remover(Long id) {
        consultaRepository.delete(buscarEntidade(id));
    }

    public List<ConsultaResponse> listarHistoricoPorProntuario(Long prontuarioId) {
        return consultaRepository.findByProntuarioIdOrderByInicioDesc(prontuarioId)
                .stream()
                .map(this::toResponse)
                .toList();
    }

    public Consulta buscarEntidade(Long id) {
        return consultaRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Consulta nao encontrada."));
    }

    public ConsultaResponse toResponse(Consulta consulta) {
        return new ConsultaResponse(
                consulta.getId(),
                new ConsultaResponse.AnimalConsultaResponse(
                        consulta.getAnimal().getId(),
                        consulta.getAnimal().getNome()
                ),
                new ConsultaResponse.VeterinarioConsultaResponse(
                        consulta.getVeterinario().getId(),
                        consulta.getVeterinario().getNome()
                ),
                new ConsultaResponse.ProntuarioConsultaResponse(
                        consulta.getProntuario().getId()
                ),
                consulta.getInicio(),
                consulta.getFim(),
                consulta.getMotivo(),
                consulta.getDiagnostico(),
                consulta.getTratamento(),
                consulta.getObservacoes(),
                consulta.getStatus()
        );
    }

    private void validarAgendamento(ConsultaRequest request) {
        if (request.animalId() == null || request.veterinarioId() == null || request.inicio() == null || request.fim() == null) {
            throw new BusinessException("Animal, veterinario, inicio e fim da consulta sao obrigatorios.");
        }
        if (!request.fim().isAfter(request.inicio())) {
            throw new BusinessException("O fim da consulta deve ser posterior ao inicio.");
        }
        if (request.motivo() == null || request.motivo().isBlank()) {
            throw new BusinessException("O motivo da consulta e obrigatorio.");
        }
    }
}
