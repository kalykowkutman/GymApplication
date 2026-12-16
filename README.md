# Gym Service - Fitness Gym Membership Management

Final project (OOP / Spring Boot) - Kalykov Kutman, group COMSE 25A, Ala-Too International University.
GitHub: `<https://github.com/kalykowkutman/GymApplication.git>`

## Domain description
A fitness gym sells memberships of five types. The system lets **customers** manage their own membership and
lets the **administrator** run the gym.

| Domain class | Meaning |
|---|---|
| `FitnessMember` | base class (BASIC / STANDARD), business key `id`; `equals/hashCode/compareTo/toString` |
| `StudentMember`, `CorporateMember`, `PremiumMember` | subclasses, each overrides `getMonthlyPayment()` (polymorphism) |
| `Trainer` | **1:N** - one trainer coaches many Premium members |
| `GroupClass` | **N:M** with members through the `enrollment` table, with capacity |
| `Visit` | composition - belongs to a member, deleted with it |
| `ServiceRequest` | request to staff, served by member priority (Premium > Corporate > Standard/Student > Basic) |

Queues: entrance line (FIFO) and request queue (priority) - both stored in the database.

## Architecture (layers, constructor injection)
```
web (controllers, Thymeleaf)  ->  service (@Service, business rules, exceptions)
                               ->  repository (interfaces + JdbcTemplate implementations)  ->  H2 / PostgreSQL
domain (entities)  dto  exception
```
* `kg.alatoo.gym.domain` - entities, validation inside setters
* `kg.alatoo.gym.repository` - `XxxRepository` interfaces (CRUD) + `JdbcXxxRepository` with `JdbcTemplate`
* `kg.alatoo.gym.service` - `MemberService`, `TrainerService`, `ClassService`, `EntranceService`,
  `ServiceRequestService`, `ReportService`
* `kg.alatoo.gym.exception` - `GymException` -> `EntityNotFoundException`, `DuplicateEntityException`, `BusinessRuleException`
* `kg.alatoo.gym.web` - `CustomerController`, `AdminController`, `MemberRestController`, exception handlers, login interceptor

## Build and run
Requires JDK 21 and Maven.
```
mvn spring-boot:run
```
Open http://localhost:8080 . The default database is **H2 stored in a file** (`./data/gymdb.mv.db`): data survives restarts. `schema.sql` creates the tables if they do not exist and `data.sql` loads the seed data only on the first start. To reset the database, stop the app and delete the `data` folder.
H2 console: http://localhost:8080/h2-console (JDBC URL `jdbc:h2:file:./data/gymdb`, user `sa`, empty password).

PostgreSQL instead of H2:
```
CREATE DATABASE gymdb;
mvn spring-boot:run -Dspring-boot.run.profiles=postgres
```
(set `DB_USER` / `DB_PASSWORD` environment variables, defaults `postgres` / `postgres`). Tests: `mvn test`.

## Demo accounts
* Customer: member ID `M001` (standard), `M003` (premium), `M005` (corporate), `M007` (student) - or sign up.
* Admin: password `admin123` (`gym.admin.password` in `application.properties`).

## Files
`src/main/resources/application.properties`, `application-postgres.properties`, `schema.sql` (7 tables), `data.sql` (seed data).

## Endpoints
Customer (`/customer/**`, needs member login)

| Method | URL | Action |
|---|---|---|
| GET/POST | `/customer/login`, `/customer/signup` | log in / register (fee from the price list) |
| GET | `/customer` | my page: payment, visits, classes, requests |
| POST | `/customer/arrive` | join the entrance queue |
| POST | `/customer/classes/{id}/enroll`, `/leave` | join / leave a class |
| POST | `/customer/renew` | price of renewal for N months |
| POST | `/customer/requests` | send a request to staff |
| GET | `/customer/logout` | log out |

Admin (`/admin/**`, needs password)

| Method | URL | Action |
|---|---|---|
| GET/POST | `/admin/login`, GET `/admin/logout` | login / logout |
| GET | `/admin` | dashboard and revenue report |
| GET | `/admin/members?q=&type=&sort=` | search, filter, sort (id, name, age, payment) |
| GET/POST | `/admin/members/new`, `/admin/members` | create member |
| GET | `/admin/members/{id}` | member page |
| GET/POST | `/admin/members/{id}/edit` | update member |
| POST | `/admin/members/{id}/type` | change BASIC <-> STANDARD |
| POST | `/admin/members/{id}/trainer` | assign / remove trainer (Premium) |
| POST | `/admin/members/{id}/delete` | delete member |
| GET/POST | `/admin/trainers`, POST `/admin/trainers/{license}/edit`, `/delete` | trainers CRUD |
| GET/POST | `/admin/classes`, GET `/admin/classes/{id}` | classes list / create / open |
| POST | `/admin/classes/{id}/edit`, `/delete`, `/enroll`, `/remove` | edit, delete, add / remove participant |
| GET | `/admin/queue` | entrance queue and requests |
| POST | `/admin/queue/admit` | admit next member (registers a visit) |
| POST | `/admin/queue/process` | serve the highest-priority request |

JSON API (read only): `GET /api/members?q=&type=&sort=`, `GET /api/members/{id}`, `GET /api/report`.
