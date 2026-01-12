package com.shodrone.figuremanagement.domain.valueobjects;

import eapli.framework.domain.model.ValueObject;
import eapli.framework.validations.Preconditions;
import jakarta.persistence.Embeddable;

import java.util.Objects;

@Embeddable
public class CategoryName implements ValueObject, Comparable<CategoryName> {

    private String categoryName;

    protected CategoryName() {
    }

    public CategoryName(final String name) {
        Preconditions.nonEmpty(name, "Category name cannot be empty");
        Preconditions.noneNull("Category name cannot be null");
        this.categoryName = name;
    }

    public static CategoryName valueOf(final String name) {
        return new CategoryName(name);
    }

    public String name() {
        return this.categoryName;
    }

    @Override
    public int compareTo(final CategoryName other) {
        return this.categoryName.compareTo(other.categoryName);
    }

    @Override
    public boolean equals(final Object o) {
        if (this == o) return true;
        if (!(o instanceof CategoryName)) return false;
        CategoryName that = (CategoryName) o;
        return Objects.equals(categoryName, that.categoryName);
    }

    @Override
    public int hashCode() {
        return Objects.hash(categoryName);
    }

    @Override
    public String toString() {
        return categoryName;
    }
}