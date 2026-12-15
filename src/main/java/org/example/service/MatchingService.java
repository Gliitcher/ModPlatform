package org.example.service;

import org.example.model.Developer;

import java.util.Comparator;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

public class MatchingService {

    public List<Developer> matchDevelopers(Set<String> requiredSkills,
                                           List<Developer> developers,
                                           int topN) {
        return developers.stream()
                .sorted(Comparator.comparingDouble(
                        (Developer d) -> d.matchScore(requiredSkills)).reversed())
                .limit(topN)
                .collect(Collectors.toList());
    }
}
