package com.facens.petcare.service;

import com.facens.petcare.dto.request.TutorRequest;
import com.facens.petcare.dto.response.TutorResponse;
import com.facens.petcare.exceptions.BusinessException;
import com.facens.petcare.exceptions.ResourceNotFoundException;
import com.facens.petcare.model.Tutor;
import com.facens.petcare.repository.TutorRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class TutorService {

    private final TutorRepository tutorRepository;

    public TutorService(TutorRepository tutorRepository) {
        this.tutorRepository = tutorRepository;
    }

    public TutorResponse criar(TutorRequest request) {
        validarRequest(request);
        if (tutorRepository.existsByCpf(request.cpf())) {
            throw new BusinessException("Ja existe tutor cadastrado com este CPF.");
        }

        Tutor tutor = new Tutor();
        tutor.setNome(request.nome());
        tutor.setCpf(request.cpf());
        tutor.setTelefone(request.telefone());
        tutor.setEmail(request.email());

        return toResponse(tutorRepository.save(tutor));
    }

    public List<TutorResponse> listar() {
        return tutorRepository.findAll().stream().map(this::toResponse).toList();
    }

    public TutorResponse buscarPorId(Long id) {
        return toResponse(buscarEntidade(id));
    }

    public TutorResponse atualizar(Long id, TutorRequest request) {
        validarRequest(request);
        Tutor tutor = buscarEntidade(id);
        tutor.setNome(request.nome());
        tutor.setTelefone(request.telefone());
        tutor.setEmail(request.email());
        return toResponse(tutorRepository.save(tutor));
    }

    public void remover(Long id) {
        tutorRepository.delete(buscarEntidade(id));
    }

    public Tutor buscarEntidade(Long id) {
        return tutorRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Tutor nao encontrado."));
    }

    private void validarRequest(TutorRequest request) {
        if (isBlank(request.nome()) || isBlank(request.cpf()) || isBlank(request.telefone()) || isBlank(request.email())) {
            throw new BusinessException("Nome, CPF, telefone e email do tutor sao obrigatorios.");
        }
    }

    private TutorResponse toResponse(Tutor tutor) {
        TutorResponse.AnimalTutorResponse animal = tutor.getAnimal() == null
                ? null
                : new TutorResponse.AnimalTutorResponse(tutor.getAnimal().getId());
        return new TutorResponse(
                tutor.getId(),
                tutor.getNome(),
                tutor.getCpf(),
                tutor.getTelefone(),
                tutor.getEmail(),
                animal
        );
    }

    private boolean isBlank(String value) {
        return value == null || value.isBlank();
    }
}
