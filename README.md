# Masr Delivery

A food delivery backend built with **Java and Spring Boot**. It covers the full life of an order: customers browse restaurants and place orders, restaurants accept and prepare them, riders pick up and deliver, and admins manage the platform and read reports.

> Status: work in progress. Spring Security with JWT is in place (BCrypt password hashing, role-based access for admin, customer, restaurant and rider), and data is stored in Oracle through Spring Data JPA. Automated tests are next. There is no admin account on a fresh database yet, so the admin and report endpoints cannot be used until one is seeded.

## Features

- **Auth:** register a customer, log in, get a JWT, call protected endpoints with it.
- **Customers:** browse and search restaurants, filter them, view menu items, place an order (with an optional promotion code), pay, cancel, track status, view order history.
- **Restaurants:** accept, prepare and mark orders ready, manage menu items, combos and stock, list today's orders.
- **Riders:** go on or off duty, get an assigned order, mark pickup and delivery, view delivery statistics.
- **Admin:** create admins, add restaurants and riders, create promotions, list everything, remove restaurants.
- **Reports:** total revenue for a date range, top restaurants of a month, average order per district, orders per status, rider deliveries, most frequent menu item, peak hour, inactive customers.
- **Delivery distance:** a district is turned into coordinates through the OpenStreetMap Nominatim API, used for routing and distance.

## Tech stack

| Area | Tools |
| --- | --- |
| Language | Java 26 |
| Framework | Spring Boot 4.1.2 (Spring MVC / REST) |
| Security | Spring Security, JWT (jjwt 0.13.0), BCrypt |
| Persistence | Spring Data JPA / Hibernate, Oracle (ojdbc11) |
| Build | Maven |
| Validation | Spring Validation (Jakarta annotations) |
| Mapping | MapStruct |
| Boilerplate | Lombok |
| Other | Spring Boot Actuator, springdoc, Datafaker |

## Security

Authentication is a stateless JWT bearer token. Passwords are hashed with BCrypt on every create path.

- `POST /main/register` creates a CUSTOMER and returns a token (new accounts are always customers).
- Login returns `{"token": "...", "tokenType": "Bearer", "expiresIn": 86400000}`.
- Send the token on every protected call: `Authorization: Bearer <token>`.

Roles live in the `role` column of `users` and map to `ROLE_<ROLE>`. Tokens are HMAC-signed, carry the email as `sub` plus a `roles` claim, and expire after `jwt.expiration-ms` (24 h). There is no refresh token and no logout or blacklist, so a token stays valid until it expires.

| Role | Protected endpoints |
| --- | --- |
| ADMIN | `/admin/**`, `/report/**` |
| CUSTOMER | `/customer/**` |
| RESTAURANT | `/restaurant/**` |
| RIDER | `/rider/**` |

`/main/**` is open: login, register, browse and search restaurants, view a menu. Roles are enforced with `@PreAuthorize` on the controller classes; the URL-level rule in `SecurityConfig` currently permits every request, so protection lives entirely on those annotations.

Note: login is currently `GET /main/login` with a JSON request body. Switching it to `POST` is on the fix list; the example below uses it as it is today.

## Architecture

Layered structure under `src/main/java/org/route`:

```
controller/   REST endpoints (Admin, Customer, Restaurant, Rider, Report, LogIn)
service/      business logic (Order, Customer, Restaurant, Rider, Admin, Invoice,
              Geocoding, Routing, Distance, MenuItem, Promotion)
repository/   Spring Data JPA repositories, plus ReadyOrdersRepository
              (in-memory queue of READY order ids)
secuirty/     SecurityConfig, JwtAuthenticationFilter, JwtService, AuthService,
              MasrDeliveryUserDetailsService
model/        domain objects (Order, Customer, Restaurant, Rider, items,
              promotions, order states)
dto/          request and response objects
mapper/       MapStruct mappers between models and DTOs
validation/   input validation for customer, restaurant and rider
exception/    custom exceptions and a global exception handler
config/       AppConfig and typed order properties
enums/        OrderStatus, CustomerLoyaltyTier, VehicleType, UserRole
```

Request flow: `controller -> service -> repository`, with DTOs and mappers at the edges.

## Design patterns used

