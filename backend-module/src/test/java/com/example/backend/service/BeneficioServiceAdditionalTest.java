package com.example.backend.service;

import com.example.backend.config.EjbConfig;
import com.example.backend.dto.BeneficioDTO;
import com.example.backend.dto.TransferRequestDTO;
import com.example.backend.repository.BeneficioRepository;
import com.example.ejb.entity.Beneficio;
import com.example.ejb.exception.SaldoInsuficienteException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.Collections;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * Testes adicionais para BeneficioService - edge cases e cenários específicos.
 */
@ExtendWith(MockitoExtension.class)
class BeneficioServiceAdditionalTest {

    @Mock
    private BeneficioRepository repository;

    @Mock
    private EjbConfig.BeneficioEjbServiceWrapper ejbService;

    @InjectMocks
    private BeneficioService service;

    private Beneficio beneficio1;
    private BeneficioDTO dto1;

    @BeforeEach
    void setUp() {
        beneficio1 = new Beneficio();
        beneficio1.setId(1L);
        beneficio1.setNome("Benefício A");
        beneficio1.setDescricao("Descrição A");
        beneficio1.setValor(new BigDecimal("1000.00"));
        beneficio1.setAtivo(true);
        beneficio1.setVersion(0L);

        dto1 = new BeneficioDTO(1L, "Benefício A", "Descrição A", 
                                new BigDecimal("1000.00"), true, 0L);
    }

    @Test
    void testFindAll_EmptyList() {
        // Given
        when(repository.findAll()).thenReturn(Collections.emptyList());

        // When
        var result = service.findAll();

        // Then
        assertNotNull(result);
        assertTrue(result.isEmpty());
        verify(repository, times(1)).findAll();
    }

    @Test
    void testCreate_WithNullAtivo() {
        // Given
        BeneficioDTO newDto = new BeneficioDTO(null, "Novo", "Desc", 
                                                new BigDecimal("200.00"), null, null);
        Beneficio saved = new Beneficio();
        saved.setId(3L);
        saved.setNome("Novo");
        saved.setDescricao("Desc");
        saved.setValor(new BigDecimal("200.00"));
        saved.setAtivo(true); // Deve usar TRUE como padrão
        saved.setVersion(0L);

        when(repository.save(any(Beneficio.class))).thenAnswer(invocation -> {
            Beneficio entity = invocation.getArgument(0);
            entity.setId(3L);
            entity.setVersion(0L);
            return entity;
        });

        // When
        BeneficioDTO result = service.create(newDto);

        // Then
        assertNotNull(result);
        assertEquals(3L, result.getId());
        assertTrue(result.getAtivo()); // Verifica que o padrão é TRUE
        verify(repository, times(1)).save(any(Beneficio.class));
    }

    @Test
    void testCreate_WithFalseAtivo() {
        // Given
        BeneficioDTO newDto = new BeneficioDTO(null, "Novo", "Desc", 
                                                new BigDecimal("200.00"), false, null);
        when(repository.save(any(Beneficio.class))).thenAnswer(invocation -> {
            Beneficio entity = invocation.getArgument(0);
            entity.setId(3L);
            entity.setVersion(0L);
            return entity;
        });

        // When
        BeneficioDTO result = service.create(newDto);

        // Then
        assertNotNull(result);
        assertFalse(result.getAtivo());
        verify(repository, times(1)).save(any(Beneficio.class));
    }

    @Test
    void testUpdate_WithNullAtivo() {
        // Given
        BeneficioDTO updateDto = new BeneficioDTO(1L, "Atualizado", "Desc", 
                                                   new BigDecimal("1500.00"), null, 0L);
        when(repository.findById(1L)).thenReturn(Optional.of(beneficio1));
        when(repository.save(any(Beneficio.class))).thenAnswer(invocation -> invocation.getArgument(0));

        // When
        BeneficioDTO result = service.update(1L, updateDto);

        // Then
        assertNotNull(result);
        assertEquals("Atualizado", result.getNome());
        // Se ativo for null no DTO, não deve alterar o valor existente
        assertTrue(result.getAtivo());
        verify(repository, times(1)).save(any(Beneficio.class));
    }

