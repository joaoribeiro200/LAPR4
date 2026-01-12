package com.shodrone.dronemanagement.domain;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class DroneModelTest {

    private DroneModel model;

    @BeforeEach
    void setUp() {
        model = new DroneModel("M100", "AcmeCorp", 1);
    }

    @Test
    void addSupportedLanguageReturnsTrueThenFalse() {
        ProgrammingLanguage lang = ProgrammingLanguage.valueOf("Java");

        // first addition succeeds
        assertTrue(model.addSupportedLanguage(lang));
        // duplicate addition fails
        assertFalse(model.addSupportedLanguage(lang));

        // and the exposed set reflects exactly that one entry
        Set<ProgrammingLanguage> langs = model.supportedProgrammingLanguages();
        assertEquals(1, langs.size());
        assertTrue(langs.contains(lang));

        // the returned set is unmodifiable
        assertThrows(UnsupportedOperationException.class,
                () -> langs.add(ProgrammingLanguage.valueOf("Kotlin"))
        );
    }

    @Test
    void addWindToleranceStepReturnsTrueThenFalse() {
        WindToleranceStep step = new WindToleranceStep(5.0, 1.5);

        assertTrue(model.addWindToleranceStep(step));
        assertFalse(model.addWindToleranceStep(step));

        // internal profile copy should contain the mapping
        assertEquals(1.5, model.getWindToleranceProfile().get(5.0));
    }

    @Test
    void toleranceForWithinConfiguredSteps() {
        model.addWindToleranceStep(new WindToleranceStep(5.0, 1.0));
        model.addWindToleranceStep(new WindToleranceStep(10.0, 0.5));

        // ≤5 → tolerance 1.0
        assertEquals(1.0, model.toleranceFor(3.2));
        // >5 and ≤10 → tolerance 0.5
        assertEquals(0.5, model.toleranceFor(7.8));
    }

    @Test
    void toleranceAboveMaxThrowsException() {
        model.addWindToleranceStep(new WindToleranceStep(3.0, 2.0));

        IllegalStateException ex = assertThrows(IllegalStateException.class,
                () -> model.toleranceFor(4.1)
        );
        assertTrue(ex.getMessage().contains("not safe for flight"));
    }
}