package org.example.service;

import org.example.model.Review;

import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.List;

public class RatingService {
    private final double lambda;

    public RatingService(double lambda) {
        this.lambda = lambda;
    }

    public double calculateRating(List<Review> reviews) {
        if (reviews == null || reviews.isEmpty()) return 0.0;
        LocalDateTime now = LocalDateTime.now();
        double totalWeight = 0.0;
        double weightedSum = 0.0;
        for (Review review : reviews) {
            long days = ChronoUnit.DAYS.between(review.getCreatedAt(), now);
            double weight = Math.exp(-lambda * days);
            weightedSum += review.getRating() * weight;
            totalWeight += weight;
        }
        return totalWeight > 0 ? weightedSum / totalWeight : 0.0;
    }
}
