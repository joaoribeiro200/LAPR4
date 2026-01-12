package com.shodrone.presentation.drones;

import com.shodrone.dronemanagement.application.ListDroneModelsController;
import com.shodrone.infrastructure.persistence.PersistenceContext;
import eapli.framework.infrastructure.authz.application.AuthzRegistry;
import eapli.framework.presentation.console.AbstractUI;

import java.util.Map;
import java.util.stream.Collectors;

public class ListDroneModelsUI extends AbstractUI {
    private final ListDroneModelsController controller = new ListDroneModelsController(
            AuthzRegistry.authorizationService(), PersistenceContext.repositories().droneModels()
    );

    @Override
    protected boolean doShow() {
        controller.allDroneModels()
                .forEach(dto -> {
                    String windProfile = dto.getWindToleranceProfile().entrySet().stream()
                            .sorted(Map.Entry.comparingByKey())
                            .map(e -> e.getKey() + "m/s→" + e.getValue() + "m")
                            .collect(Collectors.joining("; "));
                    System.out.printf("Name=%s, Maker=%s, Langs=%s, WindProfile=[%s]%n",
                             dto.getModelName(),
                            dto.getManufacturer(), dto.getSupportedLanguages(),
                            windProfile);
                });
        return true;
    }


    @Override
    public String headline() {
        return "List of Drone Models";
    }
}
