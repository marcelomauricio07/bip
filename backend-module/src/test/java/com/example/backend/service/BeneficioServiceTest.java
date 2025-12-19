package com.example.backend.service;

import com.example.backend.dto.BeneficioDTO;
import com.example.backend.dto.TransferRequestDTO;
import com.example.ejb.entity.Beneficio;
import com.example.backend.repository.BeneficioRepository;
import com.example.backend.config.EjbConfig;
import jakarta.persistence.EntityNotFoundException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * Testes unitários para BeneficioService.
 */
@ExtendWith(MockitoExtension.class)
class BeneficioServiceTest {

    @Mock
    private BeneficioRepository repository;

    @Mock
    private EjbConfig.BeneficioEjbServiceWrapper ejbService;

    @InjectMocks
    private BeneficioService service;

    private Beneficio beneficio1;
    private Beneficio beneficio2;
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

        beneficio2 = new Beneficio();
        beneficio2.setId(2L);
        beneficio2.setNome("Benefício B");
        beneficio2.setDescricao("Descrição B");
        beneficio2.setValor(new BigDecimal("500.00"));
        beneficio2.setAtivo(true);
        beneficio2.setVersion(0L);

        dto1 = new BeneficioDTO(1L, "Benefício A", "Descrição A", 
                                new BigDecimal("1000.00"), true, 0L);
    }

    @Test
    void testFindAll() {
        // Given
        List<Beneficio> beneficios = Arrays.asList(beneficio1, beneficio2);
        when(repository.findAll()).thenReturn(beneficios);

        // When
        List<BeneficioDTO> result = service.findAll();

        // Then
        assertNotNull(result);
        assertEquals(2, result.size());
        assertEquals("Benefício A", result.get(0).getNome());
        verify(repository, times(1)).findAll();
    }

    @Test
    void testFindById_Success() {
        // Given
        when(repository.findById(1L)).thenReturn(Optional.of(beneficio1));

        // When
        BeneficioDTO result = service.findById(1L);

        // Then
        assertNotNull(result);
        assertEquals(1L, result.getId());
        assertEquals("Benefício A", result.getNome());
        verify(repository, times(1)).findById(1L);
    }

    @Test
    void testFindById_NotFound() {
        // Given
        when(repository.findById(999L)).thenReturn(Optional.empty());

        // When/Then
        assertThrows(EntityNotFoundException.class, () -> service.findById(999L));
        verify(repository, times(1)).findById(999L);
    }

    @Test
    void testCreate() {
        // Given
        BeneficioDTO newDto = new BeneficioDTO(null, "Novo Benefício", "Descrição", 
                                                new BigDecimal("200.00"), true, null);
        Beneficio saved = new Beneficio();
        saved.setId(3L);
        saved.setNome("Novo Benefício");
        saved.setDescricao("Descrição");
        saved.setValor(new BigDecimal("200.00"));
        saved.setAtivo(true);
        saved.setVersion(0L);

        when(repository.save(any(Beneficio.class))).thenReturn(saved);

        // When
        BeneficioDTO result = service.create(newDto);

        // Then
        assertNotNull(result);
        assertEquals(3L, result.getId());
        assertEquals("Novo Benefício", result.getNome());
        verify(repository, times(1)).save(any(Beneficio.class));
    }

    @Test
    void testUpdate_Success() {
        // Given
        BeneficioDTO updateDto = new BeneficioDTO(1L, "Benefício Atualizado", "Nova Descrição", 
                                                   new BigDecimal("1500.00"), true, 0L);
        when(repository.findById(1L)).thenReturn(Optional.of(beneficio1));
        when(repository.save(any(Beneficio.class))).thenAnswer(invocation -> invocation.getArgument(0));

        // When
        BeneficioDTO result = service.update(1L, updateDto);

        // Then
        assertNotNull(result);
        assertEquals("Benefício Atualizado", result.getNome());
        verify(repository, times(1)).findById(1L);
        verify(repository, times(1)).save(any(Beneficio.class));
    }

    @Test
    void testUpdate_NotFound() {
        // Given
        BeneficioDTO updateDto = new BeneficioDTO(999L, "Nome", "Desc", 
                                                   new BigDecimal("100.00"), true, 0L);
        when(repository.findById(999L)).thenReturn(Optional.empty());

        // When/Then
        assertThrows(EntityNotFoundException.class, () -> service.update(999L, updateDto));
        verify(repository, never()).save(any(Beneficio.class));
    }

    @Test
    void testDelete() {
        // Given
        when(repository.findById(1L)).thenReturn(Optional.of(beneficio1));
        when(repository.save(any(Beneficio.class))).thenAnswer(invocation -> invocation.getArgument(0));

        // When
        service.delete(1L);

        // Then
        verify(repository, times(1)).findById(1L);
        verify(repository, times(1)).save(any(Beneficio.class));
        assertFalse(beneficio1.getAtivo());
    }

    @Test
    void testTransfer() {
        // Given
        TransferRequestDTO request = new TransferRequestDTO(1L, 2L, new BigDecimal("100.00"));
        doNothing().when(ejbService).transfer(1L, 2L, new BigDecimal("100.00"));

        // When
        service.transfer(request);

        // Then
        verify(ejbService, times(1)).transfer(1L, 2L, new BigDecimal("100.00"));
    }
}

