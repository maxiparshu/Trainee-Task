# AuthService

Микросервис авторизации с уведомлением на email с поддержкой JWT.

## Требования

* **Docker** >= 20.x  
* **Docker Compose** >= 2.x  
* JDK 17 
## Скачивание проекта

Скачать проект с GitHub:
```bash
git clone https://github.com/maxiparshu/Trainee-Task.git
cd Trainee-Task
```
## Запустить:

```bash
docker compose up -d
```
* Зайти в контейнер БД:
  ```bash
  docker exec -it auth-postgres psql -U authuser -d authdb
  ```
# AuthService

Микросервис авторизации (Spring Boot + PostgreSQL + Liquibase) с поддержкой JWT.

## REST API Endpoints


### Auth (регистрация и логин) - `http://localhost:8084/api/auth`
| Метод | URL        | Доступ | Описание |
|-------|------------|--------|----------|
| **POST** | `/register` | Открыт | Регистрация нового пользователя. Проверяет уникальность `username` и `email`. |
| **POST** | `/login`    | Открыт | Аутентификация. Возвращает JWT-токен, имя пользователя и роль. |

### Users - `http://localhost:8084/api/users`
| Метод | URL                   | Доступ / Условие | Описание |
|-------|----------------------|-----------------|----------|
| **GET**  | `/me`                 | `ADMIN` или текущий пользователь | Информация о текущем пользователе по токену. |
| **GET**  | `/all_admins`         | `ADMIN`         | Список e-mail всех администраторов. |
| **GET**  | `/all`                | `ADMIN`         | Список всех пользователей (DTO). |
| **GET**  | `/id/{id}`            | `ADMIN` или владелец указанного `id` | Получить данные пользователя по его ID. |
| **GET**  | `/username/{username}`| `ADMIN`         | Получить данные пользователя по имени (username). |
| **PUT**  | `/update`             | `ADMIN` или владелец `userDto.id` | Обновление данных пользователя (частичное обновление поддерживается). |
| **DELETE** | `/delete/{id}`      | `ADMIN` или владелец аккаунта | Удалить пользователя. Защита от удаления последнего администратора. |

### Общие требования
* Все защищённые запросы должны содержать заголовок  
  `Authorization: Bearer <JWT-token>`.
* При изменении или удалении пользователя отправляется событие в RabbitMQ  
  (exchange: `${app.rabbit.exchange}`, routingKey: `${app.rabbit.routingKey}`).

