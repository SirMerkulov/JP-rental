# Система проката спортинвентаря

Spring Boot приложение для управления прокатом спортивного инвентаря.

## Технологический стек

- Java 17
- Spring Boot 3.1.5
- Spring Data JPA
- PostgreSQL 16
- Maven

## Требования

- Java 17 или выше
- Maven 3.6+
- Docker и Docker Compose (рекомендуется) или PostgreSQL 16

Приложение настроено на автоматическое выполнение SQL скриптов при запуске:
- `schema.sql` - создание таблиц и индексов
- `data.sql` - заполнение тестовыми данными

Настройки находятся в `application.properties`:
```properties
spring.sql.init.mode=always
spring.sql.init.schema-locations=classpath:schema.sql
spring.sql.init.data-locations=classpath:data.sql
```

### Сборка проекта

```bash
mvn clean install
```

### Запуск приложения

```bash
mvn spring-boot:run
```

Приложение будет доступно по адресу: http://localhost:8080

## API Endpoints

### Пользовательские endpoints (`/api/user`)

#### Получить доступный инвентарь
```
GET /api/user/inventory?category={category}
```
- `category` (опционально) - фильтр по категории

#### Создать прокат
```
POST /api/user/rentals
Content-Type: application/json

{
  "hoursIssued": 2,
  "clientContacts": "Иван Иванов, +7-900-123-45-67",
  "inventoryIds": [1, 2, 3]
}
```

#### Получить список выданного инвентаря
```
GET /api/user/rentals/issued
```

#### Вернуть инвентарь
```
POST /api/user/rentals/{id}/return
```

### Администраторские endpoints (`/api/admin`)

#### Получить весь инвентарь
```
GET /api/admin/inventory
```

#### Получить инвентарь по ID
```
GET /api/admin/inventory/{id}
```

#### Создать инвентарь
```
POST /api/admin/inventory
Content-Type: application/json

{
  "inventoryNumber": "SKI-001",
  "name": "Лыжи горные Atomic",
  "category": "Лыжи",
  "accountingCost": 15000.00,
  "rentalCostPerHour": 500.00
}
```

#### Обновить инвентарь
```
PUT /api/admin/inventory/{id}
Content-Type: application/json

{
  "inventoryNumber": "SKI-001",
  "name": "Лыжи горные Atomic",
  "category": "Лыжи",
  "accountingCost": 16000.00,
  "rentalCostPerHour": 550.00
}
```

#### Удалить инвентарь
```
DELETE /api/admin/inventory/{id}
```
Примечание: Удаление возможно только если инвентарь никогда не был выдан в прокат.

#### Списать инвентарь
```
POST /api/admin/inventory/{id}/write-off
```

#### Получить просроченные прокаты
```
GET /api/admin/rentals/overdue
```

#### Получить ежедневную выручку
```
GET /api/admin/revenue/daily?startDate=2024-01-15&endDate=2024-01-20
```

## Структура проекта

```
src/
├── main/
│   ├── ru/teamscore/sportsrental/
│   │   ├── controller/        # REST контроллеры
│   │   ├── dto/               # Data Transfer Objects
│   │   ├── exception/         # Исключения
│   │   ├── model/             # JPA сущности
│   │   ├── repository/        # Репозитории Spring Data JPA
│   │   ├── service/           # Бизнес-логика
│   │   └── SportsRentalApplication.java
│   └── resources/
│       ├── schema.sql         # SQL скрипт создания схемы (автоисполнение)
│       ├── data.sql           # SQL скрипт тестовых данных (автоисполнение)
│       ├── db/migration/      # Резервные SQL скрипты (ручное выполнение)
│       └── application.properties
├── docker-compose.yml         # Конфигурация Docker Compose для PostgreSQL
├── start-db.sh               # Скрипт запуска БД
└── stop-db.sh                # Скрипт остановки БД
└── test/
    └── ru/teamscore/sportsrental/
        └── service/           # Модульные тесты
```

## Тестирование

Запуск всех тестов:

```bash
mvn test
```

ь merge request в master
```

## Особенности реализации

- Модель данных полностью покрыта валидацией
- Разделение контроллеров и бизнес-логики (сервисный слой)
- Модульные тесты для сервисов с использованием Mockito
- REST API с обработкой ошибок
- Поддержка фильтрации доступного инвентаря
- Автоматический расчет стоимости проката
- Отслеживание просроченных возвратов
- Расчет ежедневной выручки

## Модель данных

### Inventory (Инвентарь)
- Инвентарный номер (уникальный, может содержать буквы, цифры, точки, дефисы)
- Название
- Категория
- Учетная стоимость
- Стоимость проката в час
- Флаг списания

### Rental (Прокат)
- Дата и время выдачи
- Количество часов выдачи
- Дата и время возврата (может быть null)
- Контакты клиента
- Суммарная стоимость (рассчитывается на момент выдачи)
- Список выданного инвентаря

### RentalItem (Элемент проката)
- Связь с прокатом
- Связь с инвентарем
- Стоимость проката на момент выдачи (для сохранения исторических данных)
