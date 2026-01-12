package com.shodrone.figuremanagement.domain;

import com.shodrone.figuremanagement.dto.FigureCategoryDTO;
import eapli.framework.domain.model.AggregateRoot;
import eapli.framework.domain.model.DomainEntities;
import com.shodrone.figuremanagement.domain.valueobjects.CategoryName;
import eapli.framework.representations.RepresentationBuilder;
import eapli.framework.representations.Representationable;
import eapli.framework.representations.dto.DTOable;
import jakarta.persistence.*;
import java.time.LocalDateTime;
import java.util.Objects;

@Entity
public class FigureCategory implements AggregateRoot<Long>, DTOable<FigureCategoryDTO>, Representationable {

    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Embedded
    @Column(nullable = false, unique = true)
    private CategoryName name;

    @Enumerated(EnumType.STRING)
    public FigureCategoryStatus status;

    private LocalDateTime createdOn;
    private LocalDateTime lastUpdatedOn;

    protected FigureCategory() {
        // for JPA
    }

    public FigureCategory(CategoryName name) {
        this.name = name;
        this.status = FigureCategoryStatus.ACTIVE;
        this.createdOn = LocalDateTime.now();
        this.lastUpdatedOn = createdOn;
    }

    //us 246
    public void updateName(CategoryName newName) {
        this.name = newName;
        this.lastUpdatedOn = LocalDateTime.now();
    }

    //us248 inactivate
    public void deactivate() {
        this.status = FigureCategoryStatus.INACTIVE;
        this.lastUpdatedOn = LocalDateTime.now();
    }

    //us248 activate
    public void activate() {
        this.status = FigureCategoryStatus.ACTIVE;
        this.lastUpdatedOn = LocalDateTime.now();
    }

    public boolean isActive() {
        return this.status == FigureCategoryStatus.ACTIVE;
    }

    public CategoryName getName(){
        return name;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof FigureCategory)) return false;
        FigureCategory that = (FigureCategory) o;
        return Objects.equals(id, that.id) &&
                Objects.equals(name, that.name) &&
                status == that.status;
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, name, status);
    }

    @Override
    public boolean sameAs(Object other) {
        if (!(other instanceof FigureCategory)) {
            return false;
        }
        final FigureCategory that = (FigureCategory) other;
        return DomainEntities.areEqual(this, that);
    }

    @Override
    public String toString() {
        return "FigureCategory{" +
                "id=" + id +
                ", name=" + name +
                ", status=" + status +
                ", createdOn=" + createdOn +
                ", lastUpdatedOn=" + lastUpdatedOn +
                '}';
    }

    @Override
    public Long identity() {
        return null;
    }

    public FigureCategoryDTO toDTO() {
        return new FigureCategoryDTO(
                id != null ? id.toString() : null,
                name != null ? name.toString() : null,
                status != null ? status.name() : null,
                createdOn,
                lastUpdatedOn
        );
    }
    @Override
    public <R> R buildRepresentation(final RepresentationBuilder<R> builder) {
        return builder.startObject("FigureCategory")
                .withProperty("id", id != null ? id.toString() : null)
                .withProperty("name", name != null ? name.toString() : null)
                .withProperty("status", status != null ? status.name() : null)
                .withProperty("createdOn", createdOn != null ? createdOn.toString() : null)
                .withProperty("lastUpdatedOn", lastUpdatedOn != null ? lastUpdatedOn.toString() : null)
                .endObject().build();
    }
}
