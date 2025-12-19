package com.example.backend.service;

import com.example.backend.config.EjbConfig;
import com.example.backend.dto.BeneficioDTO;
import com.example.backend.dto.TransferRequestDTO;
import com.example.backend.repository.BeneficioRepository;
import com.example.ejb.entity.Beneficio;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Objects;

/**
 * Serviço que coordena operações de negócio relacionadas a Benefícios.
 * Integra o Repository (para CRUD) com o EJB Service real (para transferências).
 */
@Service
public class BeneficioService {

    public static final String BENEFICIO_NAO_ENCONTRADO_COM_ID = "Benefício não encontrado com ID: ";
    private final BeneficioRepository repository;
    private final EjbConfig.BeneficioEjbServiceWrapper ejbService;

    @Autowired
    public BeneficioService(BeneficioRepository repository, EjbConfig.BeneficioEjbServiceWrapper ejbService) {
        this.repository = repository;
        this.ejbService = ejbService;
    }

    /**
     * Lista todos os benefícios.
     */
    @Transactional(readOnly = true)
    public List<BeneficioDTO> findAll() {
        return repository.findAll().stream()
                .map(this::toDTO)
                .toList();
    }

    /**
     * Busca benefício por ID.
     */
    @Transactional(readOnly = true)
    public BeneficioDTO findById(Long id) {
        Beneficio beneficio = repository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException(BENEFICIO_NAO_ENCONTRADO_COM_ID + id));
        return toDTO(beneficio);
    }

    /**
     * Cria novo benefício.
     */
    @Transactional
    public BeneficioDTO create(BeneficioDTO dto) {
        Beneficio beneficio = toEntity(dto);
        beneficio.setId(null); // Garante que será criado novo registro
        beneficio.setVersion(0L); // Inicializa versão
        Beneficio saved = repository.save(beneficio);
        return toDTO(saved);
    }

    /**
     * Atualiza benefício existente.
     */
    @Transactional
    public BeneficioDTO update(Long id, BeneficioDTO dto) {
        Beneficio existing = repository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException(BENEFICIO_NAO_ENCONTRADO_COM_ID + id));
        
        // Atualiza campos
        existing.setNome(dto.getNome());
        existing.setDescricao(dto.getDescricao());
        existing.setValor(dto.getValor());
        if (dto.getAtivo() != null) {
            existing.setAtivo(dto.getAtivo());
        }
        
        Beneficio updated = repository.save(existing);
        return toDTO(updated);
    }

    /**
     * Deleta benefício (soft delete - marca como inativo).
     */
    @Transactional
    public void delete(Long id) {
        Beneficio beneficio = repository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException(BENEFICIO_NAO_ENCONTRADO_COM_ID + id));
        beneficio.setAtivo(false);
        repository.save(beneficio);
    }

    /**
     * Realiza transferência entre benefícios usando o EJB Service real.
     * Delega a lógica complexa de transferência para o BeneficioEjbService que possui
     * validações robustas e optimistic locking.
     */
    @Transactional
    public void transfer(TransferRequestDTO request) {
        ejbService.transfer(request.getFromId(), request.getToId(), request.getAmount());
    }

    // Métodos auxiliares para conversão Entity <-> DTO
    private BeneficioDTO toDTO(Beneficio entity) {
        return new BeneficioDTO(
                entity.getId(),
                entity.getNome(),
                entity.getDescricao(),
                entity.getValor(),
                entity.getAtivo(),
                entity.getVersion()
        );
    }

    private Beneficio toEntity(BeneficioDTO dto) {
        Beneficio entity = new Beneficio();
        entity.setId(dto.getId());
        entity.setNome(dto.getNome());
        entity.setDescricao(dto.getDescricao());
        entity.setValor(dto.getValor());
        entity.setAtivo(Objects.requireNonNullElse(dto.getAtivo(), Boolean.TRUE));
        if (dto.getVersion() != null) {
            entity.setVersion(dto.getVersion());
        }
        return entity;
    }
}

