# CodeVault

A personal code snippet manager — save, organize, search, and share reusable code.

## Tech Stack

| Layer | Technology |
|-------|-----------|
| Backend | Spring Boot 3.5.x, Java 21 |
| Security | Spring Security, JWT (jjwt 0.12.3), OAuth2 (GitHub, Google) |
| Database | PostgreSQL 15 |
| ORM | Spring Data JPA, Hibernate 6 |
| Mapping | MapStruct 1.5.5 |
| Docs | SpringDoc OpenAPI (Swagger UI) |
| Build | Maven |
| Container | Docker, Docker Compose |

## Prerequisites

- Java 21
- Docker Desktop
- Maven 3.9+
- IntelliJ IDEA with EnvFile plugin

## Local Setup

**1. Clone and create environment file**
```bash
cp .env.example .env
# Fill in your GitHub OAuth2 and Google OAuth2 credentials
```

**2. Start the database**
```bash
docker-compose up -d postgres
```

**3. Run the application**

Open in IntelliJ → Run `CodevaultApplication`

Admin user is seeded automatically:
- Email: `admin@codevault.com`
- Password: `admin123`

**4. Open Swagger UI**

http://localhost:8080/swagger-ui.html

Use `POST /api/auth/login` to get a token, then click **Authorize**.

## Production Deployment

```bash
# Build and start everything
docker-compose up -d

# View logs
docker logs codevault-app -f
```

## API Overview

| Group | Base Path | Auth |
|-------|-----------|------|
| Auth | `/api/auth/**` | Public |
| Snippets | `/api/snippets/**` | JWT |
| Collections | `/api/collections/**` | JWT |
| Search | `/api/search` | JWT |
| Public | `/public/**` | None |
| Admin | `/api/admin/**` | JWT + ADMIN role |

## Key Design Decisions

- **Two security filter chains** — API chain is fully stateless (JWT only), OAuth2 chain has session only for the handshake. Session state cannot bleed across chains.
- **Refresh token rotation** — every refresh issues a new token and invalidates the old one.
- **Ownership enforcement** — two layers: `@PreAuthorize` at the controller + `findByIdAndOwnerEmail` at the data layer.
- **Search visibility guard** — search results only include PUBLIC snippets from others + all of the current user's snippets.
- **Audit log isolation** — `@Async` + `Propagation.REQUIRES_NEW` ensures audit records survive transaction rollback and never block the admin operation.

## GitHub

https://github.com/ELHAIDYousef/codevault