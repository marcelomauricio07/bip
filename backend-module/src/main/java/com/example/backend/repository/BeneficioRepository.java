package com.example.backend.repository;

import com.example.ejb.entity.Beneficio;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Repository para operações de acesso a dados de Benefício.
 * Usa a entidade do EJB module para integração.
 */
@Repository
public interface BeneficioRepository extends JpaRepository<Beneficio, Long> {

    /**
     * Busca benefícios ativos.
     */
    List<Beneficio> findByAtivoTrue();

    /**
     * Busca benefício por ID se estiver ativo.
     */
    @Query("SELECT b FROM Beneficio b WHERE b.id = :id AND b.ativo = true")
    Optional<Beneficio> findByIdAndAtivoTrue(Long id);
}

