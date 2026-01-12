package com.shodrone.dronemanagement.domain;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class MaintenanceTypeTest {

    @Test
    void ensureMaintenanceTypeCanBeCreatedWithValidData() {
        String name = "Battery Replacement";
        String description = "Replace battery";
        Boolean resetsUsageTime = Boolean.TRUE;

        MaintenanceType maintenanceType = new MaintenanceType(name, description, resetsUsageTime);

        assertNotNull(maintenanceType, "MaintenanceType should be created successfully.");
        assertEquals(name, maintenanceType.getName(), "Name should match the provided value.");
        assertEquals(description, maintenanceType.getDescription(), "Description should match the provided value.");
        assertEquals(resetsUsageTime, maintenanceType.getResetsUsageTime(), "ResetsUsageTime should match the provided value.");
    }

    @Test
    void ensureMaintenanceTypeIsTrimmedOnCreation() {
        MaintenanceType maintenanceType = new MaintenanceType("  Trimmed Name  ", "Description", true);
        assertEquals("Trimmed Name", maintenanceType.getName());
    }


    @Test
    void ensureMaintenanceTypeCannotBeCreatedWithNullName() {
        Boolean resetsUsageTime = Boolean.TRUE;

        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> {
            new MaintenanceType(null,  "Replace battery", resetsUsageTime);
        });
        assertEquals("MaintenanceType name cannot be null or empty", exception.getMessage());
    }

    @Test
    void ensureMaintenanceTypeCannotBeCreatedWithEmptyName() {
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> {
            new MaintenanceType("", "Description", Boolean.FALSE);
        });
        assertEquals("MaintenanceType name cannot be null or empty", exception.getMessage());
    }

    @Test
    void ensureMaintenanceTypeCannotBeCreatedWithBlankName() {
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> {
            new MaintenanceType("   ", "Description", Boolean.FALSE);
        });
        assertEquals("MaintenanceType name cannot be null or empty", exception.getMessage(), "Blank name should be treated as empty after trim.");
    }

    @Test
    void ensureResetsUsageTimeIsMandatoryOnCreation() {
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> {
            new MaintenanceType("Valid Name", "Desc", null);
        });
        assertEquals("MaintenanceType resetsUsageTime cannot be null", exception.getMessage());
    }

    // --- sameAs Test (from your original, adjusted for case-insensitivity) ---
    @Test
    void ensureSameAsComparesByNameForBusinessEqualityAndIsCaseInsensitive() {
        MaintenanceType type1 = new MaintenanceType("CHECKUP", "General checkup", Boolean.FALSE);
        MaintenanceType type2 = new MaintenanceType("checkup", "Another checkup description", Boolean.TRUE); // Different case
        MaintenanceType type3 = new MaintenanceType("REPAIR", "General repair", Boolean.FALSE);


        assertTrue(type1.sameAs(type2), "sameAs should be true for same name, different case.");
        assertFalse(type1.sameAs(type3), "sameAs should be false for different names.");
        assertFalse(type1.sameAs(new Object()), "sameAs should be false for different object types.");
        assertFalse(type1.sameAs(null), "sameAs should be false for null comparison.");
    }

    @Test
    void ensureChangeNameUpdatesNameCorrectly() {
        MaintenanceType maintenanceType = new MaintenanceType("Old Name", "Desc", true);
        String newName = "New Valid Name";
        maintenanceType.changeName(newName);
        assertEquals(newName, maintenanceType.getName(), "Name should be updated by changeName.");
    }

    @Test
    void ensureChangeNameTrimsNewName() {
        MaintenanceType maintenanceType = new MaintenanceType("Old Name", "Desc", true);
        maintenanceType.changeName("  New Trimmed Name  ");
        assertEquals("New Trimmed Name", maintenanceType.getName());
    }

    @Test
    void ensureChangeNameThrowsExceptionForNullNewName() {
        MaintenanceType maintenanceType = new MaintenanceType("Initial Name", "Desc", false);
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> {
            maintenanceType.changeName(null);
        });
        assertEquals("MaintenanceType new name cannot be null or empty", exception.getMessage());
    }

    @Test
    void ensureChangeNameThrowsExceptionForEmptyNewName() {
        MaintenanceType maintenanceType = new MaintenanceType("Initial Name", "Desc", false);
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> {
            maintenanceType.changeName("");
        });
        assertEquals("MaintenanceType new name cannot be null or empty", exception.getMessage());
    }

    @Test
    void ensureChangeNameThrowsExceptionForBlankNewName() {
        MaintenanceType maintenanceType = new MaintenanceType("Initial Name", "Desc", false);
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> {
            maintenanceType.changeName("   ");
        });
        assertEquals("MaintenanceType new name cannot be null or empty", exception.getMessage(), "Blank new name should be treated as empty after trim.");
    }

    @Test
    void ensureChangeDescriptionUpdatesDescriptionCorrectly() {
        MaintenanceType maintenanceType = new MaintenanceType("Name", "Old Description", true);
        String newDescription = "New Valid Description";
        maintenanceType.changeDescription(newDescription);
        assertEquals(newDescription, maintenanceType.getDescription(), "Description should be updated by changeDescription.");
    }

    @Test
    void ensureChangeDescriptionAllowsNullNewDescription() {
        MaintenanceType maintenanceType = new MaintenanceType("Name", "Old Description", true);
        maintenanceType.changeDescription(null);
        assertNull(maintenanceType.getDescription(), "Description should be updatable to null.");
    }

    @Test
    void ensureChangeDescriptionAllowsEmptyNewDescription() {
        MaintenanceType maintenanceType = new MaintenanceType("Name", "Old Description", true);
        maintenanceType.changeDescription("");
        assertEquals("", maintenanceType.getDescription(), "Description should be updatable to empty string.");
    }

    @Test
    void ensureChangeResetsUsageTimeUpdatesFlagCorrectly() {
        MaintenanceType maintenanceType = new MaintenanceType("Name", "Desc", true);
        maintenanceType.changeResetsUsageTime(Boolean.FALSE);
        assertEquals(Boolean.FALSE, maintenanceType.getResetsUsageTime(), "ResetsUsageTime should be updated by changeResetsUsageTime.");

        maintenanceType.changeResetsUsageTime(Boolean.TRUE);
        assertEquals(Boolean.TRUE, maintenanceType.getResetsUsageTime(), "ResetsUsageTime should be updated again.");
    }

    @Test
    void ensureChangeResetsUsageTimeThrowsExceptionForNullValue() {
        MaintenanceType maintenanceType = new MaintenanceType("Name", "Desc", true);
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> {
            maintenanceType.changeResetsUsageTime(null);
        });
        assertEquals("MaintenanceType new resetsUsageTime cannot be null", exception.getMessage());
    }
}