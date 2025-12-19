package com.example.backend.config;

import com.example.ejb.service.BeneficioEjbService;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Configuração para integração do EJB Module com Spring Boot.
 * Como Spring Boot não possui container EJB nativo, este bean wrapper
 * instancia o BeneficioEjbService e fornece o EntityManager do Spring.
 */
@Configuration
public class EjbConfig {

    @PersistenceContext
    private EntityManager entityManager;

    /**
     * Cria uma instância do BeneficioEjbService e injeta o EntityManager do Spring.
     * Este é um workaround para usar EJBs em Spring Boot, já que não há container EJB.
     */
    @Bean
    public BeneficioEjbServiceWrapper beneficioEjbServiceWrapper() {
        return new BeneficioEjbServiceWrapper(entityManager);
    }

    /**
     * Wrapper que instancia o BeneficioEjbService e fornece o EntityManager do Spring.
     * Em produção com container EJB real, isso seria desnecessário.
     */
    public static class BeneficioEjbServiceWrapper extends BeneficioEjbService {
        
        public BeneficioEjbServiceWrapper(EntityManager entityManager) {
            // Usa método protegido para injetar EntityManager
            // mais seguro que reflection
            this.setEntityManager(entityManager);
        }
    }
}

