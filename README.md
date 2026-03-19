# User Authentication Application

Spring Boot приложение для аутентификации пользователей с регистрацией, верификацией по email, role-based доступом и управлением активности пользователей.

## Возможности

- Custom login/register страницы
- Email верификация с rich HTML шаблоном
- Двухфакторная авторизация (USER/ADMIN)
- Admin panel для управления пользователями
- **Управление деактивацией пользователей**
  - Деактивация на определённый период или бессрочно
  - Несколько периодов деактивации могут пересекаться
  - Автоматическая проверка при входе
  - Автоматический выход при истечении деактивации
- **Журналирование активности**
  - Логирование входов/выходов
  - Логирование неудачных попыток входа
  - Логирование попыток входа деактивированных пользователей
- Современный UI (jQuery + CSS)
- Swagger UI для API документации
- API Key аутентификация для REST endpoints

## Технологии

- Java 21 / Spring Boot 3.4
- Spring Security (BCrypt)
- Spring Data JPA / MySQL
- Thymeleaf (email templates)
- SpringDoc OpenAPI 2.x (Swagger UI)
- jQuery

## Требования

- Java 21+
- Maven 3.8+
- MySQL 8.0+

## Установка

### 1. Настройка MySQL

```sql
-- Создание БД и таблиц
mysql -u root -p -h localhost:13366 < sql/init.sql
```

Или выполните скрипт `sql/init.sql` вручную.

### 2. Конфигурация

Отредактируйте `src/main/resources/application.properties`:

```properties
# База данных
spring.datasource.url=jdbc:mysql://localhost:13366/testLogin
spring.datasource.username=root
spring.datasource.password=dataech_2023

# Email (Yandex)
spring.mail.username=your-email@yandex.ru
spring.mail.password=your-app-password

# Base URL для писем
app.base-url=http://localhost:8080

# Session timeout в минутах (по умолчанию 10)
app.session.timeout-minutes=10
```

### 3. Сборка и запуск

```bash
# Сборка
./mvnw clean package -DskipTests

# Запуск
./mvnw spring-boot:run
# или
java -jar target/auth-1.0.0.jar
```

Приложение доступно по адресу: http://localhost:8080

## Данные по умолчанию

| UserID | Password | Role  | Verified |
|--------|----------|-------|----------|
| admin  | admin    | ADMIN | yes      |

## API Endpoints

### Генерация API Key (Bearer Auth)
```
POST /generateKey
Content-Type: application/json

{
  "userId": "admin",
  "password": "admin"
}
```

Ответ:
```json
{
  "apiKey": "xxxxx...",
  "userId": "admin",
  "expiresAt": "2024-01-02T12:00:00",
  "lifetimeHours": 24
}
```

### Использование API Key

Добавьте заголовок `Authorization: Bearer <your-api-key>` к каждому запросу.

### Swagger UI

Документация доступна по адресу: http://localhost:8080/swagger-ui/index.html

### Аутентификация
| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | `/login` | Страница входа |
| POST | `/login` | Обработка входа |
| GET | `/register` | Страница регистрации |
| POST | `/register` | Регистрация |
| GET | `/verify?token=xxx` | Верификация email |
| POST | `/logout` | Выход |

### Пользователь (авторизованный)
| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | `/api/users/current` | Информация о текущем пользователе |
| PUT | `/api/users/name` | Изменить имя |
| POST | `/api/users/ping` | Проверка сессии (автовыход при деактивации) |

### Админ - Пользователи
| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | `/api/admin/users` | Список всех пользователей |
| PUT | `/api/admin/users/{id}/role` | Изменить роль пользователя |
| PUT | `/api/admin/users/{id}/verify` | Верифицировать пользователя |
| POST | `/api/admin/users/create` | Создать пользователя |

### Админ - Деактивация
| Method | Endpoint | Description |
|--------|----------|-------------|
| POST | `/api/admin/users/deactivate` | Деактивировать пользователя |
| POST | `/api/admin/users/{userId}/reactivate` | Реактивировать (завершить текущий период) |
| DELETE | `/api/admin/users/{userId}/deactivations` | Полная реактивация (удалить все записи) |
| GET | `/api/admin/users/{userId}/deactivation` | Статус деактивации пользователя |
| GET | `/api/admin/deactivations` | Все записи о деактивациях |
| DELETE | `/api/admin/deactivations/{id}` | Удалить запись о деактивации |

