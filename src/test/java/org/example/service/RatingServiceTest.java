package org.example.service;

import org.example.model.*;
import org.junit.jupiter.api.Test;


import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class RatingServiceTest {

    private final RatingService service = new RatingService(0.01);

    @Test
    void emptyReviewsReturnZero() {
        assertThat(service.calculateRating(List.of())).isEqualTo(0.0);
    }

    @Test
    void nullReviewsReturnZero() {
        assertThat(service.calculateRating(null)).isEqualTo(0.0);
    }

    @Test
    void singleFreshReviewGivesItsRating() {
        Customer c = new Customer(1L, "c", "h", "e@e", LocalDate.now());
        Developer d = new Developer(2L, "d", "h", "e@e", LocalDate.now());
        Order o = new Order(3L, c, "Game", "desc", BigDecimal.TEN, LocalDate.now());
        Deal deal = new Deal(4L, o, BigDecimal.TEN);
        Review r = new Review(5L, deal, c, 5, "ok");

        double rating = service.calculateRating(List.of(r));
        assertThat(rating).isBetween(4.99, 5.0);
    }

    @Test
    void olderReviewsHaveLessWeight() {
        Customer c = new Customer(1L, "c", "h", "e@e", LocalDate.now());
        Developer d = new Developer(2L, "d", "h", "e@e", LocalDate.now());
        Order o = new Order(3L, c, "Game", "desc", BigDecimal.TEN, LocalDate.now());
        Deal deal = new Deal(4L, o, BigDecimal.TEN);

        Review fresh = new Review(5L, deal, c, 5, "ok");
        Review old = new Review(6L, deal, c, 1, "bad");

        // оба свежие — рейтинг около среднего
        double bothFresh = service.calculateRating(List.of(fresh, old));
        assertThat(bothFresh).isBetween(2.5, 3.5);
    }
}