| Pattern | Where |
| --- | --- |
| State | Order lifecycle in `model/orderStatus` (Placed, Accept, Preparing, Ready, Assigned, OutForDelivery, Delivered, Cancel) |
| Factory | `model/Items/ItemFactory` creates `standard` and `combo` menu items |
| Composite-style items | `Combo` and `StandardItem` share the `MenuItem` type |
| Strategy | Promotions in `model/orderPromotion` (fixed amount, subtotal discount, free delivery) |
| Observer / listener | Restaurant filters in `model/restaurntFilterObserver` (cuisine, district, price ceiling, rate) |
| Builder | Response and error objects |
| Dependency Injection | Constructor injection across controllers and services |

## Configuration

`src/main/resources/application.properties`:

| Property | Meaning |
| --- | --- |
| `order.delivery-free`, `order.delivery-base`, `order.delivery-fee-per-km`, `order.service-rate`, `order.discount-rate` | delivery and service pricing |
| `spring.datasource.url`, `.username`, `.password` | Oracle connection (defaults to a local `FREEPDB1` PDB) |
| `jwt.secret-key` | base64 HMAC key used to sign tokens (35 bytes decoded) |
| `jwt.expiration-ms` | token lifetime, `86400000` = 24 h |
| `jwt.issuer` | `iss` claim |

> The datasource password and the JWT key currently in `application.properties` are local development values. Supply your own through environment variables and reference them as `${DB_PASSWORD}` and `${JWT_SECRET_KEY}`. A new key: `openssl rand -base64 32`.

## How to run

Requirements: JDK 26 (the `java.version` in `pom.xml`), Maven, and a running Oracle database. Hibernate creates or updates the tables from the entities on startup (`spring.jpa.hibernate.ddl-auto=update`). Geocoding needs internet access.

```bash
git clone https://github.com/mayar-aldeb/E-Commerce-Masr-Delivery.git
cd E-Commerce-Masr-Delivery
mvn spring-boot:run
```

The app starts on `http://localhost:8080`.

## API overview

Every path below is as defined in the controllers. All `/admin`, `/customer`, `/restaurant`, `/rider` and `/report` endpoints need a bearer token with the matching role.

**Open (`/main`)**

| Method | Path | Purpose |
| --- | --- | --- |
| GET | `/main/login` | Log in (JSON body: `email`, `password`) |
| POST | `/main/register` | Register a customer |
| GET | `/main/restaurants` | Browse with filters (list in request body) |
| GET | `/main/restaurantsSearch?search=` | Search restaurants |
| GET | `/main/menuItems/{restaurantId}` | Menu items of a restaurant |

**Admin (`/admin`)**

| Method | Path | Purpose |
| --- | --- | --- |
| POST | `/admin/newAdmin` | Create an admin |
| POST | `/admin/newRestaurant` | Add a restaurant |
| DELETE | `/admin/removeRestaurant/{id}` | Remove a restaurant |
| POST | `/admin/addRider` | Add a rider |
| POST | `/admin/newPromotion` | Create a promotion |
| GET | `/admin/restaurants`, `/riders`, `/customers`, `/promotions` | List each |

**Customer (`/customer`)**

| Method | Path | Purpose |
| --- | --- | --- |
| POST | `/customer/newOrder` | Place an order |
| POST | `/customer/payOrder/{orderId}` | Pay from wallet |
| GET | `/customer/orderStatus/{orderId}` | Order status |
| POST | `/customer/cancelOrder/{orderId}` | Cancel an order |
| GET | `/customer/customerOrders/{customerId}` | Order history (customer comes from the token) |

**Restaurant (`/restaurant`)**

| Method | Path | Purpose |
| --- | --- | --- |
| PATCH | `/restaurant/acceptOrder/{orderId}`, `/prepareOrder/{orderId}`, `/readyOrder/{orderId}` | Move an order forward |
| GET | `/restaurant/newOrders` | Today's orders and revenue |
| POST | `/restaurant/newMenuItem` | Add a menu item (`itemType`: `standard` or `combo`) |
| DELETE | `/restaurant/removeMenuItem?menuItemId=` | Remove a menu item |
| PATCH | `/restaurant/availableItem?menuItemId=`, `/unavailableItem?menuItemId=` | Toggle availability |
| PATCH | `/restaurant/newStock?menuItemId=&stock=` | Update stock |
| POST | `/restaurant/newComboItem?comboId=&menuItemId=` | Add item to a combo |
| DELETE | `/restaurant/removeComboItem?comboId=&menuItemId=` | Remove item from a combo |

