package com.facens.petcare.controller;

import com.facens.petcare.dto.request.VeterinarioRequest;
import com.facens.petcare.dto.response.VeterinarioResponse;
import com.facens.petcare.service.VeterinarioService;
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
@RequestMapping("/veterinarios")
public class VeterinarioController {

    private final VeterinarioService veterinarioService;

    public VeterinarioController(VeterinarioService veterinarioService) {
        this.veterinarioService = veterinarioService;
    }

    @PostMapping
    public ResponseEntity<VeterinarioResponse> criar(@RequestBody VeterinarioRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(veterinarioService.criar(request));
    }

    @GetMapping
    public List<VeterinarioResponse> listar() {
        return veterinarioService.listar();
    }

    @GetMapping("/{id}")
    public VeterinarioResponse buscarPorId(@PathVariable Long id) {
        return veterinarioService.buscarPorId(id);
    }

    @PutMapping("/{id}")
    public VeterinarioResponse atualizar(@PathVariable Long id, @RequestBody VeterinarioRequest request) {
        return veterinarioService.atualizar(id, request);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> remover(@PathVariable Long id) {
        veterinarioService.remover(id);
        return ResponseEntity.noContent().build();
    }
}
