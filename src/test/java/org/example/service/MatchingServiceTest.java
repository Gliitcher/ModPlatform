package org.example.service;

import org.example.model.Developer;
import org.example.model.Skill;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.List;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;

class MatchingServiceTest {

    private final MatchingService service = new MatchingService();

    private Developer dev(String login, double rating, String... skills) {
        Developer d = new Developer(null, login, "h", login + "@e", LocalDate.now());
        d.setRating(rating);
        for (String s : skills) d.addSkill(new Skill(null, s));
        return d;
    }

    @Test
    void fullMatchComesFirst() {
        Developer a = dev("a", 4.0, "Java", "Unity");
        Developer b = dev("b", 5.0, "C++");
        Developer c = dev("c", 4.0, "Java");

        List<Developer> result = service.matchDevelopers(
                Set.of("Java", "Unity"), List.of(a, b, c), 5);

        assertThat(result).isNotEmpty();
        assertThat(result.get(0).getLogin()).isEqualTo("a");
    }

    @Test
    void emptyRequiredSkillsGivesZeroScores() {
        Developer a = dev("a", 4.0, "Java");
        List<Developer> result = service.matchDevelopers(Set.of(), List.of(a), 5);
        assertThat(result).hasSize(1);
        assertThat(result.get(0).matchScore(Set.of())).isEqualTo(0.0);
    }

    @Test
    void topNLimitsResult() {
        Developer a = dev("a", 4.0, "Java");
        Developer b = dev("b", 4.0, "Java");
        Developer c = dev("c", 4.0, "Java");

        List<Developer> result = service.matchDevelopers(
                Set.of("Java"), List.of(a, b, c), 2);

        assertThat(result).hasSize(2);
    }
}
