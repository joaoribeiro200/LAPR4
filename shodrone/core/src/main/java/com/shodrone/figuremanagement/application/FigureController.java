package com.shodrone.figuremanagement.application;

import com.shodrone.DSL.DSLPlugin;
import com.shodrone.dronemanagement.domain.DroneType;
import com.shodrone.dronemanagement.repositories.DroneTypeRepository;
import com.shodrone.figuremanagement.domain.Figure;
import com.shodrone.figuremanagement.domain.FigureCategory;
import com.shodrone.figuremanagement.repositories.FigureCategoryRepository;
import com.shodrone.figuremanagement.repositories.FigureRepository;

import java.util.Set;

public class FigureController {

    private final FigureRepository figureRepository;
    private final DroneTypeRepository droneTypeRepository;
    private final FigureCategoryRepository figureCategoryRepository;

    public FigureController(FigureRepository figureRepository, DroneTypeRepository droneTypeRepository,
                            FigureCategoryRepository figureCategoryRepository) {
        this.figureRepository = figureRepository;
        this.droneTypeRepository = droneTypeRepository;
        this.figureCategoryRepository = figureCategoryRepository;
    }

    /**
     * Registers a new figure after validating the DSL description.
     *
     * @param category       the figure category
     * @param description    the DSL description
     * @param isExclusive    whether the figure is exclusive
     * @param droneTypes     the required drone types
     * @return the registered figure
     * @throws IllegalArgumentException if the DSL description is invalid
     */
    public Figure registerFigure(FigureCategory category, String description, boolean isExclusive, Set<DroneType> droneTypes) {
        if (!DSLPlugin.isValid(description)) {
            throw new IllegalArgumentException("Invalid figure DSL description. Please correct the syntax.");
        }

        Figure figure = new Figure(category, description, isExclusive, droneTypes);
        return figureRepository.save(figure);
    }

    public Iterable<FigureCategory> findAllCategories(){
        return figureCategoryRepository.findAllActive();
    }

    public Iterable<DroneType> findAllDroneTypes(){
        return droneTypeRepository.findAll();
    }
}