    @Test
    void testUpdate_WithNullVersion() {
        // Given
        BeneficioDTO updateDto = new BeneficioDTO(1L, "Atualizado", "Desc", 
                                                   new BigDecimal("1500.00"), true, null);
        when(repository.findById(1L)).thenReturn(Optional.of(beneficio1));
        when(repository.save(any(Beneficio.class))).thenAnswer(invocation -> invocation.getArgument(0));

        // When
        BeneficioDTO result = service.update(1L, updateDto);

        // Then
        assertNotNull(result);
        assertEquals("Atualizado", result.getNome());
        verify(repository, times(1)).save(any(Beneficio.class));
    }

    @Test
    void testTransfer_ThrowsSaldoInsuficiente() {
        // Given
        TransferRequestDTO request = new TransferRequestDTO(1L, 2L, new BigDecimal("100.00"));
        doThrow(new SaldoInsuficienteException("Saldo insuficiente"))
            .when(ejbService).transfer(1L, 2L, new BigDecimal("100.00"));

        // When/Then
        assertThrows(SaldoInsuficienteException.class, () -> service.transfer(request));
        verify(ejbService, times(1)).transfer(1L, 2L, new BigDecimal("100.00"));
    }

    @Test
    void testTransfer_ThrowsIllegalArgumentException() {
        // Given
        TransferRequestDTO request = new TransferRequestDTO(1L, 2L, new BigDecimal("100.00"));
        doThrow(new IllegalArgumentException("IDs não podem ser nulos"))
            .when(ejbService).transfer(1L, 2L, new BigDecimal("100.00"));

        // When/Then
        assertThrows(IllegalArgumentException.class, () -> service.transfer(request));
        verify(ejbService, times(1)).transfer(1L, 2L, new BigDecimal("100.00"));
    }

    @Test
    void testToDTO_CompleteEntity() {
        // Given
        Beneficio entity = new Beneficio();
        entity.setId(1L);
        entity.setNome("Teste");
        entity.setDescricao("Descrição");
        entity.setValor(new BigDecimal("500.00"));
        entity.setAtivo(true);
        entity.setVersion(1L);

        // When - Usando reflection para testar método privado através do create
        BeneficioDTO dto = new BeneficioDTO(1L, "Teste", "Descrição", 
                                            new BigDecimal("500.00"), true, 1L);
        when(repository.save(any(Beneficio.class))).thenReturn(entity);

        // Then - Verifica através do create que o toDTO funciona
        BeneficioDTO result = service.create(dto);
        assertNotNull(result);
        assertEquals(entity.getId(), result.getId());
        assertEquals(entity.getNome(), result.getNome());
        assertEquals(entity.getDescricao(), result.getDescricao());
        assertEquals(entity.getValor(), result.getValor());
        assertEquals(entity.getAtivo(), result.getAtivo());
        assertEquals(entity.getVersion(), result.getVersion());
    }

    @Test
    void testToEntity_WithNullValues() {
        // Given
        BeneficioDTO dto = new BeneficioDTO();
        dto.setNome("Teste");
        dto.setValor(new BigDecimal("100.00"));
        // ativo e version são null

        when(repository.save(any(Beneficio.class))).thenAnswer(invocation -> {
            Beneficio entity = invocation.getArgument(0);
            entity.setId(1L);
            entity.setVersion(0L);
            return entity;
        });

        // When
        BeneficioDTO result = service.create(dto);

        // Then
        assertNotNull(result);
        assertTrue(result.getAtivo()); // Deve usar TRUE como padrão quando null
        verify(repository, times(1)).save(any(Beneficio.class));
    }
}

