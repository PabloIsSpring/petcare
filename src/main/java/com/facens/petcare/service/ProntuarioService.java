package com.facens.petcare.service;

import com.facens.petcare.dto.request.ProntuarioRequest;
import com.facens.petcare.dto.response.ProntuarioResponse;
import com.facens.petcare.exceptions.ResourceNotFoundException;
import com.facens.petcare.model.Prontuario;
import com.facens.petcare.repository.ProntuarioRepository;
import org.springframework.stereotype.Service;

@Service
public class ProntuarioService {

    private final ProntuarioRepository prontuarioRepository;
    private final ConsultaService consultaService;

    public ProntuarioService(ProntuarioRepository prontuarioRepository, ConsultaService consultaService) {
        this.prontuarioRepository = prontuarioRepository;
        this.consultaService = consultaService;
    }

    public ProntuarioResponse buscarPorId(Long id) {
        return toResponse(buscarEntidade(id));
    }

    public ProntuarioResponse buscarPorAnimal(Long animalId) {
        Prontuario prontuario = prontuarioRepository.findByAnimalId(animalId)
                .orElseThrow(() -> new ResourceNotFoundException("Prontuario nao encontrado para este animal."));
        return toResponse(prontuario);
    }

    public ProntuarioResponse atualizar(Long id, ProntuarioRequest request) {
        Prontuario prontuario = buscarEntidade(id);
        prontuario.setObservacoesGerais(request.observacoesGerais());
        return toResponse(prontuarioRepository.save(prontuario));
    }

    public Prontuario buscarEntidade(Long id) {
        return prontuarioRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Prontuario nao encontrado."));
    }

    private ProntuarioResponse toResponse(Prontuario prontuario) {
        return new ProntuarioResponse(
                prontuario.getId(),
                new ProntuarioResponse.AnimalProntuarioResponse(
                        prontuario.getAnimal().getId(),
                        prontuario.getAnimal().getNome()
                ),
                prontuario.getObservacoesGerais(),
                consultaService.listarHistoricoPorProntuario(prontuario.getId())
        );
    }
}
