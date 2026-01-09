-- Создание таблицы инвентаря
CREATE TABLE IF NOT EXISTS inventory (
    id BIGSERIAL PRIMARY KEY,
    inventory_number VARCHAR(100) UNIQUE NOT NULL,
    name VARCHAR(255) NOT NULL,
    category VARCHAR(100) NOT NULL,
    accounting_cost NUMERIC(10, 2) NOT NULL CHECK (accounting_cost > 0),
    rental_cost_per_hour NUMERIC(10, 2) NOT NULL CHECK (rental_cost_per_hour > 0),
    written_off BOOLEAN NOT NULL DEFAULT FALSE
);

-- Создание таблицы проката
CREATE TABLE IF NOT EXISTS rental (
    id BIGSERIAL PRIMARY KEY,
    issue_date_time TIMESTAMP NOT NULL,
    hours_issued INTEGER NOT NULL CHECK (hours_issued > 0),
    return_date_time TIMESTAMP,
    client_contacts VARCHAR(255) NOT NULL,
    total_cost NUMERIC(10, 2) NOT NULL CHECK (total_cost >= 0)
);

-- Создание таблицы связи проката и инвентаря
CREATE TABLE IF NOT EXISTS rental_item (
    id BIGSERIAL PRIMARY KEY,
    rental_id BIGINT NOT NULL REFERENCES rental(id) ON DELETE CASCADE,
    inventory_id BIGINT NOT NULL REFERENCES inventory(id) ON DELETE RESTRICT,
    rental_cost_at_issue NUMERIC(10, 2) NOT NULL CHECK (rental_cost_at_issue > 0)
);

-- Создание индексов для улучшения производительности
CREATE INDEX IF NOT EXISTS idx_inventory_category ON inventory(category);
CREATE INDEX IF NOT EXISTS idx_inventory_written_off ON inventory(written_off);
CREATE INDEX IF NOT EXISTS idx_rental_issue_date_time ON rental(issue_date_time);
CREATE INDEX IF NOT EXISTS idx_rental_return_date_time ON rental(return_date_time);
CREATE INDEX IF NOT EXISTS idx_rental_item_rental_id ON rental_item(rental_id);
CREATE INDEX IF NOT EXISTS idx_rental_item_inventory_id ON rental_item(inventory_id);
