package org.example;

import org.example.model.*;
import org.example.model.enums.OrderStatus;
import org.example.repository.*;
import org.example.service.MatchingService;
import org.example.service.RatingService;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;
import java.util.Scanner;
import java.util.Set;
import java.util.stream.Collectors;

public class ConsoleApp {

    private static final Scanner SCANNER = new Scanner(System.in);
    private static final UserDao USER_DAO = new UserDao();
    private static final OrderDao ORDER_DAO = new OrderDao();
    private static final DealDao DEAL_DAO = new DealDao();
    private static final ModDao MOD_DAO = new ModDao();
    private static final ReviewDao REVIEW_DAO = new ReviewDao();
    private static final MatchingService MATCHING_SERVICE = new MatchingService();
    private static final RatingService RATING_SERVICE = new RatingService(0.01);

    public static void main(String[] args) {
        System.out.println("=== Платформа заказа игровых модификаций ===");
        while (true) {
            printMenu();
            int choice = readInt("Выберите пункт: ");
            try {
                switch (choice) {
                    case 1 -> showUsers();
                    case 2 -> addCustomer();
                    case 3 -> addDeveloper();
                    case 4 -> addAdmin();
                    case 5 -> createOrder();
                    case 6 -> showOrders();
                    case 7 -> publishOrder();
                    case 8 -> matchDevelopers();
                    case 9 -> assignDeveloperAndCreateDeal();
                    case 10 -> deliverMod();
                    case 11 -> acceptAndComplete();
                    case 12 -> leaveReview();
                    case 13 -> searchOrders();
                    case 0 -> { System.out.println("Выход."); return; }
                    default -> System.out.println("Нет такого пункта.");
                }
            } catch (Exception e) {
                System.out.println("Ошибка: " + e.getMessage());
            }
        }
    }

    private static void printMenu() {
        System.out.println("""

                --- Меню ---
                1. Показать всех пользователей
                2. Добавить заказчика
                3. Добавить исполнителя
                4. Добавить администратора
                5. Создать заказ
                6. Показать все заказы
                7. Опубликовать заказ
                8. Подобрать исполнителей для заказа
                9. Назначить исполнителя и создать сделку
                10. Доставить мод
                11. Принять заказ и завершить
                12. Оставить отзыв
                13. Поиск заказов
                0. Выход
                """);
    }

    private static void showUsers() throws SQLException {
        List<User> users = USER_DAO.findAll();
        if (users.isEmpty()) {
            System.out.println("Пользователей нет.");
            return;
        }
        for (User u : users) {
            System.out.printf("id=%d, логин=%s, роль=%s, email=%s%n",
                    u.getId(), u.getLogin(), u.getRole(), u.getEmail());
        }
    }

    private static void addCustomer() throws SQLException {
        String login = readLine("Логин: ");
        String password = readLine("Пароль: ");
        String email = readLine("Email: ");
        Customer customer = new Customer(null, login, Integer.toHexString(password.hashCode()),
                email, LocalDate.now());
        BigDecimal balance = readBigDecimal("Баланс: ");
        customer.replenishBalance(balance);
        USER_DAO.save(customer);
        System.out.println("Заказчик создан, id=" + customer.getId());
    }

    private static void addDeveloper() throws SQLException {
        String login = readLine("Логин: ");
        String password = readLine("Пароль: ");
        String email = readLine("Email: ");
        Developer developer = new Developer(null, login, Integer.toHexString(password.hashCode()),
                email, LocalDate.now());
        System.out.println("Введите навыки через запятую (например: Java,Unity):");
        String skillsLine = readLine("Навыки: ");
        for (String part : skillsLine.split(",")) {
            String name = part.trim();
            if (!name.isEmpty()) developer.addSkill(new Skill(null, name));
        }
        USER_DAO.save(developer);
        System.out.println("Исполнитель создан, id=" + developer.getId());
    }

    private static void addAdmin() throws SQLException {
        String login = readLine("Логин: ");
        String password = readLine("Пароль: ");
        String email = readLine("Email: ");
        int level = readInt("Уровень доступа (0–10): ");
        Admin admin = new Admin(null, login, Integer.toHexString(password.hashCode()),
                email, LocalDate.now(), level);
        USER_DAO.save(admin);
        System.out.println("Администратор создан, id=" + admin.getId());
    }