### Админ - Роли
| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | `/api/admin/roles` | Список всех ролей |
| POST | `/api/admin/roles` | Создать роль |
| DELETE | `/api/admin/roles/{id}` | Удалить роль |
| PUT | `/api/admin/roles/set-default/{roleName}` | Установить роль по умолчанию |

### Админ - Журнал активности
| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | `/api/admin/activity-logs` | Все логи активности |
| GET | `/api/admin/users/{userId}/activity-logs` | Логи пользователя |

## Структура проекта

```
src/main/java/com/example/auth/
├── AuthApplication.java
├── config/
│   ├── SecurityConfig.java
│   ├── OpenApiConfig.java
│   ├── ApiKeyAuthenticationFilter.java
│   ├── CustomAuthenticationFailureHandler.java
│   └── DataInitializer.java
├── controller/
│   ├── AuthController.java
│   ├── AuthApiController.java
│   ├── UserController.java
│   └── AdminController.java
├── dto/
│   ├── RegisterRequest.java
│   ├── UserDto.java
│   ├── UpdateNameRequest.java
│   ├── CreateUserRequest.java
│   ├── DeactivationRequest.java
│   ├── UserDeactivationDto.java
│   ├── ActivityLogDto.java
│   ├── CreateRoleRequest.java
│   ├── RoleDto.java
│   └── UpdateRoleRequest.java
├── entity/
│   ├── User.java
│   ├── UserRole.java
│   ├── ApiKey.java
│   ├── UserDeactivation.java
│   └── UserActivityLog.java
├── repository/
│   ├── UserRepository.java
│   ├── ApiKeyRepository.java
│   ├── UserDeactivationRepository.java
│   └── UserActivityLogRepository.java
├── service/
│   ├── UserService.java
│   ├── EmailService.java
│   ├── ApiKeyService.java
│   ├── CustomUserDetailsService.java
│   ├── DeactivationService.java
│   ├── ActivityLogService.java
│   └── RoleService.java
└── exception/
    ├── GlobalExceptionHandler.java
    ├── UserNotFoundException.java
    ├── UserAlreadyExistsException.java
    └── InvalidTokenException.java
```

## Тестирование

```bash
# Все тесты
./mvnw test

# Один тест
./mvnw test -Dtest=UserServiceTest#testFindByUserId_Success
```

## Настройка Yandex почты

1. Войдите в [Яндекс ID](https://id.yandex.ru)
2. **Безопасность** → **Пароли приложений**
3. Создайте пароль для почты
4. Укажите его в `spring.mail.password`

## Безопасность

- Пароли хранятся в BCrypt
- CSRF токены для форм
- API Key аутентификация (Bearer Token)
- Валидация ввода на сервере
- Токены верификации истекают через 24 часа
- API Key истекает через 24 часа (настраивается)
- Деактивация пользователей с логированием

## Конфигурация

```properties
# Время жизни API ключа в часах (по умолчанию 24)
app.apikey.lifetime-hours=24

# Session timeout в минутах (по умолчанию 10)
app.session.timeout-minutes=10
```

## Типы активности в журнале

| Тип               | Описание                                     |
|-------------------|----------------------------------------------|
| LOGIN             | Успешный вход                                |
| LOGOUT            | Выход пользователя                           |
| LOGOUT_TIMEOUT    | Автоматический выход по таймауту             |
| LOGIN_FAILED      | Неудачная попытка входа (неверный пароль)    |
| LOGIN_DEACTIVATED | Попытка входа деактивированного пользователя |
| SESSION_PING      | Проверка активности сессии                   |

## Сообщения при деактивации

При попытке входа деактивированного пользователя отображается:
- Причина деактивации
- Оставшееся время (для периодических деактиваций)
- Индикатор бессрочной деактивации

## Лицензия

MIT
