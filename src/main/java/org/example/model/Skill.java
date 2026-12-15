package org.example.model;

import org.example.interfaces.Identifiable;

import java.util.Objects;

public class Skill implements Identifiable {
    private Long id;
    private String name;

    public Skill(Long id, String name) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Название навыка не может быть пустым");
        }
        this.id = id;
        this.name = name;
    }

    @Override
    public Long getId() { return id; }
    public String getName() { return name; }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Skill skill)) return false;
        return Objects.equals(name, skill.name);
    }

    @Override
    public int hashCode() { return Objects.hash(name); }
}