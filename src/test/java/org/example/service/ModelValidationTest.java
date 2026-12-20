package org.example.service;

import org.example.model.Customer;
import org.example.model.Deal;
import org.example.model.Order;
import org.example.model.Review;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThatThrownBy;

class ModelValidationTest {

    @Test
    void orderRejectsNegativeBudget() {
        Customer c = new Customer(1L, "c", "h", "e@e", LocalDate.now());
        assertThatThrownBy(() ->
                new Order(2L, c, "Game", "desc", new BigDecimal("-1"), LocalDate.now()))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void orderRejectsEmptyGame() {
        Customer c = new Customer(1L, "c", "h", "e@e", LocalDate.now());
        assertThatThrownBy(() ->
                new Order(2L, c, "  ", "desc", BigDecimal.TEN, LocalDate.now()))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void reviewRejectsRatingOutOfRange() {
        Customer c = new Customer(1L, "c", "h", "e@e", LocalDate.now());
        Order o = new Order(2L, c, "Game", "desc", BigDecimal.TEN, LocalDate.now());
        Deal deal = new Deal(3L, o, BigDecimal.TEN);

        assertThatThrownBy(() -> new Review(4L, deal, c, 6, "bad"))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> new Review(5L, deal, c, 0, "bad"))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void orderStatusTransitionsAreGuarded() {
        Customer c = new Customer(1L, "c", "h", "e@e", LocalDate.now());
        Order o = new Order(2L, c, "Game", "desc", BigDecimal.TEN, LocalDate.now());

        // нельзя принять неподтверждённый заказ
        assertThatThrownBy(o::accept).isInstanceOf(IllegalStateException.class);
    }

    @Test
    void escrowCannotBeReleasedTwice() {
        Customer c = new Customer(1L, "c", "h", "e@e", LocalDate.now());
        Order o = new Order(2L, c, "Game", "desc", BigDecimal.TEN, LocalDate.now());
        Deal deal = new Deal(3L, o, BigDecimal.TEN);

        deal.releaseEscrow();
        assertThatThrownBy(deal::releaseEscrow).isInstanceOf(IllegalStateException.class);
    }
}