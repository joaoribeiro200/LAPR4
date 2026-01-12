package com.shodrone.figuremanagement.domain;

import com.shodrone.figuremanagement.domain.valueobjects.CategoryName;
import com.shodrone.figuremanagement.dto.FigureCategoryDTO;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

public class FigureCategoryTest {

    @Test
    public void testActivate() {
        FigureCategory category = new FigureCategory(new CategoryName("Test Category"));
        category.deactivate();
        FigureCategoryDTO dto = category.toDTO();
        assertEquals("INACTIVE", dto.getStatus());

        category.activate();
        dto = category.toDTO();
        assertEquals("ACTIVE", dto.getStatus());
    }

    @Test
    public void testDeactivate() {
        FigureCategory category = new FigureCategory(new CategoryName("Test Category"));
        category.deactivate();
        FigureCategoryDTO dto = category.toDTO();
        assertEquals("INACTIVE", dto.getStatus());
    }

    @Test
    public void testToDTO() {
        FigureCategory category = new FigureCategory(new CategoryName("Test Category"));
        FigureCategoryDTO dto = category.toDTO();

        assertNotNull(dto);
        assertEquals("Test Category", dto.getName());
        assertEquals("ACTIVE", dto.getStatus());
    }
}