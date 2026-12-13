# W-J Scholar Transport
A technical to solving the businesses issues using paper logbooks to store data

Spring Boot REST API (Java 21, MySQL, JWT security) for logging trips, fuel and passengers for a scholar transport business.

## Running locally

All commands run from the `backend` folder. The app needs a JWT secret and a database.

**Quickest start (in-memory H2, data is lost on restart):**

```
export JWT_SECRET="$(openssl rand -base64 48)"
export ADMIN_USERNAME=admin ADMIN_EMAIL=admin@example.com ADMIN_PASSWORD='choose-a-strong-one'
export SPRING_PROFILES_ACTIVE=dev
./mvnw spring-boot:run
```

**Against MySQL (real use):** create an empty database, then set `DB_URL` (for example `jdbc:mysql://localhost:3306/transport`), `DB_USERNAME`, `DB_PASSWORD` and `JWT_SECRET`, and run without the `dev` profile.

In IntelliJ, put the same variables under Run > Edit Configurations > Environment variables.

## Configuration

Secrets come from environment variables. Nothing sensitive is committed to the repo.

| Variable | Required | Purpose |
|---|---|---|
| `JWT_SECRET` | yes | Signing key for login tokens, at least 32 characters. Generate one with `openssl rand -base64 48`. |
| `DB_URL`, `DB_USERNAME`, `DB_PASSWORD` | yes, unless `dev` profile | MySQL connection. |
| `SPRING_PROFILES_ACTIVE=dev` | no | Uses in-memory H2 and enables the H2 console at `/h2-console`. |
| `ADMIN_USERNAME`, `ADMIN_EMAIL`, `ADMIN_PASSWORD` | no | If all three are set and no admin exists yet, an ADMIN account is created on startup. |

## Roles

- **ADMIN**: full access, including user management and reports.
- **DRIVER**: reads vehicles, routes, schools and scholars; creates and updates log entries, fuel expenses, attendance and trip passengers. Cannot delete. A driver only sees and changes records belonging to the Driver they are linked to (`PUT /api/users/{id}/driver`), and only sees scholars on routes assigned to them.
- **USER**: default after `POST /api/auth/register`. Can log in but has no data access until an ADMIN assigns a role.
- **PARENT**: reserved for a future parent portal.

A new account has no access. To onboard a driver: they register, an ADMIN sets their role to `DRIVER` (`PUT /api/users/{id}/role`) and links them to their Driver record.

## API overview

All endpoints except `/api/auth/**` need `Authorization: Bearer <token>`. Responses use `{ success, message, data, timestamp }`.

| Area | Endpoints |
|---|---|
| Auth | `POST /api/auth/register`, `POST /api/auth/login` |
| Users (admin) | `GET /api/users`, `PUT /api/users/{id}/role`, `PUT /api/users/{id}/driver` |
| CRUD | `/api/drivers`, `/api/vehicles`, `/api/routes` (plus `/search?pickupArea=`), `/api/schools`, `/api/scholars`, `/api/parents`, `/api/payments`, `/api/vehicle-log-entries`, `/api/fuel-expenses`, `/api/attendances`, `/api/trip-scholars`, `/api/vehicle-maintenances`, `/api/vehicle-permits`, `/api/driver-route-assignments`, `/api/scholar-route-assignments` |
| Reports (admin) | `GET /api/reports/usage?groupBy=VEHICLE\|DRIVER\|MONTH&from=2026-11-01&to=2026-11-30&vehicleId=&driverId=` |

Each CRUD resource supports `GET` (list), `GET /{id}`, `POST`, `PUT /{id}` and `DELETE /{id}`. Related records are referenced by id (for example `vehicleId`).

## Tests

```
./mvnw clean test
```

Tests use an in-memory database and their own throwaway JWT secret, so no environment setup is needed.

## Logging trips

A trip needs only where it went and how far. Drivers send:

```json
{
  "fromArea": "Goodwood",
  "toArea": "Lavis",
  "totalBusinessKm": 32.5,
  "vehicleId": 1
}
```

- `date` and `time` default to now. `totalPersonalKm`, `openingKm` and `closingKm` are optional (send both odometer readings or neither).
- Each trip records who drove it. A driver's trips always belong to that driver. An admin or the owner can add `driverId` to log a trip for someone else; without it the trip goes to their own linked driver, or the vehicle's usual driver.
- `GET /api/vehicle-log-entries?driverId=2&from=2026-11-01&to=2026-11-30&area=lavis` filters trips (newest first). Drivers only ever see their own.
- `GET /api/vehicle-log-entries/areas?q=lav` returns area names for the from and to boxes, most used first.
- `GET /api/reports/usage?groupBy=DRIVER` totals kilometres per driver, using who drove each trip.
