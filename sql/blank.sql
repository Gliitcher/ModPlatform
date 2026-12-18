-- Очистка и сброс последовательностей
TRUNCATE TABLE
    notifications,
    reviews,
    mods,
    deals,
    responses,
    orders,
    developer_skills,
    skills,
    admins,
    developers,
    customers,
    users
RESTART IDENTITY CASCADE;

-- Пользователи: 2 заказчика, 3 исполнителя, 1 администратор
INSERT INTO users (id, login, password_hash, email, role, registration_date) VALUES
    (1, 'ivan',  'hash_pass1', 'ivan@mail.ru',  'CUSTOMER',  CURRENT_DATE - 90),
    (2, 'maria', 'hash_pass2', 'maria@mail.ru', 'CUSTOMER',  CURRENT_DATE - 75),
    (3, 'petr',  'hash_pass3', 'petr@mail.ru',  'DEVELOPER', CURRENT_DATE - 60),
    (4, 'anna',  'hash_pass4', 'anna@mail.ru',  'DEVELOPER', CURRENT_DATE - 55),
    (5, 'oleg',  'hash_pass5', 'oleg@mail.ru',  'DEVELOPER', CURRENT_DATE - 40),
    (6, 'admin', 'hash_pass6', 'admin@mail.ru', 'ADMIN',     CURRENT_DATE - 120);

INSERT INTO customers (user_id, rating, balance) VALUES
    (1, 4.80, 25000.00),
    (2, 4.50, 10000.00);

INSERT INTO developers (user_id, rating, specialization, portfolio, rate) VALUES
    (3, 4.70, 'Unity / C#',           'portfolio.petr.dev', 1200.00),
    (4, 4.90, 'Unreal Engine / C++',  'portfolio.anna.dev', 1500.00),
    (5, 4.20, 'Minecraft / Java',     'portfolio.oleg.dev',  900.00);

INSERT INTO admins (user_id, access_level) VALUES
    (6, 8);

-- Навыки
INSERT INTO skills (id, name) VALUES
    (1, 'Java'),
    (2, 'Unity'),
    (3, 'C++'),
    (4, 'Unreal Engine'),
    (5, 'Minecraft Modding'),
    (6, 'Python'),
    (7, 'Blender'),
    (8, 'C#'),
    (9, 'Lua'),
    (10, 'Git');

INSERT INTO developer_skills (developer_id, skill_id, level) VALUES
    (3, 2, 5), (3, 8, 5), (3, 10, 4),
    (4, 3, 5), (4, 4, 5), (4, 10, 3),
    (5, 1, 5), (5, 5, 5), (5, 9, 4), (5, 10, 3);

-- Заказы в разных статусах
INSERT INTO orders (id, customer_id, developer_id, game, description, budget, deadline, status, created_at) VALUES
    (1, 1, 5,    'Minecraft',              'Добавить новое оружие и броню',       5000.00, CURRENT_DATE - 2,  'COMPLETED',   NOW() - INTERVAL '20 days'),
    (2, 1, NULL, 'GTA V',                  'Новый транспорт для RP-сервера',     10000.00, CURRENT_DATE + 30, 'PUBLISHED',   NOW() - INTERVAL '3 days'),
    (3, 2, 3,    'Indie Platformer',       'Кастомный уровень и скины',           7000.00, CURRENT_DATE + 20, 'IN_PROGRESS', NOW() - INTERVAL '10 days'),
    (4, 2, 4,    'ARK: Survival Evolved',  'Мод с новыми динозаврами',           15000.00, CURRENT_DATE + 25, 'DELIVERED',   NOW() - INTERVAL '15 days'),
    (5, 1, NULL, 'Skyrim',                 'Пакет графических модов',             4000.00, CURRENT_DATE + 10, 'CREATED',     NOW() - INTERVAL '1 day'),
    (6, 2, 3,    'The Sims 4',             'Новые предметы мебели',               3000.00, CURRENT_DATE + 7,  'DELIVERED',   NOW() - INTERVAL '8 days'),
    (7, 1, NULL, 'CS2',                    'Кастомные скины',                     2000.00, CURRENT_DATE + 5,  'CANCELLED',   NOW() - INTERVAL '6 days');

-- Отклики на опубликованный заказ №2
INSERT INTO responses (id, order_id, developer_id, message, proposed_price, created_at) VALUES
    (1, 2, 3, 'Готов выполнить, есть опыт с GTA V', 9500.00, NOW() - INTERVAL '2 days'),
    (2, 2, 5, 'Могу сделать дешевле',               8000.00, NOW() - INTERVAL '1 day');

-- Сделки для заказов в работе и завершённых
INSERT INTO deals (id, order_id, amount, escrow_status, created_at, completed_at) VALUES
    (1, 1,  5000.00, 'RELEASED', NOW() - INTERVAL '19 days', NOW() - INTERVAL '5 days'),
    (2, 3,  7000.00, 'HELD',     NOW() - INTERVAL '9 days',  NULL),
    (3, 4, 15000.00, 'HELD',     NOW() - INTERVAL '14 days', NULL),
    (4, 6,  3000.00, 'HELD',     NOW() - INTERVAL '7 days',  NULL);

-- Доставленные моды
INSERT INTO mods (id, order_id, file_link, version, uploaded_at) VALUES
    (1, 1, 'https://storage.example/mods/order1.zip', '1.0', NOW() - INTERVAL '6 days'),
    (2, 4, 'https://storage.example/mods/order4.zip', '1.2', NOW() - INTERVAL '2 days'),
    (3, 6, 'https://storage.example/mods/order6.zip', '1.0', NOW() - INTERVAL '1 day');

-- Отзыв по завершённому заказу №1
INSERT INTO reviews (id, deal_id, author_id, rating, text, created_at) VALUES
    (1, 1, 1, 5, 'Отличная работа, всё быстро и качественно!', NOW() - INTERVAL '4 days');

-- Уведомления
INSERT INTO notifications (id, user_id, text, is_read, created_at) VALUES
    (1, 1, 'Ваш заказ №1 завершён. Оставьте отзыв.', TRUE,  NOW() - INTERVAL '5 days'),
    (2, 3, 'Вам назначен новый заказ №3.',           FALSE, NOW() - INTERVAL '9 days'),
    (3, 5, 'По заказу №2 есть новый отклик.',        FALSE, NOW() - INTERVAL '1 day');

-- Синхронизация последовательностей после явных id
SELECT setval(pg_get_serial_sequence('users',         'id'), COALESCE((SELECT MAX(id) FROM users), 1));
SELECT setval(pg_get_serial_sequence('skills',        'id'), COALESCE((SELECT MAX(id) FROM skills), 1));
SELECT setval(pg_get_serial_sequence('orders',        'id'), COALESCE((SELECT MAX(id) FROM orders), 1));
SELECT setval(pg_get_serial_sequence('responses',     'id'), COALESCE((SELECT MAX(id) FROM responses), 1));
SELECT setval(pg_get_serial_sequence('deals',         'id'), COALESCE((SELECT MAX(id) FROM deals), 1));
SELECT setval(pg_get_serial_sequence('reviews',       'id'), COALESCE((SELECT MAX(id) FROM reviews), 1));
SELECT setval(pg_get_serial_sequence('mods',          'id'), COALESCE((SELECT MAX(id) FROM mods), 1));
SELECT setval(pg_get_serial_sequence('notifications', 'id'), COALESCE((SELECT MAX(id) FROM notifications), 1));