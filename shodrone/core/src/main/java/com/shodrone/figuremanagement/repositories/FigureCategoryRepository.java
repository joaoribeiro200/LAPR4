package com.shodrone.figuremanagement.repositories;
import com.shodrone.figuremanagement.domain.FigureCategory;
import com.shodrone.figuremanagement.domain.valueobjects.CategoryName;
import eapli.framework.domain.repositories.DomainRepository;

import java.util.Optional;

public interface FigureCategoryRepository extends DomainRepository<Long, FigureCategory> {

    /**
     * Busca uma categoria pelo seu ID (chave técnica).
     */
    Optional<FigureCategory> findById(Long id);

    /**
     * Busca uma categoria pelo nome (caso o VO CategoryName seja a identidade principal).
     * Usa ofIdentity() como método por defeito.
     */
    Optional<FigureCategory> findByName(final CategoryName name);

    /**
     * Lista todas as categorias ativas (status = ACTIVE).
     */
    Iterable<FigureCategory> findAllActive();

    Iterable<FigureCategory> findAll();
}

