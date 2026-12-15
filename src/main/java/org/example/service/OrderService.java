package org.example.service;

import org.example.interfaces.Searchable;
import org.example.model.Order;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Predicate;
import java.util.stream.Collectors;

public class OrderService implements Searchable<Order> {
    private final List<Order> orders = new ArrayList<>();

    public void addOrder(Order order) {
        orders.add(order);
    }

    @Override
    public List<Order> search(Predicate<Order> filter) {
        return orders.stream().filter(filter).collect(Collectors.toList());
    }

    public List<Order> findByGame(String game) {
        return search(o -> o.getGame().equalsIgnoreCase(game));
    }

    public List<Order> findByBudgetRange(BigDecimal min, BigDecimal max) {
        return search(o -> o.getBudget().compareTo(min) >= 0
                && o.getBudget().compareTo(max) <= 0);
    }

    public List<Order> findByKeyword(String keyword) {
        String lower = keyword.toLowerCase();
        return search(o -> o.getDescription() != null
                && o.getDescription().toLowerCase().contains(lower));
    }
}