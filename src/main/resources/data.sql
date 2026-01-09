-- Вставка тестовых данных в таблицу инвентаря (только если данные отсутствуют)

-- Лыжи
INSERT INTO inventory (inventory_number, name, category, accounting_cost, rental_cost_per_hour, written_off) 
SELECT * FROM (VALUES 
    ('SKI-001', 'Лыжи горные Atomic', 'Лыжи', 15000.00, 500.00, FALSE),
    ('SKI-002', 'Лыжи беговые Fischer', 'Лыжи', 8000.00, 300.00, FALSE),
    ('SKI-003', 'Лыжи детские', 'Лыжи', 5000.00, 200.00, FALSE)
) AS v(inventory_number, name, category, accounting_cost, rental_cost_per_hour, written_off)
WHERE NOT EXISTS (SELECT 1 FROM inventory WHERE inventory.inventory_number = v.inventory_number);

-- Сноуборды
INSERT INTO inventory (inventory_number, name, category, accounting_cost, rental_cost_per_hour, written_off)
SELECT * FROM (VALUES 
    ('SNB-001', 'Сноуборд Burton Custom', 'Сноуборды', 20000.00, 600.00, FALSE),
    ('SNB-002', 'Сноуборд Nitro Team', 'Сноуборды', 18000.00, 550.00, FALSE),
    ('SNB-003', 'Сноуборд детский', 'Сноуборды', 10000.00, 350.00, FALSE)
) AS v(inventory_number, name, category, accounting_cost, rental_cost_per_hour, written_off)
WHERE NOT EXISTS (SELECT 1 FROM inventory WHERE inventory.inventory_number = v.inventory_number);

-- Велосипеды
INSERT INTO inventory (inventory_number, name, category, accounting_cost, rental_cost_per_hour, written_off)
SELECT * FROM (VALUES 
    ('BIKE-001', 'Велосипед горный Trek', 'Велосипеды', 35000.00, 800.00, FALSE),
    ('BIKE-002', 'Велосипед шоссейный Specialized', 'Велосипеды', 45000.00, 1000.00, FALSE),
    ('BIKE-003', 'Велосипед городской', 'Велосипеды', 20000.00, 500.00, FALSE)
) AS v(inventory_number, name, category, accounting_cost, rental_cost_per_hour, written_off)
WHERE NOT EXISTS (SELECT 1 FROM inventory WHERE inventory.inventory_number = v.inventory_number);

-- Роликовые коньки
INSERT INTO inventory (inventory_number, name, category, accounting_cost, rental_cost_per_hour, written_off)
SELECT * FROM (VALUES 
    ('ROLL-001', 'Ролики раздвижные детские', 'Роликовые коньки', 5000.00, 200.00, FALSE),
    ('ROLL-002', 'Ролики фитнес взрослые', 'Роликовые коньки', 8000.00, 300.00, FALSE),
    ('ROLL-003', 'Ролики агрессив', 'Роликовые коньки', 12000.00, 400.00, FALSE)
) AS v(inventory_number, name, category, accounting_cost, rental_cost_per_hour, written_off)
WHERE NOT EXISTS (SELECT 1 FROM inventory WHERE inventory.inventory_number = v.inventory_number);

-- Теннисные ракетки
INSERT INTO inventory (inventory_number, name, category, accounting_cost, rental_cost_per_hour, written_off)
SELECT * FROM (VALUES 
    ('TENN-001', 'Ракетка теннисная Wilson', 'Теннис', 6000.00, 250.00, FALSE),
    ('TENN-002', 'Ракетка теннисная Head', 'Теннис', 5500.00, 250.00, FALSE),
    ('TENN-003', 'Ракетка детская', 'Теннис', 3000.00, 150.00, FALSE)
) AS v(inventory_number, name, category, accounting_cost, rental_cost_per_hour, written_off)
WHERE NOT EXISTS (SELECT 1 FROM inventory WHERE inventory.inventory_number = v.inventory_number);

-- Сноубордические ботинки
INSERT INTO inventory (inventory_number, name, category, accounting_cost, rental_cost_per_hour, written_off)
SELECT * FROM (VALUES 
    ('BOOT-001', 'Ботинки сноубордические размер 42', 'Обувь', 8000.00, 200.00, FALSE),
    ('BOOT-002', 'Ботинки сноубордические размер 40', 'Обувь', 8000.00, 200.00, FALSE),
    ('BOOT-003', 'Ботинки лыжные размер 43', 'Обувь', 6000.00, 180.00, FALSE)
) AS v(inventory_number, name, category, accounting_cost, rental_cost_per_hour, written_off)
WHERE NOT EXISTS (SELECT 1 FROM inventory WHERE inventory.inventory_number = v.inventory_number);

-- Пример списанного инвентаря
INSERT INTO inventory (inventory_number, name, category, accounting_cost, rental_cost_per_hour, written_off)
SELECT * FROM (VALUES 
    ('OLD-001', 'Старое оборудование', 'Другое', 1000.00, 50.00, TRUE)
) AS v(inventory_number, name, category, accounting_cost, rental_cost_per_hour, written_off)
WHERE NOT EXISTS (SELECT 1 FROM inventory WHERE inventory.inventory_number = v.inventory_number);

-- Вставка тестовых данных проката (только если данных еще нет)
INSERT INTO rental (issue_date_time, hours_issued, return_date_time, client_contacts, total_cost)
SELECT * FROM (VALUES 
    ('2024-01-15 10:00:00', 2, '2024-01-15 12:00:00', 'Иван Иванов, +7-900-123-45-67', 1000.00),
    ('2024-01-16 09:00:00', 3, '2024-01-16 12:30:00', 'Мария Петрова, +7-900-234-56-78', 1800.00),
    ('2024-01-17 14:00:00', 4, '2024-01-17 18:15:00', 'Петр Сидоров, +7-900-345-67-89', 2400.00),
    ('2024-01-20 10:00:00', 2, NULL, 'Анна Козлова, +7-900-456-78-90', 1000.00),
    ('2024-01-21 11:00:00', 3, NULL, 'Дмитрий Смирнов, +7-900-567-89-01', 1650.00),
    ('2024-01-18 09:00:00', 2, NULL, 'Елена Волкова, +7-900-678-90-12', 600.00),
    ('2024-01-19 10:00:00', 1, NULL, 'Сергей Новиков, +7-900-789-01-23', 500.00)
) AS v(issue_date_time, hours_issued, return_date_time, client_contacts, total_cost)
WHERE NOT EXISTS (
    SELECT 1 FROM rental 
    WHERE rental.issue_date_time = v.issue_date_time 
    AND rental.client_contacts = v.client_contacts
);

-- Вставка тестовых данных rental_item (только если данных еще нет)
INSERT INTO rental_item (rental_id, inventory_id, rental_cost_at_issue)
SELECT * FROM (VALUES 
    (1, 1, 500.00), (1, 9, 200.00),
    (2, 4, 600.00),
    (3, 7, 800.00), (3, 10, 250.00), (3, 13, 250.00),
    (4, 2, 300.00), (4, 5, 550.00),
    (5, 7, 800.00), (5, 11, 300.00), (5, 10, 200.00),
    (6, 4, 600.00),
    (7, 10, 250.00)
) AS v(rental_id, inventory_id, rental_cost_at_issue)
WHERE NOT EXISTS (
    SELECT 1 FROM rental_item 
    WHERE rental_item.rental_id = v.rental_id 
    AND rental_item.inventory_id = v.inventory_id
);
