package com.shodrone.dronemanagement.application.viadto;

import com.shodrone.dronemanagement.domain.DroneModel;
import com.shodrone.dronemanagement.domain.ProgrammingLanguage;
import com.shodrone.dronemanagement.domain.WindToleranceStep;
import eapli.framework.representations.dto.DTOParser;
import com.shodrone.dronemanagement.dto.DroneModelDTO;

/**
 * Parser para transformar DroneModelDTO em entidade DroneModel.
 */
public class DroneModelDTOParser implements DTOParser<DroneModelDTO,DroneModel> {

    @Override
    public DroneModel valueOf(final DroneModelDTO dto) {
        final DroneModel model = new DroneModel(
                dto.getModelName(),
                dto.getManufacturer(),
                dto.getMaintenanceThresholdMinutes()
        );
        dto.getSupportedLanguages()
                .forEach(lang -> model.addSupportedLanguage(ProgrammingLanguage.valueOf(lang)));

        dto.getWindToleranceProfile()
                .forEach((maxSpeed, tol) ->
                        model.addWindToleranceStep(WindToleranceStep.valueOf(maxSpeed, tol))
                );

        return model;
    }
}