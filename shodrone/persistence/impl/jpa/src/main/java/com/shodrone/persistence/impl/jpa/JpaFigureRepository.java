package com.shodrone.persistence.impl.jpa;

import com.shodrone.figuremanagement.domain.Figure;
import com.shodrone.figuremanagement.domain.FigureStatus;
import com.shodrone.figuremanagement.repositories.FigureRepository;
import eapli.framework.domain.repositories.TransactionalContext;
import eapli.framework.infrastructure.repositories.impl.jpa.JpaAutoTxRepository;
import jakarta.persistence.TypedQuery;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class JpaFigureRepository
        extends JpaAutoTxRepository<Figure, Long, Long>
        implements FigureRepository {

    public JpaFigureRepository(TransactionalContext autoTx) {
        super(autoTx, "figureId"); // "figureId" é a propriedade de identidade em Figure
    }

    public JpaFigureRepository(String persistenceUnitName) {
        super(persistenceUnitName, "figureId");
    }

    @Override
    public List<Figure> findActiveFigures() {
        return findByStatus(FigureStatus.ACTIVE);
    }

    @Override
    public List<Figure> findByStatus(FigureStatus status) {
        final TypedQuery<Figure> query = entityManager().createQuery(
                "SELECT f FROM Figure f WHERE f.status = :status", Figure.class);
        query.setParameter("status", status);
        return query.getResultList();
    }
}