package com.shodrone.dronemanagement.domain;

import com.shodrone.dronemanagement.dto.RecordMaintenanceDTO;
import eapli.framework.infrastructure.authz.domain.model.SystemUser;
import eapli.framework.infrastructure.authz.domain.model.Username;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

public class RecordMaintenanceTest {
    private Drone drone;
    private SystemUser user;

    @BeforeEach
    void setUp() {
        drone = mock(Drone.class);
        when(drone.identity()).thenReturn(1L);

        user = mock(SystemUser.class);
        when(user.identity()).thenReturn(Username.valueOf("testuser"));
    }

    @Test
    void ensureRecordMaintenanceCanBeCreatedWithValidData() {
        RecordMaintenance record = new RecordMaintenance(drone, 45, "General maintenance", user, 2L, LocalDateTime.now());

        assertNotNull(record);
        assertEquals(45, record.actualSessionTimeMinutes());
        assertEquals("General maintenance", record.description());
        assertEquals(drone, record.drone());
        assertEquals(user, record.user());
        assertEquals(2L, record.maintenanceTypeId());
        assertNotNull(record.recordedAt());
    }

    @Test
    void ensureRecordMaintenanceThrowsExceptionWhenDroneIsNull() {
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () ->
                new RecordMaintenance(null, 30, "Oil change", user, 1L)
        );
        assertEquals("At least one of the required method parameters is null", ex.getMessage());
    }

    @Test
    void ensureRecordMaintenanceThrowsExceptionWhenUserIsNull() {
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () ->
                new RecordMaintenance(drone, 30, "Oil change", null, 1L)
        );
        assertEquals("At least one of the required method parameters is null", ex.getMessage());
    }

    @Test
    void ensureRecordMaintenanceThrowsExceptionWhenMaintenanceTypeIdIsNull() {
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () ->
                new RecordMaintenance(drone, 30, "Oil change", user, null)
        );
        assertEquals("At least one of the required method parameters is null", ex.getMessage());
    }

    @Test
    void ensureSameAsReturnsTrueForSameId() {
        RecordMaintenance rm1 = new RecordMaintenance(drone, 30, "Checkup", user, 1L);
        RecordMaintenance rm2 = new RecordMaintenance(drone, 30, "Checkup", user, 1L);

        // Use reflection to set private field `id` for testing identity equality
        setId(rm1, 1L);
        setId(rm2, 1L);

        assertTrue(rm1.sameAs(rm2), "sameAs should return true for same ID.");
    }

    @Test
    void ensureSameAsReturnsFalseForDifferentObjects() {
        RecordMaintenance rm = new RecordMaintenance(drone, 30, "Repair", user, 3L);
        assertFalse(rm.sameAs(new Object()));
        assertFalse(rm.sameAs(null));
    }

    @Test
    void ensureToDTOReturnsCorrectValues() {
        RecordMaintenance rm = new RecordMaintenance(drone, 60, "Battery", user, 4L);
        setId(rm, 10L);
        RecordMaintenanceDTO dto = rm.toDTO();

        assertEquals(10L, dto.getLogId());
        assertEquals(1L, dto.getDroneId());
        assertEquals(4L, dto.getMaintenanceTypeId());
        assertEquals(60, dto.getActualSessionTimeMinutes());
        assertEquals("Battery", dto.getDescription());
        assertEquals("testuser", dto.getUsername());
        assertNotNull(dto.getRecordedAt());
    }

    private void setId(RecordMaintenance rm, Long id) {
        try {
            var field = RecordMaintenance.class.getDeclaredField("id");
            field.setAccessible(true);
            field.set(rm, id);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }
}