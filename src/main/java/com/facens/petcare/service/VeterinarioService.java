package com.facens.petcare.service;

import com.facens.petcare.dto.request.VeterinarioRequest;
import com.facens.petcare.dto.response.VeterinarioResponse;
import com.facens.petcare.exceptions.BusinessException;
import com.facens.petcare.exceptions.ResourceNotFoundException;
import com.facens.petcare.model.Veterinario;
import com.facens.petcare.repository.VeterinarioRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class VeterinarioService {

    private final VeterinarioRepository veterinarioRepository;

    public VeterinarioService(VeterinarioRepository veterinarioRepository) {
        this.veterinarioRepository = veterinarioRepository;
    }

    public VeterinarioResponse criar(VeterinarioRequest request) {
        validarRequest(request);
        if (veterinarioRepository.existsByCrmv(request.crmv())) {
            throw new BusinessException("Ja existe veterinario cadastrado com este CRMV.");
        }

        Veterinario veterinario = new Veterinario();
        veterinario.setNome(request.nome());
        veterinario.setCrmv(request.crmv());
        veterinario.setEspecialidade(request.especialidade());
        return toResponse(veterinarioRepository.save(veterinario));
    }

    public List<VeterinarioResponse> listar() {
        return veterinarioRepository.findAll().stream().map(this::toResponse).toList();
    }

    public VeterinarioResponse buscarPorId(Long id) {
        return toResponse(buscarEntidade(id));
    }

    public VeterinarioResponse atualizar(Long id, VeterinarioRequest request) {
        validarRequest(request);
        Veterinario veterinario = buscarEntidade(id);
        veterinario.setNome(request.nome());
        veterinario.setEspecialidade(request.especialidade());
        return toResponse(veterinarioRepository.save(veterinario));
    }

    public void remover(Long id) {
        veterinarioRepository.delete(buscarEntidade(id));
    }

    public Veterinario buscarEntidade(Long id) {
        return veterinarioRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Veterinario nao encontrado."));
    }

    private VeterinarioResponse toResponse(Veterinario veterinario) {
        return new VeterinarioResponse(
                veterinario.getId(),
                veterinario.getNome(),
                veterinario.getCrmv(),
                veterinario.getEspecialidade()
        );
    }

    private void validarRequest(VeterinarioRequest request) {
        if (isBlank(request.nome()) || isBlank(request.crmv()) || request.especialidade() == null) {
            throw new BusinessException("Nome, CRMV e especialidade unica do veterinario sao obrigatorios.");
        }
    }

    private boolean isBlank(String value) {
        return value == null || value.isBlank();
    }
}
