# Restaurant Chain Management Dashboard

A professional Spring Boot 3.5.9 REST API + Thymeleaf/Bootstrap 5 ("Bright Blue" theme)
management dashboard for a multi-region restaurant chain. Built for manager-facing
tabular search screens (restaurants, orders, employees, inventory) plus a graphics
dashboard (Chart.js) for revenue, regional performance, and top-selling items.

Security is Keycloak 26-backed: **Spring Security 6 OAuth2 Client with PKCE** drives
the browser login for the Thymeleaf UI, and **OAuth2 Resource Server** validates JWT
bearer tokens for direct `/api/v1/**` calls (Postman, service-to-service, etc.).

---

## 1. What's in this package

```
restaurant-chain-dashboard/
├── README.md
├── pom.xml
├── db/
│   ├── ddl.sql          # MySQL 8.x schema (DBA-owned — see note below)
│   └── seed.sql         # Realistic seed data for every screen/chart
├── keycloak/
│   └── restaurant-chain-realm.json   # Importable Keycloak 26 realm
└── src/main/
    ├── java/com/rcm/dashboard/       # Application source (see package layout below)
    └── resources/
        ├── application.yml
        ├── templates/                # Thymeleaf views (Bootstrap 5 Bright Blue theme)
        └── static/{css,js}/
```

### Java package layout

```
com.rcm.dashboard
├── config              SecurityConfig (OAuth2 Client + PKCE, Resource Server)
├── security            KeycloakRealmRoleConverter, CustomOidcUserService
├── entity / entity.enums
├── repository          Spring Data JPA repos + JpaSpecificationExecutor
├── specification       Hand-written JPA Specifications for tabular search
├── dto.request / dto.response / dto.search
├── mapper              Hand-written entity <-> DTO mappers (no AutoMapper/MapStruct)
├── service / service.impl
├── controller.api      REST API (/api/v1/**), JWT-bearer secured
├── controller.web      Thymeleaf web controllers (session/PKCE secured)
├── exception           Centralized REST error handling
└── util                QueryStringBuilder (preserves filters across pagination)
```

---

## 2. Prerequisites

- Java 21
- Maven 3.9+
- MySQL 8.0+
- Keycloak 26.x
- (Optional) Postman or `curl` for exercising the REST API directly with a bearer token

---

## 3. Database setup (MySQL 8.x)

The schema is **DBA-owned**. Hibernate is configured with
`spring.jpa.hibernate.ddl-auto=validate` — it will **never** create, alter, or
drop your tables. Run the DDL and seed scripts yourself before starting the app:

```bash
mysql -u root -p < db/ddl.sql
mysql -u root -p < db/seed.sql
```

This creates the `restaurant_chain_db` database with:

| Table                  | Purpose                                                             |
|-------------------------|----------------------------------------------------------------------|
| `region`                | 5 geographic regions (Northeast, Southeast, Midwest, Southwest, West Coast) |
| `restaurant`            | 14 restaurant locations across those regions                        |
| `employee`               | 112 staff records (managers, servers, cooks, etc.)                   |
| `menu_category` / `menu_item` | 10 categories, 33 menu items with price/cost                    |
| `customer_order` / `order_item` | ~13,200 orders / ~39,700 line items across a rolling 30-day window |
| `inventory_item`        | 224 inventory records (16 SKUs × 14 locations) with reorder thresholds |
| `daily_sales_summary`   | Pre-aggregated daily rollups that power the Chart.js dashboards       |

Update `spring.datasource.username` / `password` in `application.yml` (or the
`DB_USERNAME` / `DB_PASSWORD` environment variables) to match your local MySQL
credentials.

---

## 4. Keycloak setup

1. Start Keycloak 26 (default port `8080`):
   ```bash
   docker run -p 8080:8080 -e KEYCLOAK_ADMIN=admin -e KEYCLOAK_ADMIN_PASSWORD=admin \
       quay.io/keycloak/keycloak:26.0 start-dev
   ```
2. Log in to the admin console at `http://localhost:8080` and **import**
   `keycloak/restaurant-chain-realm.json` (Admin Console → *Create Realm* →
   *Browse* → select the file → *Create*).

This provisions:

- Realm: **restaurant-chain**
- Client: **restaurant-chain-dashboard-app** — a **public client** with
  **PKCE (S256) required**, Standard Flow (Authorization Code) enabled, no
  client secret. This is the client the Thymeleaf UI's OAuth2 Client
  configuration uses.
- Client: **restaurant-chain-api-service** — a confidential
  `client_credentials` client, useful for testing the Resource Server
  endpoints directly with a service-account token (`secret: changeit-in-keycloak-admin-console`
  — **rotate this before using anywhere but a local sandbox**).
