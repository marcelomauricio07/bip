package com.example.backend.controller;

import com.example.backend.dto.BeneficioDTO;
import com.example.backend.dto.TransferRequestDTO;
import com.example.backend.service.BeneficioService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Controller REST para operações CRUD e transferência de Benefícios.
 */
@RestController
@RequestMapping("/api/v1/beneficios")
@Tag(name = "Benefícios", description = "API para gerenciamento de benefícios e transferências")
public class BeneficioController {

    private final BeneficioService service;

    @Autowired
    public BeneficioController(BeneficioService service) {
        this.service = service;
    }

    @GetMapping
    @Operation(summary = "Listar todos os benefícios", description = "Retorna lista de todos os benefícios cadastrados")
    public ResponseEntity<List<BeneficioDTO>> listAll() {
        List<BeneficioDTO> beneficios = service.findAll();
        return ResponseEntity.ok(beneficios);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Buscar benefício por ID", description = "Retorna detalhes de um benefício específico")
    public ResponseEntity<BeneficioDTO> findById(@PathVariable Long id) {
        BeneficioDTO beneficio = service.findById(id);
        return ResponseEntity.ok(beneficio);
    }

    @PostMapping
    @Operation(summary = "Criar novo benefício", description = "Cria um novo benefício no sistema")
    public ResponseEntity<BeneficioDTO> create(@Valid @RequestBody BeneficioDTO dto) {
        BeneficioDTO created = service.create(dto);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Atualizar benefício", description = "Atualiza dados de um benefício existente")
    public ResponseEntity<BeneficioDTO> update(@PathVariable Long id, @Valid @RequestBody BeneficioDTO dto) {
        BeneficioDTO updated = service.update(id, dto);
        return ResponseEntity.ok(updated);
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Deletar benefício", description = "Remove um benefício (soft delete - marca como inativo)")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        service.delete(id);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/transfer")
    @Operation(
        summary = "Transferir valor entre benefícios",
        description = "Realiza transferência de valor entre dois benefícios com validações de saldo e locking"
    )
    public ResponseEntity<String> transfer(@Valid @RequestBody TransferRequestDTO request) {
        service.transfer(request);
        return ResponseEntity.ok("Transferência realizada com sucesso");
    }
}

