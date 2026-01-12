package com.shodrone.dronemanagement.domain;

import com.shodrone.dronemanagement.dto.UsageLogDTO;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

public class UsageLogTest {

    private Drone mockDrone;

    @BeforeEach
    void setUp() {
        mockDrone = mock(Drone.class);
        when(mockDrone.identity()).thenReturn(1L);
    }

    @Test
    void ensureUsageLogCanBeCreatedWithValidData() {
        int sessionTime = 45;
        String description = "Routine flight";
        UsageLog usageLog = new UsageLog(mockDrone, sessionTime, description);

        assertNotNull(usageLog);
        assertEquals(sessionTime, usageLog.sessionUsageTimeMinutes());
        assertEquals(description, usageLog.description());
        assertEquals(mockDrone, usageLog.drone());
        assertNotNull(usageLog.recordedAt());
    }

    @Test
    void ensureUsageLogCanBeCreatedWithCustomRecordedAt() {
        int sessionTime = 30;
        String description = "Custom timestamp";
        LocalDateTime customTime = LocalDateTime.of(2023, 12, 25, 10, 0);
        UsageLog usageLog = new UsageLog(mockDrone, sessionTime, description, customTime);

        assertEquals(customTime, usageLog.recordedAt());
    }

    @Test
    void ensureUsageLogCannotBeCreatedWithNullDrone() {
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () ->
                new UsageLog(null, 30, "Test flight")
        );
        assertEquals("Drone cannot be null for a usage log.", ex.getMessage());
    }

    @Test
    void ensureUsageLogCannotBeCreatedWithZeroSessionTime() {
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () ->
                new UsageLog(mockDrone, 0, "Invalid session time")
        );
        assertEquals("Session usage time must be positive.", ex.getMessage());
    }

    @Test
    void ensureUsageLogCannotBeCreatedWithNegativeSessionTime() {
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () ->
                new UsageLog(mockDrone, -10, "Invalid session time")
        );
        assertEquals("Session usage time must be positive.", ex.getMessage());
    }

    @Test
    void ensureToDTOMapsCorrectly() {
        LocalDateTime timestamp = LocalDateTime.of(2024, 5, 1, 8, 30);
        UsageLog usageLog = new UsageLog(mockDrone, 60, "DTO conversion", timestamp);
        UsageLogDTO dto = usageLog.toDTO();

        assertNotNull(dto);
        assertEquals(mockDrone.identity(), dto.getDroneId());
        assertEquals(timestamp, dto.getRecordedAt());
        assertEquals(60, dto.getMinutesUsed());
        assertEquals("DTO conversion", dto.getDescription());
    }

    @Test
    void ensureSameAsComparesCorrectly() {
        UsageLog log1 = new UsageLog(mockDrone, 60, "Flight log", LocalDateTime.now());
        UsageLog log2 = new UsageLog(mockDrone, 60, "Flight log", log1.recordedAt());

        // Same object
        assertTrue(log1.sameAs(log1));

        // Equivalent but different instances
        assertTrue(log1.sameAs(log2));

        // Different session time
        UsageLog log3 = new UsageLog(mockDrone, 30, "Flight log", log1.recordedAt());
        assertFalse(log1.sameAs(log3));

        // Different object type
        assertFalse(log1.sameAs("not a usage log"));

        // Null comparison
        assertFalse(log1.sameAs(null));
    }

    @Test
    void ensureHashCodeIsConsistent() {
        UsageLog log1 = new UsageLog(mockDrone, 45, "Consistent hash", LocalDateTime.now());
        UsageLog log2 = new UsageLog(mockDrone, 45, "Consistent hash", log1.recordedAt());

        assertEquals(log1.hashCode(), log2.hashCode(), "HashCode should be consistent for equal objects.");
    }

    @Test
    void ensureToStringContainsImportantInformation() {
        UsageLog usageLog = new UsageLog(mockDrone, 50, "Inspect log");
        String result = usageLog.toString();
        assertTrue(result.contains("50") && result.contains("Inspect log"));
    }
}