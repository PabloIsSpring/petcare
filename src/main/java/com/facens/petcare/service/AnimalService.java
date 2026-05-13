package com.facens.petcare.service;

import com.facens.petcare.dto.request.AnimalRequest;
import com.facens.petcare.dto.response.AnimalResponse;
import com.facens.petcare.exceptions.BusinessException;
import com.facens.petcare.exceptions.ResourceNotFoundException;
import com.facens.petcare.model.Animal;
import com.facens.petcare.model.Prontuario;
import com.facens.petcare.model.Tutor;
import com.facens.petcare.repository.AnimalRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class AnimalService {

    private final AnimalRepository animalRepository;
    private final TutorService tutorService;

    public AnimalService(AnimalRepository animalRepository, TutorService tutorService) {
        this.animalRepository = animalRepository;
        this.tutorService = tutorService;
    }

    @Transactional
    public AnimalResponse criar(AnimalRequest request) {
        validarRequest(request);
        if (animalRepository.existsByTutorId(request.tutorId())) {
            throw new BusinessException("Este tutor ja possui um animal cadastrado. A relacao deve ser 1:1.");
        }

        Tutor tutor = tutorService.buscarEntidade(request.tutorId());
        Animal animal = new Animal();
        animal.setNome(request.nome());
        animal.setEspecie(request.especie());
        animal.setRaca(request.raca());
        animal.setDataNascimento(request.dataNascimento());
        animal.setTutor(tutor);

        Prontuario prontuario = new Prontuario();
        prontuario.setAnimal(animal);
        animal.setProntuario(prontuario);
        tutor.setAnimal(animal);

        return toResponse(animalRepository.save(animal));
    }

    public List<AnimalResponse> listar() {
        return animalRepository.findAll().stream().map(this::toResponse).toList();
    }

    public AnimalResponse buscarPorId(Long id) {
        return toResponse(buscarEntidade(id));
    }

    @Transactional
    public AnimalResponse atualizar(Long id, AnimalRequest request) {
        validarRequest(request);
        Animal animal = buscarEntidade(id);
        if (!animal.getTutor().getId().equals(request.tutorId()) && animalRepository.existsByTutorId(request.tutorId())) {
            throw new BusinessException("Este tutor ja possui um animal cadastrado. A relacao deve ser 1:1.");
        }

        Tutor tutor = tutorService.buscarEntidade(request.tutorId());
        animal.getTutor().setAnimal(null);
        animal.setNome(request.nome());
        animal.setEspecie(request.especie());
        animal.setRaca(request.raca());
        animal.setDataNascimento(request.dataNascimento());
        animal.setTutor(tutor);
        tutor.setAnimal(animal);

        return toResponse(animalRepository.save(animal));
    }

    public void remover(Long id) {
        animalRepository.delete(buscarEntidade(id));
    }

    public Animal buscarEntidade(Long id) {
        return animalRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Animal nao encontrado."));
    }

    public AnimalResponse toResponse(Animal animal) {
        Long prontuarioId = animal.getProntuario() == null ? null : animal.getProntuario().getId();
        return new AnimalResponse(
                animal.getId(),
                animal.getNome(),
                animal.getEspecie(),
                animal.getRaca(),
                animal.getDataNascimento(),
                new AnimalResponse.TutorAnimalResponse(
                        animal.getTutor().getId(),
                        animal.getTutor().getNome(),
                        prontuarioId
                )
        );
    }

    private void validarRequest(AnimalRequest request) {
        if (isBlank(request.nome()) || isBlank(request.especie()) || isBlank(request.raca()) || request.tutorId() == null) {
            throw new BusinessException("Nome, especie, raca e tutor do animal sao obrigatorios.");
        }
    }

    private boolean isBlank(String value) {
        return value == null || value.isBlank();
    }
}
