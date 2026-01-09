-- Вставка тестовых данных в таблицу инвентаря

-- Лыжи
INSERT INTO inventory (inventory_number, name, category, accounting_cost, rental_cost_per_hour, written_off) VALUES
('SKI-001', 'Лыжи горные Atomic', 'Лыжи', 15000.00, 500.00, FALSE),
('SKI-002', 'Лыжи беговые Fischer', 'Лыжи', 8000.00, 300.00, FALSE),
('SKI-003', 'Лыжи детские', 'Лыжи', 5000.00, 200.00, FALSE);

-- Сноуборды
INSERT INTO inventory (inventory_number, name, category, accounting_cost, rental_cost_per_hour, written_off) VALUES
('SNB-001', 'Сноуборд Burton Custom', 'Сноуборды', 20000.00, 600.00, FALSE),
('SNB-002', 'Сноуборд Nitro Team', 'Сноуборды', 18000.00, 550.00, FALSE),
('SNB-003', 'Сноуборд детский', 'Сноуборды', 10000.00, 350.00, FALSE);

-- Велосипеды
INSERT INTO inventory (inventory_number, name, category, accounting_cost, rental_cost_per_hour, written_off) VALUES
('BIKE-001', 'Велосипед горный Trek', 'Велосипеды', 35000.00, 800.00, FALSE),
('BIKE-002', 'Велосипед шоссейный Specialized', 'Велосипеды', 45000.00, 1000.00, FALSE),
('BIKE-003', 'Велосипед городской', 'Велосипеды', 20000.00, 500.00, FALSE);

-- Роликовые коньки
INSERT INTO inventory (inventory_number, name, category, accounting_cost, rental_cost_per_hour, written_off) VALUES
('ROLL-001', 'Ролики раздвижные детские', 'Роликовые коньки', 5000.00, 200.00, FALSE),
('ROLL-002', 'Ролики фитнес взрослые', 'Роликовые коньки', 8000.00, 300.00, FALSE),
('ROLL-003', 'Ролики агрессив', 'Роликовые коньки', 12000.00, 400.00, FALSE);

-- Теннисные ракетки
INSERT INTO inventory (inventory_number, name, category, accounting_cost, rental_cost_per_hour, written_off) VALUES
('TENN-001', 'Ракетка теннисная Wilson', 'Теннис', 6000.00, 250.00, FALSE),
('TENN-002', 'Ракетка теннисная Head', 'Теннис', 5500.00, 250.00, FALSE),
('TENN-003', 'Ракетка детская', 'Теннис', 3000.00, 150.00, FALSE);

-- Сноубордические ботинки
INSERT INTO inventory (inventory_number, name, category, accounting_cost, rental_cost_per_hour, written_off) VALUES
('BOOT-001', 'Ботинки сноубордические размер 42', 'Обувь', 8000.00, 200.00, FALSE),
('BOOT-002', 'Ботинки сноубордические размер 40', 'Обувь', 8000.00, 200.00, FALSE),
('BOOT-003', 'Ботинки лыжные размер 43', 'Обувь', 6000.00, 180.00, FALSE);

-- Пример списанного инвентаря
INSERT INTO inventory (inventory_number, name, category, accounting_cost, rental_cost_per_hour, written_off) VALUES
('OLD-001', 'Старое оборудование', 'Другое', 1000.00, 50.00, TRUE);

-- Вставка тестовых данных проката (некоторые возвращены, некоторые нет)
INSERT INTO rental (issue_date_time, hours_issued, return_date_time, client_contacts, total_cost) VALUES
-- Возвращенные прокаты
('2024-01-15 10:00:00', 2, '2024-01-15 12:00:00', 'Иван Иванов, +7-900-123-45-67', 1000.00),
('2024-01-16 09:00:00', 3, '2024-01-16 12:30:00', 'Мария Петрова, +7-900-234-56-78', 1800.00),
('2024-01-17 14:00:00', 4, '2024-01-17 18:15:00', 'Петр Сидоров, +7-900-345-67-89', 2400.00),

-- Активные прокаты (не возвращены)
('2024-01-20 10:00:00', 2, NULL, 'Анна Козлова, +7-900-456-78-90', 1000.00),
('2024-01-21 11:00:00', 3, NULL, 'Дмитрий Смирнов, +7-900-567-89-01', 1650.00),

-- Просроченные прокаты
('2024-01-18 09:00:00', 2, NULL, 'Елена Волкова, +7-900-678-90-12', 600.00),
('2024-01-19 10:00:00', 1, NULL, 'Сергей Новиков, +7-900-789-01-23', 500.00);

-- Вставка тестовых данных rental_item
-- Прокат 1: 2 предмета инвентаря
INSERT INTO rental_item (rental_id, inventory_id, rental_cost_at_issue) VALUES
(1, 1, 500.00),  -- Лыжи горные Atomic
(1, 9, 200.00);  -- Ботинки лыжные

-- Прокат 2: 1 предмет
INSERT INTO rental_item (rental_id, inventory_id, rental_cost_at_issue) VALUES
(2, 4, 600.00);  -- Сноуборд Burton Custom

-- Прокат 3: 3 предмета
INSERT INTO rental_item (rental_id, inventory_id, rental_cost_at_issue) VALUES
(3, 7, 800.00),  -- Велосипед горный Trek
(3, 10, 250.00), -- Ракетка теннисная Wilson
(3, 13, 250.00); -- Ракетка теннисная Head

-- Прокат 4: 2 предмета (активный)
INSERT INTO rental_item (rental_id, inventory_id, rental_cost_at_issue) VALUES
(4, 2, 300.00),  -- Лыжи беговые Fischer
(4, 5, 550.00);  -- Сноуборд Nitro Team

-- Прокат 5: 3 предмета (активный)
INSERT INTO rental_item (rental_id, inventory_id, rental_cost_at_issue) VALUES
(5, 7, 800.00),  -- Велосипед горный Trek
(5, 11, 300.00), -- Ролики фитнес взрослые
(5, 10, 200.00); -- Ролики раздвижные детские (ID 10 - первый в списке роликов)

-- Прокат 6: 1 предмет (просрочен)
INSERT INTO rental_item (rental_id, inventory_id, rental_cost_at_issue) VALUES
(6, 4, 600.00);  -- Сноуборд Burton Custom

-- Прокат 7: 1 предмет (просрочен)
INSERT INTO rental_item (rental_id, inventory_id, rental_cost_at_issue) VALUES
(7, 10, 250.00); -- Ракетка теннисная Wilson
