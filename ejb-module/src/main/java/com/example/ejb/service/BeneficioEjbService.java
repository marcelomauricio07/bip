package com.example.ejb.service;

import com.example.ejb.entity.Beneficio;
import com.example.ejb.exception.SaldoInsuficienteException;
import jakarta.ejb.Stateless;
import jakarta.ejb.TransactionAttribute;
import jakarta.ejb.TransactionAttributeType;
import jakarta.persistence.EntityManager;
import jakarta.persistence.LockModeType;
import jakarta.persistence.OptimisticLockException;
import jakarta.persistence.PersistenceContext;
import java.math.BigDecimal;

/**
 * Serviço EJB para operações de negócio relacionadas a Benefícios.
 * Utiliza optimistic locking para garantir consistência em operações concorrentes.
 */
@Stateless
public class BeneficioEjbService {

    @PersistenceContext
    private EntityManager em;

    /**
     * Método protegido para injetar EntityManager quando usado fora de container EJB.
     * Permite integração com Spring Boot sem usar reflection.
     * 
     * @param entityManager EntityManager do Spring
     */
    protected void setEntityManager(EntityManager entityManager) {
        this.em = entityManager;
    }

    /**
     * Realiza transferência de valor entre dois benefícios.
     * 
     * Implementa validações robustas e optimistic locking para garantir:
     * - Saldo suficiente antes da transferência
     * - Prevenção de saldo negativo
     * - Consistência em operações concorrentes (evita lost updates)
     * - Rollback automático em caso de falha
     * 
     * @param fromId ID do benefício de origem (que terá o valor debitado)
     * @param toId ID do benefício de destino (que terá o valor creditado)
     * @param amount Valor a ser transferido (deve ser positivo)
     * @throws IllegalArgumentException se parâmetros inválidos
     * @throws SaldoInsuficienteException se saldo insuficiente
     * @throws OptimisticLockException se houver conflito de concorrência
     */
    @TransactionAttribute(TransactionAttributeType.REQUIRED)
    public void transfer(Long fromId, Long toId, BigDecimal amount) {
        // Validação de parâmetros
        if (fromId == null || toId == null) {
            throw new IllegalArgumentException("IDs de origem e destino não podem ser nulos");
        }
        
        if (fromId.equals(toId)) {
            throw new IllegalArgumentException("Benefício de origem e destino não podem ser o mesmo");
        }
        
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Valor da transferência deve ser maior que zero");
        }

        // Busca entidades com optimistic locking para prevenir lost updates
        // LockModeType.OPTIMISTIC garante que a versão será verificada no commit
        Beneficio from = em.find(Beneficio.class, fromId, LockModeType.OPTIMISTIC);
        Beneficio to = em.find(Beneficio.class, toId, LockModeType.OPTIMISTIC);

        // Validação de existência das entidades
        if (from == null) {
            throw new IllegalArgumentException("Benefício de origem não encontrado (ID: " + fromId + ")");
        }
        
        if (to == null) {
            throw new IllegalArgumentException("Benefício de destino não encontrado (ID: " + toId + ")");
        }

        // Validação de status ativo
        if (Boolean.FALSE.equals(from.getAtivo())) {
            throw new IllegalArgumentException("Benefício de origem está inativo (ID: " + fromId + ")");
        }
        
        if (Boolean.FALSE.equals(to.getAtivo())) {
            throw new IllegalArgumentException("Benefício de destino está inativo (ID: " + toId + ")");
        }

        // Validação de saldo suficiente
        BigDecimal saldoAtual = from.getValor();
        if (saldoAtual == null || saldoAtual.compareTo(amount) < 0) {
            throw new SaldoInsuficienteException(
                String.format("Saldo insuficiente. Saldo atual: %s, Valor solicitado: %s", 
                    saldoAtual, amount)
            );
        }

        // Realiza a transferência
        BigDecimal novoSaldoOrigem = saldoAtual.subtract(amount);
        BigDecimal novoSaldoDestino = to.getValor().add(amount);

        from.setValor(novoSaldoOrigem);
        to.setValor(novoSaldoDestino);

        // Merge das entidades (optimistic locking será verificado no commit)
        em.merge(from);
        em.merge(to);
        
        // Se houver conflito de versão, OptimisticLockException será lançada
        // e a transação será revertida automaticamente pelo container EJB
    }
}

