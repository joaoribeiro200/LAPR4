package com.shodrone.persistence.impl.jpa;

import com.shodrone.figuremanagement.domain.FigureCategory;
import com.shodrone.figuremanagement.domain.valueobjects.CategoryName;
import com.shodrone.figuremanagement.repositories.FigureCategoryRepository;
import jakarta.persistence.TypedQuery;

import java.util.Optional;

public class JpaFigureCategoryRepository extends JpaRepositoryBase<FigureCategory, Long, Long> implements FigureCategoryRepository {
    JpaFigureCategoryRepository(){
        super("id");
    }
    @Override
    public Optional<FigureCategory> findById(Long id) {
        return Optional.ofNullable(entityManager().find(FigureCategory.class, id));
    }

    @Override
    public Optional<FigureCategory> findByName(CategoryName name) {
        final TypedQuery<FigureCategory> query = entityManager().createQuery(
                "SELECT fc FROM FigureCategory fc WHERE fc.name = :name", FigureCategory.class
        );
        query.setParameter("name", name);
        return query.getResultStream().findFirst();
    }

    @Override
    public Iterable<FigureCategory> findAllActive() {
        final TypedQuery<FigureCategory> query = entityManager().createQuery(
                "SELECT fc FROM FigureCategory fc WHERE fc.status = 'ACTIVE'", FigureCategory.class
        );
        return query.getResultList();
    }

    @Override
    public Iterable<FigureCategory> findAll() {
        final TypedQuery<FigureCategory> query = entityManager().createQuery(
                "SELECT fc FROM FigureCategory fc", FigureCategory.class
        );
        return query.getResultList();
    }
}
