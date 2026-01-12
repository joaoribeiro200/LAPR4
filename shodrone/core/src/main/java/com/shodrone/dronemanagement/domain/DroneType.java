package com.shodrone.dronemanagement.domain;

import eapli.framework.domain.model.AggregateRoot;
import eapli.framework.validations.Preconditions;
import jakarta.persistence.*;
import java.util.Objects;

@Entity
@Table(name = "drone_types")
public class DroneType implements AggregateRoot<Long> {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "drone_type_id")
    private Long id;

    @Column(name = "name", nullable = false, unique = true, length = 100)
    private String name;

    @Column(name = "description", length = 500)
    private String description;

    protected DroneType() {
        // Construtor para JPA
    }

    public DroneType(String name, String description) {
        Preconditions.nonEmpty(name, "Drone type name cannot be empty.");
        this.name = name;
        this.description = description;
    }

    public Long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getDescription() {
        return description;
    }

    @Override
    public boolean sameAs(Object other) {
        if (!(other instanceof DroneType)) {
            return false;
        }
        final DroneType that = (DroneType) other;
        // A comparação pode ser baseada no nome se for uma chave natural única antes da persistência
        return Objects.equals(this.name, that.name) || (this.id != null && Objects.equals(this.id, that.id));
    }

    @Override
    public Long identity() {
        return this.id;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        DroneType droneType = (DroneType) o;
        // Se o ID não for nulo, compara pelo ID; caso contrário, pode comparar por outros campos de negócio
        if (id != null && droneType.id != null) {
            return Objects.equals(id, droneType.id);
        }
        return Objects.equals(name, droneType.name); // Fallback para nome se IDs não estiverem disponíveis
    }

    @Override
    public int hashCode() {
        // Usa o nome se o ID for nulo, para consistência com equals
        return id != null ? Objects.hash(id) : Objects.hash(name);
    }

    @Override
    public String toString() {
        return "DroneType{" +
                "id=" + id +
                ", name='" + name + '\'' +
                '}';
    }
}