**Rider (`/rider`)** (the rider comes from the token)

| Method | Path | Purpose |
| --- | --- | --- |
| PATCH | `/rider/onDuty`, `/rider/offDuty` | Duty status |
| PATCH | `/rider/newOrder` | Get an order assigned |
| GET | `/rider/assignedOrder` | View assigned order |
| PATCH | `/rider/pickUp`, `/rider/deliverOrder` | Delivery progress |
| GET | `/rider/personalDeliveryStatistics` | Rider statistics |

**Reports (`/report`, ADMIN)**

`GET /report/TotalRevenue?startDate=&endDate=`, `/topRestaurants?month=&year=`, `/ordersPerDistrict?district=`, `/filterRestaurants?rate=&completedOrders=`, `/ordersPerStatus`, `/ridersDeliveries`, `/frequentlyMenuItem`, `/ordersOfCustomer/{id}`, `/peakHour`, `/notActiveCustomers`

### Example requests

Register a customer (name required, phone must match `01[0125]` + 8 digits = 11 digits total, balance positive; the address is geocoded, so this needs internet):

```bash
curl -X POST http://localhost:8080/main/register \
  -H "Content-Type: application/json" \
  -d '{
    "username": "Sara Ahmed",
    "email": "sara@example.com",
    "password": "S3cret-pass",
    "phone": "01012345678",
    "address": { "district": "Nasr City", "details": "Street 10, Building 4" },
    "balance": 500
  }'
```

Log in and use the token:

```bash
TOKEN=$(curl -s -X GET http://localhost:8080/main/login \
  -H "Content-Type: application/json" \
  -d '{"email":"sara@example.com","password":"S3cret-pass"}' | jq -r .token)

curl -H "Authorization: Bearer $TOKEN" http://localhost:8080/customer/orderStatus/1
```

Place an order (CUSTOMER token; the customer comes from the token, so the body has no `customerId`):

```bash
curl -X POST http://localhost:8080/customer/newOrder \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer $TOKEN" \
  -d '{
    "restaurantId": 1,
    "deliveryAddress": { "district": "Nasr City", "details": "Street 10, Building 4" },
    "itemsRequest": [ { "itemId": 1, "quantity": 2 } ],
    "promotionCode": null
  }'
```

Restaurants, riders and admins are created by an ADMIN token (`username`, `email`, `password`, plus `address` and `rate` for a restaurant, `vehicleType` for a rider).

### Errors

Business exceptions return one shape from the global exception handler:

```json
{
  "message": "...",
  "timestamp": "2026-12-14T18:00:00",
  "path": "/customer/payOrder/1",
  "status": "NOT_FOUND",
  "error": "POST"
}
```

That handler covers only the custom exceptions. Authentication and authorization failures (401/403) and validation errors come back in Spring's default shape, not this one.

## Roadmap

- [x] Spring Data JPA with a relational database (Oracle)
- [x] Spring Security with JWT
- [ ] Seed the first admin account (none exists on a fresh database)
- [ ] Unit and integration tests (JUnit, Mockito, spring-security-test)
- [ ] Switch `ddl-auto` to `validate` and add database migrations
- [ ] OpenAPI / Swagger documentation
- [ ] Dockerfile

## Known limitations

- No admin is seeded, so a fresh clone cannot create a restaurant or rider: `/admin/**` needs an ADMIN token and there is no way to get one yet.
- Login is a GET with a request body; it should be a POST.
- No refresh token, logout or token blacklist, and no rate limiting on login.
- No tests yet.
- The JWT key and database password in `application.properties` are development values and are committed; they need replacing, and the key needs rotating.
- The URL-level security rule permits all requests; roles rest on `@PreAuthorize` on the controllers, so a new controller without the annotation would be public.
- `ReadyOrdersRepository` keeps the ready-order queue in memory, so it is rebuilt from the database on startup and is not shared between instances.

## Author

Mayar Mostafa Abdo, Junior Backend Developer. [LinkedIn](https://www.linkedin.com/in/mayar-mostafa-375112259) | Mayar.aldeb9@gmail.com
