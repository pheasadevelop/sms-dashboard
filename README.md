# SM Info. — Nuxt + Spring Boot + PostgreSQL

A starter school-management dashboard based on the supplied dashboard design.

## Stack
- Frontend: Nuxt 3, Vue 3, Tailwind CSS, Chart.js, Lucide Vue
- Backend: Java 21, Spring Boot 3.4, Spring Data JPA, Bean Validation
- Database: PostgreSQL 16

## Requirements
- Node.js 20+
- Java 21+
- Maven 3.9+
- Docker Desktop / Docker Engine

## 1. Start PostgreSQL
From the project root:

```bash
docker compose up -d
```

PostgreSQL is available at `localhost:5432`.
Database: `school_db`; username: `school_user`; password: `school_password`.

## 2. Start the Spring Boot API

```bash
cd backend
mvn spring-boot:run
```

API: `http://localhost:8080/api`
Swagger/OpenAPI is not included in this starter.

The backend creates demo records on first startup when the tables are empty.

Useful endpoints:
- `GET /api/dashboard/summary`
- `GET /api/dashboard/management`
- `GET /api/dashboard/subject-tasks`
- `GET /api/students`
- `POST /api/students`
- `GET /api/students/{id}`
- `PUT /api/students/{id}`
- `DELETE /api/students/{id}`
- `GET /api/teachers`
- `GET /api/courses`

Example student payload:

```json
{
  "studentCode": "STU-1001",
  "firstName": "Dara",
  "lastName": "Sok",
  "gender": "MALE",
  "email": "dara@example.com",
  "className": "Grade 6",
  "status": "ACTIVE"
}
```

## 3. Start Nuxt

Open a second terminal:

```bash
cd frontend
npm install
npm run dev
```

Open `http://localhost:3000`.

Nuxt proxies `/api/*` requests to Spring Boot at `http://localhost:8080`.
You can change this in `frontend/nuxt.config.ts`.

## Project structure

```text
sm-info-fullstack/
├── backend/
│   ├── pom.xml
│   └── src/main/
│       ├── java/com/sminfo/school/
│       │   ├── SchoolApplication.java
│       │   ├── config/CorsConfig.java
│       │   ├── controller/
│       │   ├── dto/
│       │   ├── model/
│       │   ├── repository/
│       │   └── service/
│       └── resources/application.yml
├── frontend/
│   ├── app.vue
│   ├── nuxt.config.ts
│   ├── package.json
│   ├── assets/css/tailwind.css
│   ├── composables/useSchoolApi.ts
│   └── pages/index.vue
└── docker-compose.yml
```

## Production notes
This is a development starter, not a production-ready school information system. Before deployment:
- Add authentication/authorization (e.g. Spring Security + JWT or an identity provider).
- Use environment variables or a secrets manager for database credentials.
- Add migrations with Flyway or Liquibase; do not rely on `ddl-auto: update` in production.
- Add pagination, audit logs, backups, tests, and role-based access.
- Configure HTTPS and restrict CORS to the deployed frontend domain.
