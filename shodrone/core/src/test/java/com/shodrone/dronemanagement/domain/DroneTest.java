package com.shodrone.dronemanagement.domain;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class DroneTest {

    private SerialNumber sn;
    private DroneModel model;
    private Drone drone;

    @BeforeEach
    void setUp() {
        sn = SerialNumber.valueOf("SN12345");
        model = new DroneModel("ModelX", "AcmeCorp", 1);
        drone = new Drone(sn, model);
    }

    @Test
    void validDroneIsCreated() {
        assertEquals(sn, drone.serialNumber());
        assertEquals(model, drone.model());
        // default status on creation
        assertEquals(DroneStatus.ACTIVATED, drone.status());
    }

    @Test
    void nullModelThrowsException() {
        assertThrows(IllegalArgumentException.class, () -> new Drone(sn, null));
    }

    @Test
    void deactivateSetsDeactivated() {
        drone.deactivate();
        assertEquals(DroneStatus.DEACTIVATED, drone.status());
    }

    @Test
    void setToMaintenanceSetsMaintenance() {
        drone.setToMaintenance();
        assertEquals(DroneStatus.MAINTENANCE, drone.status());
    }

    @Test
    void activateFromAnyStateResetsToActivated() {
        drone.deactivate();
        assertEquals(DroneStatus.DEACTIVATED, drone.status());
        drone.activate();
        assertEquals(DroneStatus.ACTIVATED, drone.status());

        drone.setToMaintenance();
        assertEquals(DroneStatus.MAINTENANCE, drone.status());
        drone.activate();
        assertEquals(DroneStatus.ACTIVATED, drone.status());
    }

    @Test
    void toDTOContainsAllFields() {
        var dto = drone.toDTO();
        assertEquals(sn.toString(), dto.getSerialNumber());
        assertEquals(model.toDTO().getModelName(), dto.getModelName());
        assertEquals(DroneStatus.ACTIVATED.name(), dto.getStatus());
    }
}