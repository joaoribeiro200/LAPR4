package com.shodrone.figuremanagement.repositories;

import com.shodrone.figuremanagement.domain.Figure;
import com.shodrone.figuremanagement.domain.FigureStatus;
import eapli.framework.domain.repositories.DomainRepository;

import java.util.List;

public interface FigureRepository extends DomainRepository<Long, Figure> {

    /**
     * Finds all figures that are currently active.
     *
     * @return A list of active figures.
     */
    List<Figure> findActiveFigures();

    /**
     * Finds figures by their status.
     *
     * @param status The status to filter by.
     * @return A list of figures with the given status.
     */
    List<Figure> findByStatus(FigureStatus status);
}