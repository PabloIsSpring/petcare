package com.facens.petcare.controller;

import com.facens.petcare.dto.request.VacinacaoRequest;
import com.facens.petcare.dto.response.VacinacaoResponse;
import com.facens.petcare.service.VacinacaoService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/vacinacoes")
public class VacinacaoController {

    private final VacinacaoService vacinacaoService;

    public VacinacaoController(VacinacaoService vacinacaoService) {
        this.vacinacaoService = vacinacaoService;
    }

    @PostMapping
    public ResponseEntity<VacinacaoResponse> criar(@RequestBody VacinacaoRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(vacinacaoService.criar(request));
    }

    @GetMapping
    public List<VacinacaoResponse> listar() {
        return vacinacaoService.listar();
    }

    @GetMapping("/{id}")
    public VacinacaoResponse buscarPorId(@PathVariable Long id) {
        return vacinacaoService.buscarPorId(id);
    }

    @GetMapping("/animal/{animalId}")
    public List<VacinacaoResponse> listarPorAnimal(@PathVariable Long animalId) {
        return vacinacaoService.listarPorAnimal(animalId);
    }

    @PutMapping("/{id}")
    public VacinacaoResponse atualizar(@PathVariable Long id, @RequestBody VacinacaoRequest request) {
        return vacinacaoService.atualizar(id, request);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> remover(@PathVariable Long id) {
        vacinacaoService.remover(id);
        return ResponseEntity.noContent().build();
    }
}
