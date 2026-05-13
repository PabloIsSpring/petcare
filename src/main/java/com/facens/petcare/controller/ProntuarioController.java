package com.facens.petcare.controller;

import com.facens.petcare.dto.request.ProntuarioRequest;
import com.facens.petcare.dto.response.ProntuarioResponse;
import com.facens.petcare.service.ProntuarioService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/prontuarios")
public class ProntuarioController {

    private final ProntuarioService prontuarioService;

    public ProntuarioController(ProntuarioService prontuarioService) {
        this.prontuarioService = prontuarioService;
    }

    @GetMapping("/{id}")
    public ProntuarioResponse buscarPorId(@PathVariable Long id) {
        return prontuarioService.buscarPorId(id);
    }

    @GetMapping("/animal/{animalId}")
    public ProntuarioResponse buscarPorAnimal(@PathVariable Long animalId) {
        return prontuarioService.buscarPorAnimal(animalId);
    }

    @PatchMapping("/{id}")
    public ProntuarioResponse atualizar(@PathVariable Long id, @RequestBody ProntuarioRequest request) {
        return prontuarioService.atualizar(id, request);
    }
}