    private static void createOrder() throws SQLException {
        Long customerId = readLong("id заказчика: ");
        User user = USER_DAO.findById(customerId)
                .orElseThrow(() -> new IllegalArgumentException("Заказчик не найден"));
        if (!(user instanceof Customer customer)) {
            throw new IllegalArgumentException("Пользователь не является заказчиком");
        }
        String game = readLine("Игра: ");
        String description = readLine("Описание: ");
        BigDecimal budget = readBigDecimal("Бюджет: ");
        int days = readInt("Срок, дней: ");
        Order order = new Order(null, customer, game, description, budget,
                LocalDate.now().plusDays(days));
        ORDER_DAO.save(order);
        System.out.println("Заказ создан, id=" + order.getId() + ", статус=" + order.getStatus());
    }

    private static void showOrders() throws SQLException {
        List<Order> orders = ORDER_DAO.findAll();
        if (orders.isEmpty()) {
            System.out.println("Заказов нет.");
            return;
        }
        for (Order o : orders) {
            System.out.printf("id=%d, игра=%s, бюджет=%s, статус=%s, заказчик=%s, исполнитель=%s%n",
                    o.getId(), o.getGame(), o.getBudget(), o.getStatus(),
                    o.getCustomer().getLogin(),
                    o.getDeveloper() == null ? "не назначен" : o.getDeveloper().getLogin());
        }
    }

    private static void publishOrder() throws SQLException {
        Long orderId = readLong("id заказа: ");
        Order order = ORDER_DAO.findById(orderId)
                .orElseThrow(() -> new IllegalArgumentException("Заказ не найден"));
        order.publish();
        ORDER_DAO.updateStatus(orderId, OrderStatus.PUBLISHED);
        System.out.println("Заказ опубликован.");
    }

    private static void matchDevelopers() throws SQLException {
        Long orderId = readLong("id заказа: ");
        Order order = ORDER_DAO.findById(orderId)
                .orElseThrow(() -> new IllegalArgumentException("Заказ не найден"));
        System.out.println("Введите требуемые навыки через запятую:");
        Set<String> required = List.of(readLine("Навыки: ").split(",")).stream()
                .map(String::trim).filter(s -> !s.isEmpty()).collect(Collectors.toSet());
        List<Developer> developers = USER_DAO.findAll().stream()
                .filter(u -> u instanceof Developer)
                .map(u -> (Developer) u)
                .collect(Collectors.toList());
        List<Developer> matched = MATCHING_SERVICE.matchDevelopers(required, developers, 5);
        if (matched.isEmpty()) {
            System.out.println("Исполнители не найдены.");
            return;
        }
        for (Developer d : matched) {
            System.out.printf("id=%d, логин=%s, score=%.3f, рейтинг=%.2f%n",
                    d.getId(), d.getLogin(), d.matchScore(required), d.getRating());
        }
    }

    private static void assignDeveloperAndCreateDeal() throws SQLException {
        Long orderId = readLong("id заказа: ");
        Long developerId = readLong("id исполнителя: ");
        Order order = ORDER_DAO.findById(orderId)
                .orElseThrow(() -> new IllegalArgumentException("Заказ не найден"));
        User user = USER_DAO.findById(developerId)
                .orElseThrow(() -> new IllegalArgumentException("Исполнитель не найден"));
        if (!(user instanceof Developer developer)) {
            throw new IllegalArgumentException("Пользователь не является исполнителем");
        }
        order.assignDeveloper(developer);
        ORDER_DAO.assignDeveloper(orderId, developerId);
        Deal deal = DEAL_DAO.create(order, order.getBudget());
        System.out.println("Исполнитель назначен, сделка создана, id=" + deal.getId()
                + ", эскроу=HELD");
    }

    private static void deliverMod() throws SQLException {
        Long orderId = readLong("id заказа: ");
        Order order = ORDER_DAO.findById(orderId)
                .orElseThrow(() -> new IllegalArgumentException("Заказ не найден"));
        order.deliver();
        ORDER_DAO.updateStatus(orderId, OrderStatus.DELIVERED);
        String link = readLine("Ссылка на файл: ");
        String version = readLine("Версия: ");
        long modId = MOD_DAO.save(orderId, link, version);
        System.out.println("Мод доставлен, id=" + modId + ", статус заказа=" + order.getStatus());
    }

