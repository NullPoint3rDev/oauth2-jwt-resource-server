<div align="center">

# OAuth2 JWT Resource Server

[![Java](https://img.shields.io/badge/Java-21-ED8B00?logo=openjdk&logoColor=white)](https://openjdk.org/)
[![Spring Boot](https://img.shields.io/badge/Spring%20Boot-3.2-6DB33F?logo=springboot&logoColor=white)](https://spring.io/projects/spring-boot)
[![Spring Security](https://img.shields.io/badge/Spring%20Security-6-6DB33F?logo=spring&logoColor=white)](https://spring.io/projects/spring-security)
[![OAuth2](https://img.shields.io/badge/OAuth2-JWT-232F3E?logo=openid&logoColor=white)](https://oauth.net/2/)
[![Keycloak](https://img.shields.io/badge/Keycloak-24-FF6600?logo=keycloak&logoColor=white)](https://www.keycloak.org/)
[![Gradle](https://img.shields.io/badge/Gradle-8.5-02303A?logo=gradle&logoColor=white)](https://gradle.org/)
[![Docker](https://img.shields.io/badge/Docker-Compose-2496ED?logo=docker&logoColor=white)](https://www.docker.com/)
[![License: MIT](https://img.shields.io/badge/License-MIT-yellow.svg)](LICENSE)

A **production-style** OAuth2 **Resource Server** that validates **JWT** access tokens and exposes role-protected REST APIs. Built with **Spring Boot 3**, **Spring Security 6**, and **Keycloak** as the identity provider. One-command run with **Docker Compose**.

**[Features](#-features)** • **[Quick Start](#-quick-start)** • **[API](#-api)** • **[Architecture](#-architecture)**

</div>

---

## ✨ Features

| Feature | Description |
|--------|-------------|
| **JWT validation** | Validates Bearer tokens using the OpenID Connect issuer (JWK Set). No application-held secrets. |
| **Role-based access** | Realm roles from Keycloak (`realm_access.roles`) mapped to Spring Security authorities; `@PreAuthorize("hasRole('ADMIN')")` on endpoints. |
| **Protected & public endpoints** | `/api/**` requires authentication; `/actuator/health` is public. |
| **Keycloak integration** | Pre-configured for Keycloak; create realm, client, and users in the admin UI. |
| **Docker Compose** | Single command runs Keycloak + resource server with health checks and correct networking. |
| **Tests** | MockMvc tests with mocked `JwtDecoder`; coverage for authenticated and unauthenticated access. |

---

## 🏗 Architecture

```mermaid
sequenceDiagram
    participant Client
    participant ResourceServer
    participant Keycloak

    Client->>Keycloak: POST /token (username, password)
    Keycloak-->>Client: access_token (JWT)
    Client->>ResourceServer: GET /api/me (Bearer token)
    ResourceServer->>Keycloak: fetch JWK Set (issuer-uri)
    ResourceServer->>ResourceServer: validate JWT, extract roles
    ResourceServer-->>Client: 200 + JSON (sub, preferredUsername)
```

- **Resource Server** does not store user credentials; it only validates the JWT signature and issuer, and reads claims (e.g. `sub`, `realm_access.roles`).
- **Keycloak** issues tokens and exposes the JWK Set; the app uses `issuer-uri` to resolve it.

---

## 🚀 Quick Start

### Prerequisites

- **JDK 21**, **Docker** and **Docker Compose**
- Optional: **jq** (for extracting the token in examples)

### One-command run (Docker Compose)

```bash
git clone https://github.com/NullPoint3rDev/oauth2-jwt-resource-server.git
cd oauth2-jwt-resource-server
docker compose up -d --build
```

- **Keycloak**: http://localhost:8180 (admin / admin — *local dev only*)
- **Resource Server**: http://localhost:8080

Create the realm and client in Keycloak (once):

1. Open http://localhost:8180 → Admin Console → create realm **demo**.
2. **Clients** → Create client → Client ID: **resource-server-app** → enable **Direct access grants** → Save.
3. **Users** → Create user **test** → Credentials → Set password (e.g. **test**).
4. **Realm roles** → Create **USER** and **ADMIN** → assign both to user **test**.

### Get a token and call the API

```bash
TOKEN=$(curl -s -X POST "http://localhost:8180/realms/demo/protocol/openid-connect/token" \
  -H "Content-Type: application/x-www-form-urlencoded" \
  -d "username=test" -d "password=test" \
  -d "grant_type=password" -d "client_id=resource-server-app" | jq -r '.access_token')

curl -s -H "Authorization: Bearer $TOKEN" http://localhost:8080/api/me
curl -s -H "Authorization: Bearer $TOKEN" http://localhost:8080/api/admin
```

---

## 📡 API

| Method | Path | Auth | Description |
|--------|------|------|-------------|
| GET | `/api/me` | Bearer JWT | Returns `sub` and `preferredUsername` from the token. |
| GET | `/api/admin` | Bearer JWT, role `ADMIN` | Returns a simple admin message. |
| GET | `/actuator/health` | None | Health check (e.g. for Docker/Kubernetes). |

Without a valid token, `/api/*` returns **401 Unauthorized**. With a token but without the required role, `/api/admin` returns **403 Forbidden**.

---

## 🔧 Run locally (without Docker)

1. Start Keycloak (e.g. `docker compose up -d keycloak`).
2. Run the app with the default config (issuer: `http://localhost:8180/realms/demo`):

```bash
./gradlew bootRun
```

Or use profile `docker` for the same issuer. Run tests:

```bash
./gradlew test
```

---

## 📁 Project structure

```
src/main/java/.../oauth2resource/
├── config/
│   ├── JwtAuthConverter.java    # Maps Keycloak realm_access.roles → ROLE_*
│   └── SecurityConfig.java     # OAuth2 Resource Server + JWT + authorizeHttpRequests
├── controller/
│   └── JwtController.java      # GET /api/me, GET /api/admin
├── dto/
│   └── JwtTokenDTO.java
└── OAuth2ResourceServerApplication.java
```

---

## 📜 License

This project is licensed under the **MIT License** — see the [LICENSE](LICENSE) file for details.

---

<div align="center">

**Star the repo if you find it useful.**

</div>
