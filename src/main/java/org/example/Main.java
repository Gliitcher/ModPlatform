package org.example;

import org.example.model.*;
import org.example.service.MatchingService;
import org.example.service.OrderService;
import org.example.service.RatingService;
import org.example.util.PasswordEncoder;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;

public class Main {

    public static void main(String[] args) {
        System.out.println("=== Симуляция платформы заказа игровых модификаций ===\n");

        PasswordEncoder encoder = new PasswordEncoder();

        Customer customer = new Customer(1L, "ivan", encoder.encode("pass1"),
                "ivan@mail.ru", LocalDate.now());
        customer.replenishBalance(new BigDecimal("15000"));

        Developer dev1 = new Developer(2L, "petr", encoder.encode("pass2"),
                "petr@mail.ru", LocalDate.now());
        Developer dev2 = new Developer(3L, "anna", encoder.encode("pass3"),
                "anna@mail.ru", LocalDate.now());
        Developer dev3 = new Developer(4L, "oleg", encoder.encode("pass4"),
                "oleg@mail.ru", LocalDate.now());

        dev1.addSkill(new Skill(1L, "Java"));
        dev1.addSkill(new Skill(2L, "Unity"));
        dev1.setRating(4.5);

        dev2.addSkill(new Skill(3L, "C++"));
        dev2.addSkill(new Skill(4L, "Unreal Engine"));
        dev2.setRating(4.0);

        dev3.addSkill(new Skill(5L, "Java"));
        dev3.addSkill(new Skill(6L, "Minecraft Modding"));
        dev3.setRating(3.8);

        System.out.println("Пользователи созданы: " + customer.getLogin()
                + ", " + dev1.getLogin() + ", " + dev2.getLogin() + ", " + dev3.getLogin());

        System.out.println("\n--- Этап 1. Создание и публикация заказа ---");
        Order order = new Order(10L, customer, "Minecraft",
                "Добавить новое оружие и броню",
                new BigDecimal("5000"), LocalDate.now().plusDays(14));
        order.publish();
        System.out.println("Заказ #" + order.getId() + ": " + order.getGame()
                + " — " + order.getDescription());
        System.out.println("Бюджет: " + order.getBudget() + ", статус: " + order.getStatus());

        System.out.println("\n--- Этап 2. Отклики исполнителей ---");
        List<Response> responses = new ArrayList<>();
        responses.add(new Response(1L, order, dev1, "Готов выполнить", new BigDecimal("4500")));
        responses.add(new Response(2L, order, dev2, "Могу сделать на Unreal", new BigDecimal("5500")));
        responses.add(new Response(3L, order, dev3, "Я специалист по Minecraft", new BigDecimal("4000")));
        for (Response r : responses) {
            System.out.println("  " + r.getDeveloper().getLogin()
                    + ": " + r.getMessage() + " (" + r.getProposedPrice() + ")");
        }

        System.out.println("\n--- Этап 3. Подбор исполнителей ---");
        MatchingService matchingService = new MatchingService();
        Set<String> required = Set.of("Java", "Minecraft Modding");
        List<Developer> matched = matchingService.matchDevelopers(
                required, List.of(dev1, dev2, dev3), 5);
        for (Developer d : matched) {
            System.out.printf("  %s — %.3f (рейтинг %.1f)%n",
                    d.getLogin(), d.matchScore(required), d.getRating());
        }
        Developer selected = matched.get(0);
        System.out.println("Выбран исполнитель: " + selected.getLogin());
        order.assignDeveloper(selected);

        System.out.println("\n--- Этап 4. Сделка и эскроу ---");
        Deal deal = new Deal(100L, order, order.getBudget());
        deal.holdEscrow();
        System.out.println("Сделка #" + deal.getId() + " создана, сумма: "
                + deal.getAmount() + ", эскроу: " + deal.getEscrowStatus());

        System.out.println("\n--- Этап 5. Разработка и доставка мода ---");
        Mod mod = new Mod(200L, order, "https://storage/mods/order10.zip", "1.0");
        order.deliver();
        System.out.println("Мод доставлен: " + mod.getFileLink()
                + " (версия " + mod.getVersion() + "), статус заказа: " + order.getStatus());

        System.out.println("\n--- Этап 6. Приёмка и оплата ---");
        order.accept();
        deal.releaseEscrow();
        System.out.println("Мод принят, эскроу: " + deal.getEscrowStatus());

        System.out.println("\n--- Этап 7. Отзыв и пересчёт рейтинга ---");
        Review review = new Review(300L, deal, customer, 5,
                "Отличная работа, всё быстро и качественно!");
        RatingService ratingService = new RatingService(0.01);
        List<Review> developerReviews = new ArrayList<>();
        developerReviews.add(review);
        double newRating = ratingService.calculateRating(developerReviews);
        selected.setRating(newRating);
        System.out.printf("Новый рейтинг %s: %.2f%n", selected.getLogin(), newRating);

        order.complete();
        System.out.println("Заказ завершён. Финальный статус: " + order.getStatus());

        System.out.println("\n--- Этап 8. Поиск заказов ---");
        OrderService orderService = new OrderService();
        orderService.addOrder(order);
        Order order2 = new Order(11L, customer, "GTA V",
                "Новый транспорт для сервера",
                new BigDecimal("10000"), LocalDate.now().plusDays(30));
        order2.publish();
        orderService.addOrder(order2);

        System.out.println("Заказов по игре 'Minecraft': "
                + orderService.findByGame("Minecraft").size());
        System.out.println("Заказов с бюджетом 6000–20000: "
                + orderService.findByBudgetRange(new BigDecimal("6000"),
                new BigDecimal("20000")).size());
        System.out.println("Заказов по ключевому слову 'транспорт': "
                + orderService.findByKeyword("транспорт").size());

        System.out.println("\n=== Симуляция завершена ===");
    }
}
