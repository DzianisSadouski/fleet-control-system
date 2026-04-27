# Fleet Control System

Курсовой проект: **Система управления автопарком с модулем телематики и контроля расхода топлива**.

Проект подготовлен под требования РИС: отдельный Spring Boot REST API backend, отдельное React + TypeScript SPA frontend, PostgreSQL, Redis, JWT/RBAC, Flyway-миграции, внешние REST API, OAuth2/OIDC-конфигурация Google, Docker Compose и демо-данные.

## Структура

```text
fleet-control-system/
├─ backend/                 Spring Boot 3 / Java 21 REST API
├─ frontend/                React 18 + TypeScript + Vite SPA
├─ docker-compose.yml       PostgreSQL + Redis + backend + frontend
├─ api-tests.http           запросы для VS Code REST Client
└─ fleet-control-system.code-workspace
```

## Быстрый запуск через Docker

```bash
docker compose up --build
```

После запуска:

- Frontend: http://localhost:5173
- Backend API: http://localhost:8080/api/v1
- Swagger UI: http://localhost:8080/swagger-ui.html
- PostgreSQL: localhost:5432, база `fleet_control`
- Redis: localhost:6379

## Демо-пользователи

| Роль          | Email                    | Пароль          |
| ------------- | ------------------------ | --------------- |
| Администратор | `admin@fleet.local`      | `admin123`      |
| Диспетчер     | `dispatcher@fleet.local` | `dispatcher123` |
| Аналитик      | `analyst@fleet.local`    | `analyst123`    |

## Запуск в VS Code без Docker для frontend/backend

1. Открой файл `fleet-control-system.code-workspace`.
2. Подними PostgreSQL и Redis через Docker:

   ```bash
   docker compose up postgres redis
   ```

3. Backend:

   ```bash
   cd backend
   mvn spring-boot:run
   ```

4. Frontend:

   ```bash
   cd frontend
   npm install
   npm run dev
   ```

## Реализованные модули

- JWT-аутентификация и refresh tokens.
- RBAC-роли: `ROLE_ADMIN`, `ROLE_DISPATCHER`, `ROLE_ANALYST`, `ROLE_DRIVER`.
- Управление автомобилями и водителями.
- Приём телематики: GPS, скорость, пробег, уровень топлива.
- Redis-кэш последней телеметрии.
- Контроль заправок и отчёт фактического расхода топлива.
- Strategy-паттерн для выявления топливных аномалий.
- Observer-паттерн для событий телематики и топлива.
- Factory для создания тревог.
- Facade для оперативной панели.
- Кастомная аннотация `@BusinessUseCase` + Reflection API для каталога use cases.
- Планирование маршрута через OSRM API и получение погоды через Open-Meteo API.
- OAuth2/OIDC-конфигурация Google в Spring Security OAuth2 Client.
- Flyway-миграция с 13 связанными таблицами.

## Основные REST endpoints

- `POST /api/v1/auth/login`
- `GET /api/v1/dashboard`
- `GET|POST /api/v1/vehicles`
- `GET|POST /api/v1/drivers`
- `POST /api/v1/telematics/records`
- `POST /api/v1/telematics/simulate/{vehicleId}`
- `GET /api/v1/telematics/vehicles/{vehicleId}/latest`
- `POST /api/v1/fuel/transactions`
- `GET /api/v1/fuel/reports/vehicles/{vehicleId}`
- `POST /api/v1/routes/plan`
- `GET|POST /api/v1/maintenance`
- `GET /api/v1/alerts`
- `GET /api/v1/use-cases`

Обычный запуск:

```bash
docker compose up -d
```

Запуск после изменений в коде:

```bash
docker compose up -d --build
```
