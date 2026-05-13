package com.facens.petcare.service;

import com.facens.petcare.dto.request.VacinacaoRequest;
import com.facens.petcare.dto.response.VacinacaoResponse;
import com.facens.petcare.exceptions.BusinessException;
import com.facens.petcare.exceptions.ResourceNotFoundException;
import com.facens.petcare.model.Animal;
import com.facens.petcare.model.Vacinacao;
import com.facens.petcare.repository.VacinacaoRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class VacinacaoService {

    private final VacinacaoRepository vacinacaoRepository;
    private final AnimalService animalService;

    public VacinacaoService(VacinacaoRepository vacinacaoRepository, AnimalService animalService) {
        this.vacinacaoRepository = vacinacaoRepository;
        this.animalService = animalService;
    }

    public VacinacaoResponse criar(VacinacaoRequest request) {
        validarRequest(request);
        Animal animal = animalService.buscarEntidade(request.animalId());

        Vacinacao vacinacao = new Vacinacao();
        vacinacao.setAnimal(animal);
        vacinacao.setNomeVacina(request.nomeVacina());
        vacinacao.setDataAplicacao(request.dataAplicacao());
        vacinacao.setDataProximaDose(request.dataProximaDose());
        vacinacao.setLote(request.lote());
        vacinacao.setObservacoes(request.observacoes());

        return toResponse(vacinacaoRepository.save(vacinacao));
    }

    public List<VacinacaoResponse> listar() {
        return vacinacaoRepository.findAll().stream().map(this::toResponse).toList();
    }

    public List<VacinacaoResponse> listarPorAnimal(Long animalId) {
        animalService.buscarEntidade(animalId);
        return vacinacaoRepository.findByAnimalIdOrderByDataAplicacaoDesc(animalId)
                .stream()
                .map(this::toResponse)
                .toList();
    }

    public VacinacaoResponse buscarPorId(Long id) {
        return toResponse(buscarEntidade(id));
    }

    public VacinacaoResponse atualizar(Long id, VacinacaoRequest request) {
        validarRequest(request);
        Animal animal = animalService.buscarEntidade(request.animalId());
        Vacinacao vacinacao = buscarEntidade(id);
        vacinacao.setAnimal(animal);
        vacinacao.setNomeVacina(request.nomeVacina());
        vacinacao.setDataAplicacao(request.dataAplicacao());
        vacinacao.setDataProximaDose(request.dataProximaDose());
        vacinacao.setLote(request.lote());
        vacinacao.setObservacoes(request.observacoes());
        return toResponse(vacinacaoRepository.save(vacinacao));
    }

    public void remover(Long id) {
        vacinacaoRepository.delete(buscarEntidade(id));
    }

    private Vacinacao buscarEntidade(Long id) {
        return vacinacaoRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Vacinacao nao encontrada."));
    }

    private VacinacaoResponse toResponse(Vacinacao vacinacao) {
        return new VacinacaoResponse(
                vacinacao.getId(),
                new VacinacaoResponse.AnimalVacinacaoResponse(
                        vacinacao.getAnimal().getId(),
                        vacinacao.getAnimal().getNome()
                ),
                vacinacao.getNomeVacina(),
                vacinacao.getDataAplicacao(),
                vacinacao.getDataProximaDose(),
                vacinacao.getLote(),
                vacinacao.getObservacoes()
        );
    }

    private void validarRequest(VacinacaoRequest request) {
        if (request.animalId() == null || request.nomeVacina() == null || request.nomeVacina().isBlank() || request.dataAplicacao() == null) {
            throw new BusinessException("Animal, nome da vacina e data de aplicacao sao obrigatorios.");
        }
    }
}
