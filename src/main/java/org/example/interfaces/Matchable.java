package org.example.interfaces;

import java.util.Set;

public interface Matchable {
    double matchScore(Set<String> requiredSkills);
}