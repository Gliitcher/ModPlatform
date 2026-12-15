package org.example.model;

import org.example.interfaces.Matchable;
import org.example.interfaces.RatingCalculable;
import org.example.model.enums.Role;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.HashSet;
import java.util.Set;
import java.util.stream.Collectors;

public class Developer extends User implements RatingCalculable, Matchable {
    private double rating;
    private String specialization;
    private String portfolio;
    private BigDecimal rate;
    private Set<Skill> skills = new HashSet<>();

    public Developer(Long id, String login, String passwordHash,
                     String email, LocalDate registrationDate) {
        super(id, login, passwordHash, email, Role.DEVELOPER, registrationDate);
        this.rating = 0.0;
        this.rate = BigDecimal.ZERO;
    }

    @Override
    public double calculateRating() { return rating; }

    @Override
    public double matchScore(Set<String> requiredSkills) {
        if (requiredSkills == null || requiredSkills.isEmpty()) return 0.0;
        Set<String> ownSkills = skills.stream()
                .map(Skill::getName)
                .collect(Collectors.toSet());
        if (ownSkills.isEmpty()) return 0.3 * (rating / 5.0);

        long intersection = requiredSkills.stream().filter(ownSkills::contains).count();
        Set<String> union = new HashSet<>(requiredSkills);
        union.addAll(ownSkills);
        double jaccard = union.isEmpty() ? 0.0 : (double) intersection / union.size();
        return 0.7 * jaccard + 0.3 * (rating / 5.0);
    }

    @Override
    public boolean hasAccess(String resource) {
        return "order:view".equals(resource) || "response:create".equals(resource);
    }

    public void addSkill(Skill skill) {
        if (skill != null) skills.add(skill);
    }

    public double getRating() { return rating; }
    public void setRating(double rating) { this.rating = rating; }
    public String getSpecialization() { return specialization; }
    public void setSpecialization(String specialization) { this.specialization = specialization; }
    public String getPortfolio() { return portfolio; }
    public void setPortfolio(String portfolio) { this.portfolio = portfolio; }
    public BigDecimal getRate() { return rate; }
    public void setRate(BigDecimal rate) { this.rate = rate; }
    public Set<Skill> getSkills() { return skills; }
}