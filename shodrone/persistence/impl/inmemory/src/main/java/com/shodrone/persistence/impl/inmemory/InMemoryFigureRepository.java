package com.shodrone.persistence.impl.inmemory;


import com.shodrone.figuremanagement.domain.Figure;
import com.shodrone.figuremanagement.domain.FigureStatus;
import com.shodrone.figuremanagement.repositories.FigureRepository;
import eapli.framework.infrastructure.repositories.impl.inmemory.InMemoryDomainRepository;

import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.StreamSupport;

public class InMemoryFigureRepository
        extends InMemoryDomainRepository<Figure, Long>
        implements FigureRepository {

    static {
        // Opcional: inicializar com dados de exemplo, se necessário para testes
        // InMemoryInitializer.init();
    }

    @Override
    public List<Figure> findActiveFigures() {
        return findByStatus(FigureStatus.ACTIVE);
    }

    @Override
    public List<Figure> findByStatus(FigureStatus status) {
        return StreamSupport.stream(findAll().spliterator(), false)
                .filter(figure -> figure.getStatus() == status)
                .collect(Collectors.toList());
    }
}