package com.shodrone.persistence.impl.jpa;

import com.shodrone.dronemanagement.domain.DroneType;
import com.shodrone.dronemanagement.repositories.DroneTypeRepository;

public class JpaDroneTypesRepository extends JpaRepositoryBase<DroneType, Long, Long>
        implements DroneTypeRepository {
    JpaDroneTypesRepository(){
        super("id");
    }
}