- Realm roles: `ADMIN`, `REGIONAL_MANAGER`, `MANAGER` — mapped into the JWT's
  `realm_access.roles` claim via a protocol mapper, and read exclusively from
  there by the app (never inferred from request data).
- Three demo users (`admin.demo`, `regional.demo`, `manager.demo`), all with
  temporary password `ChangeMe123!` — you'll be forced to set a new password
  on first login.

If you change the client ID, redirect URI, or issuer host/port, update the
matching values in `application.yml` (`spring.security.oauth2.client.registration.keycloak`
and `spring.security.oauth2.resourceserver.jwt.issuer-uri`).

---

## 5. Running the application

```bash
mvn clean spring-boot:run
```

The app starts on **http://localhost:8090**. Visiting any page redirects you
into the Keycloak login (Authorization Code + PKCE) — log in with one of the
demo users above.

| Screen                        | URL                    |
|--------------------------------|--------------------------|
| Overview dashboard              | `/dashboard` (also `/`)  |
| Full sales / graphics dashboard | `/sales-dashboard`       |
| Restaurant search                | `/restaurants`           |
| Order search + detail            | `/orders`, `/orders/{id}`|
| Employee search                  | `/employees`             |
| Inventory search                 | `/inventory`             |

### Calling the REST API directly

`/api/v1/**` is also reachable with a bearer JWT (e.g. from the
`restaurant-chain-api-service` client via `client_credentials`):

```bash
TOKEN=$(curl -s -X POST \
  "http://localhost:8080/realms/restaurant-chain/protocol/openid-connect/token" \
  -d "grant_type=client_credentials" \
  -d "client_id=restaurant-chain-api-service" \
  -d "client_secret=changeit-in-keycloak-admin-console" \
  | python3 -c "import sys,json; print(json.load(sys.stdin)['access_token'])")

curl -H "Authorization: Bearer $TOKEN" \
  "http://localhost:8090/api/v1/dashboard/summary"
```

Available REST endpoints:

- `GET /api/v1/restaurants` (search: `name`, `code`, `regionId`, `city`, `state`, `status`)
- `GET /api/v1/restaurants/{id}`
- `GET /api/v1/employees` (search: `name`, `restaurantId`, `jobRole`, `active`)
- `GET /api/v1/employees/{id}`
- `GET /api/v1/orders` (search: `orderNumber`, `restaurantId`, `orderType`, `status`, `paymentMethod`, `startDate`, `endDate`, `customerName`)
- `GET /api/v1/orders/{id}`
- `GET /api/v1/inventory` (search: `restaurantId`, `category`, `itemName`, `belowThresholdOnly`)
- `GET /api/v1/inventory/low-stock-count`
- `GET /api/v1/dashboard/summary?startDate=&endDate=` — powers all Chart.js visualizations

All endpoints require one of `ROLE_MANAGER`, `ROLE_REGIONAL_MANAGER`, or
`ROLE_ADMIN` (enforced via `@PreAuthorize`, method-security is enabled).

---

## 6. Design notes / conventions followed

- **JPA never touches DDL.** `ddl-auto: validate` only — the DBA-owned
  `db/ddl.sql` is the single source of truth for schema shape.
- **No AutoMapper / MapStruct.** All entity ↔ DTO mapping is hand-written
  (`com.rcm.dashboard.mapper`) for traceability.
- **Tabular search** is powered by `JpaSpecificationExecutor` +
  hand-written `Specification` builders (`com.rcm.dashboard.specification`),
  not query-by-example or ad-hoc JPQL string building.
- **Roles always come from Keycloak.** Both the Resource Server (JWT bearer,
  `KeycloakRealmRoleConverter`) and the OAuth2 Client session login
  (`CustomOidcUserService`) map the identical `realm_access.roles` claim —
  there is no path where a role is set from request parameters or app state.
- **PKCE is enforced** via `OAuth2AuthorizationRequestCustomizers.withPkce()`
  on the client side and `pkce.code.challenge.method: S256` on the Keycloak
  client, with the dashboard app registered as a public client (no secret to
  leak from a server-rendered app).
- Pagination on every search screen preserves active filters
  (`QueryStringBuilder`) rather than resetting them when paging.

---

## 7. Known follow-ups for a production rollout

- Add integration tests (`spring-security-test` is already on the classpath).
- Add Flyway/Liquibase version control around `db/ddl.sql` if this schema
  will evolve over multiple environments.
- Rotate the `restaurant-chain-api-service` client secret and store it in a
  secrets manager rather than the realm JSON before using outside a local
  sandbox.
- Add a write-side (POST/PUT/DELETE) API layer — this build is intentionally
  read/search-focused per the current scope (dashboards + search screens).