    private static void acceptAndComplete() throws SQLException {
        Long orderId = readLong("id заказа: ");
        Order order = ORDER_DAO.findById(orderId)
                .orElseThrow(() -> new IllegalArgumentException("Заказ не найден"));
        order.accept();
        ORDER_DAO.updateStatus(orderId, OrderStatus.ACCEPTED);
        Deal deal = DEAL_DAO.findByOrderId(orderId)
                .orElseThrow(() -> new IllegalArgumentException("Сделка не найдена"));
        DEAL_DAO.releaseEscrow(deal.getId());
        order.complete();
        ORDER_DAO.updateStatus(orderId, OrderStatus.COMPLETED);
        System.out.println("Заказ принят и завершён, эскроу освобождён.");
    }

    private static void leaveReview() throws SQLException {
        Long orderId = readLong("id заказа: ");
        Order order = ORDER_DAO.findById(orderId)
                .orElseThrow(() -> new IllegalArgumentException("Заказ не найден"));
        if (order.getDeveloper() == null) {
            throw new IllegalArgumentException("У заказа нет исполнителя");
        }
        Deal deal = DEAL_DAO.findByOrderId(orderId)
                .orElseThrow(() -> new IllegalArgumentException("Сделка не найдена"));
        int rating = readInt("Оценка (1–5): ");
        String text = readLine("Текст отзыва: ");
        REVIEW_DAO.save(deal.getId(), order.getCustomer().getId(), rating, text);

        List<Review> reviews = REVIEW_DAO.findByDeveloperId(order.getDeveloper().getId());
        double newRating = RATING_SERVICE.calculateRating(reviews);
        USER_DAO.updateDeveloperRating(order.getDeveloper().getId(), newRating);
        System.out.printf("Отзыв сохранён. Новый рейтинг исполнителя: %.2f%n", newRating);
    }

    private static void searchOrders() throws SQLException {
        System.out.println("1 — по игре, 2 — по бюджету, 3 — по ключевому слову");
        int mode = readInt("Режим: ");
        List<Order> orders = ORDER_DAO.findAll();
        List<Order> result;
        switch (mode) {
            case 1 -> {
                String game = readLine("Игра: ");
                result = orders.stream()
                        .filter(o -> o.getGame().equalsIgnoreCase(game))
                        .collect(Collectors.toList());
            }
            case 2 -> {
                BigDecimal min = readBigDecimal("Минимальный бюджет: ");
                BigDecimal max = readBigDecimal("Максимальный бюджет: ");
                result = orders.stream()
                        .filter(o -> o.getBudget().compareTo(min) >= 0
                                && o.getBudget().compareTo(max) <= 0)
                        .collect(Collectors.toList());
            }
            case 3 -> {
                String kw = readLine("Ключевое слово: ").toLowerCase();
                result = orders.stream()
                        .filter(o -> o.getDescription() != null
                                && o.getDescription().toLowerCase().contains(kw))
                        .collect(Collectors.toList());
            }
            default -> {
                System.out.println("Неизвестный режим.");
                return;
            }
        }
        if (result.isEmpty()) {
            System.out.println("Ничего не найдено.");
        } else {
            result.forEach(o -> System.out.printf("id=%d, игра=%s, бюджет=%s, статус=%s%n",
                    o.getId(), o.getGame(), o.getBudget(), o.getStatus()));
        }
    }

    private static String readLine(String prompt) {
        System.out.print(prompt);
        return SCANNER.nextLine().trim();
    }

    private static int readInt(String prompt) {
        while (true) {
            System.out.print(prompt);
            String line = SCANNER.nextLine().trim();
            try {
                return Integer.parseInt(line);
            } catch (NumberFormatException e) {
                System.out.println("Введите целое число.");
            }
        }
    }

    private static long readLong(String prompt) {
        while (true) {
            System.out.print(prompt);
            String line = SCANNER.nextLine().trim();
            try {
                return Long.parseLong(line);
            } catch (NumberFormatException e) {
                System.out.println("Введите целое число.");
            }
        }
    }

    private static BigDecimal readBigDecimal(String prompt) {
        while (true) {
            System.out.print(prompt);
            String line = SCANNER.nextLine().trim();
            try {
                return new BigDecimal(line);
            } catch (NumberFormatException e) {
                System.out.println("Введите число, например 5000 или 5000.50.");
            }
        }
    }
}