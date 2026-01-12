package com.shodrone.dronemanagement.application;

import com.shodrone.dronemanagement.domain.Drone;
import com.shodrone.dronemanagement.domain.RecordMaintenance;
import com.shodrone.dronemanagement.repositories.DroneRepository;
import com.shodrone.usermanagement.domain.ShodroneRoles;
import eapli.framework.infrastructure.authz.application.AuthorizationService;
import eapli.framework.infrastructure.authz.domain.model.SystemUser;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class ListMaintenanceHistoryControllerTest {

    private ListMaintenanceHistoryController controller;
    private DroneRepository droneRepository;
    private AuthorizationService authz;
    private Drone mockDrone;
    private SystemUser mockUser;
    private List<RecordMaintenance> mockRecordHistory;

    @BeforeEach
    void setUp() {
        droneRepository = mock(DroneRepository.class);
        authz = mock(AuthorizationService.class);
        controller = new ListMaintenanceHistoryController(authz, droneRepository);

        // Setup mock drone
        mockDrone = mock(Drone.class);
        mockUser = mock(SystemUser.class);
        mockRecordHistory = new ArrayList<>();
    }

    @Test
    void ensureListAllDronesReturnsAllDrones() {
        List<Drone> drones = List.of(mockDrone);
        when(droneRepository.findAll()).thenReturn(drones);

        Iterable<Drone> result = controller.listAllDrones();

        assertNotNull(result);
        assertEquals(drones, result);
        verify(droneRepository).findAll();
    }

    @Test
    void ensureListMaintenanceRecordsBetweenDatesReturnsCorrectRecords() {
        String serialNumber = "DRONE123";
        LocalDate startDate = LocalDate.now().minusDays(7);
        LocalDate endDate = LocalDate.now();

        when(droneRepository.findBySerialNumber(serialNumber)).thenReturn(Optional.of(mockDrone));
        when(mockDrone.getRecordHistory()).thenReturn(mockRecordHistory);
        when(authz.isAuthenticatedUserAuthorizedTo(ShodroneRoles.DRONE_TECH)).thenReturn(true);

        List<RecordMaintenance> result = controller.listMaintenanceRecordsBetweenDates(serialNumber, startDate, endDate);

        assertNotNull(result);
        verify(droneRepository).findBySerialNumber(serialNumber);
        verify(mockDrone).getRecordHistory();
    }

    @Test
    void ensureListMaintenanceRecordsBetweenDatesThrowsExceptionForInvalidDateRange() {
        String serialNumber = "DRONE123";
        LocalDate startDate = LocalDate.now();
        LocalDate endDate = startDate.minusDays(1);

        assertThrows(IllegalArgumentException.class, () ->
            controller.listMaintenanceRecordsBetweenDates(serialNumber, startDate, endDate));
    }

    @Test
    void ensureListMaintenanceRecordsBetweenDatesThrowsExceptionForNonExistentDrone() {
        String serialNumber = "NON_EXISTENT";
        LocalDate startDate = LocalDate.now().minusDays(7);
        LocalDate endDate = LocalDate.now();

        when(droneRepository.findBySerialNumber(serialNumber)).thenReturn(Optional.empty());
        when(authz.isAuthenticatedUserAuthorizedTo(ShodroneRoles.DRONE_TECH)).thenReturn(true);

        assertThrows(IllegalArgumentException.class, () ->
            controller.listMaintenanceRecordsBetweenDates(serialNumber, startDate, endDate));
    }

    @Test
    void ensureListMaintenanceRecordsBetweenDatesHandlesEmptyResultSet() {
        String serialNumber = "DRONE123";
        LocalDate startDate = LocalDate.now().minusDays(7);
        LocalDate endDate = LocalDate.now();

        when(droneRepository.findBySerialNumber(serialNumber)).thenReturn(Optional.of(mockDrone));
        when(mockDrone.getRecordHistory()).thenReturn(new ArrayList<>());
        when(authz.isAuthenticatedUserAuthorizedTo(ShodroneRoles.DRONE_TECH)).thenReturn(true);

        List<RecordMaintenance> result = controller.listMaintenanceRecordsBetweenDates(serialNumber, startDate, endDate);

        assertNotNull(result);
        assertTrue(result.isEmpty());
    }

    @Test
    void ensureListAllMaintenanceRecordsReturnsAllRecords() {
        String serialNumber = "DRONE123";

        when(droneRepository.findBySerialNumber(serialNumber)).thenReturn(Optional.of(mockDrone));
        when(mockDrone.getRecordHistory()).thenReturn(mockRecordHistory);
        when(authz.isAuthenticatedUserAuthorizedTo(ShodroneRoles.DRONE_TECH)).thenReturn(true);

        List<RecordMaintenance> result = controller.listAllMaintenanceRecords(serialNumber);

        assertNotNull(result);
        assertEquals(mockRecordHistory, result);
        verify(droneRepository).findBySerialNumber(serialNumber);
        verify(mockDrone).getRecordHistory();
    }

    @Test
    void ensureListAllMaintenanceRecordsThrowsExceptionForNonExistentDrone() {
        String serialNumber = "NON_EXISTENT";

        when(droneRepository.findBySerialNumber(serialNumber)).thenReturn(Optional.empty());
        when(authz.isAuthenticatedUserAuthorizedTo(ShodroneRoles.DRONE_TECH)).thenReturn(true);

        assertThrows(IllegalArgumentException.class, () ->
            controller.listAllMaintenanceRecords(serialNumber));
    }
} 