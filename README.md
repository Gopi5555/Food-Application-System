# Food Delivery System: Microservices Architecture

**Stack:** Java 17, Spring Boot 3.2, Spring Cloud 2023.0 (Netflix Eureka, Spring Cloud Gateway, OpenFeign), Spring Data JPA, MySQL, Maven, Postman

---

## 1. Architecture

```
                         Postman / Client
                                |
                                v
                   +-----------------------+
                   |  API Gateway  :8080   |   single entry point
                   +-----------+-----------+
                               |  lb://<service-name>  (looks up Eureka)
        +----------------+-----+----------+-----------------+
        v                v                v                 v
  user-service    restaurant-service  food-service     order-service
     :8081             :8082             :8083             :8084
    fd_user         fd_restaurant        fd_food          fd_order
     (MySQL)          (MySQL)            (MySQL)          (MySQL)
                                                            |
                         OpenFeign calls (via Eureka) <-----+
                         user / restaurant / food services

        All services register with  -->  Eureka Server :8761
```

| Module | Port | Responsibility | Database |
|---|---|---|---|
| eureka-server | 8761 | Service registry (who is running where) | none |
| api-gateway | 8080 | Routes `/users`, `/restaurants`, `/foods`, `/orders` to the right service | none |
| user-service | 8081 | Customer profiles | fd_user |
| restaurant-service | 8082 | Restaurants and open/closed status | fd_restaurant |
| food-service | 8083 | Menu items, price, availability | fd_food |
| order-service | 8084 | Places and tracks orders; calls the other 3 services | fd_order |

**Database per service:** each service owns its schema. `food-service` stores `restaurantId` as a plain number, not a foreign key, because the restaurant table lives in another database. Services get each other's data through REST/Feign instead.

---

## 2. How each technology is used

**Netflix Eureka** (`eureka-server`, plus `eureka-client` in every other module)
- `@EnableEurekaServer` makes the app a registry.
- Each service has `spring.application.name` and `eureka.client.service-url.defaultZone`. On startup it registers its name, IP and port, and sends heartbeats.
- Nobody hardcodes `localhost:8082`. They ask for `restaurant-service` by name.

**Spring Cloud API Gateway** (`api-gateway/application.yml`)
- Each route has a `Path` predicate, such as `/orders/**`, and a target URI, such as `lb://order-service`.
- `lb://` means: ask Eureka for instances of that service and load-balance between them.
- The client only knows `http://localhost:8080`.

**OpenFeign** (`order-service/client/*`)
- You write an interface (`UserClient`, `RestaurantClient`, `FoodClient`). Feign generates the HTTP client.
- `@FeignClient(name = "food-service")` resolves through Eureka. Calling `foodClient.getFood(5)` becomes `GET http://<food-service-host>/foods/5`.
- `@EnableFeignClients` on the main class turns it on.

**Spring Data JPA + MySQL**
- Entities (`@Entity`) map to tables and `JpaRepository` gives CRUD with no SQL.
- `findByRestaurantId(...)` is a derived query: Spring builds the SQL from the method name.
- `ddl-auto: update` creates the tables automatically, and `createDatabaseIfNotExist=true` creates the schema.

**Maven**
- The root `pom.xml` is a parent (multi-module build). It sets the Spring Boot and Spring Cloud versions once, and every module inherits them.

---

## 3. What happens when an order is placed (`OrderService.placeOrder`)

```
POST http://localhost:8080/orders
 1. Gateway matches /orders/** -> forwards to order-service
 2. order-service  --Feign-->  user-service        (does the user exist?)
 3. order-service  --Feign-->  restaurant-service  (does it exist? is it open?)
 4. For each item: order-service --Feign--> food-service
       - is the food available?
       - does it belong to this restaurant?
       - total += price * quantity
 5. Save Order + items in fd_order, status = PLACED
 6. Return the order JSON
```

Error handling (`GlobalExceptionHandler`):
- A referenced user, restaurant or food is missing: **404**.
- A business rule is broken (closed restaurant, quantity <= 0, unavailable food): **400**.
- A dependent service is down: **503**.

Item name and price are copied into the order (a snapshot). If the menu price changes later, old orders keep their original totals.

---

## 4. Running it

**Prerequisites:** JDK 17+, Maven 3.9+, MySQL running on `localhost:3306`. Change the DB password in each `application.yml` (it is `root` by default).

```bash
mvn clean install        # builds all modules

# Start in this order (separate terminals):
cd eureka-server       && mvn spring-boot:run   # 1st: wait until it is up
cd api-gateway         && mvn spring-boot:run
cd user-service        && mvn spring-boot:run
cd restaurant-service  && mvn spring-boot:run
cd food-service        && mvn spring-boot:run
cd order-service       && mvn spring-boot:run
```

Open **http://localhost:8761**. All 5 services should appear in the registry after about 30 seconds.

---

## 5. Postman test flow (all calls go through the gateway, port 8080)

**1. Create a user:** `POST /users`
```json
{ "name": "Ravi Kumar", "email": "ravi@example.com", "phone": "9876543210", "address": "Kukatpally, Hyderabad" }
```

**2. Create a restaurant:** `POST /restaurants`
```json
{ "name": "Spice Garden", "address": "KPHB, Hyderabad", "cuisine": "Indian", "open": true }
```

**3. Create foods** (`POST /foods`, using the restaurant id from step 2)
```json
{ "name": "Chicken Biryani", "price": 250.00, "available": true, "restaurantId": 1 }
```
```json
{ "name": "Paneer Butter Masala", "price": 180.00, "available": true, "restaurantId": 1 }
```

**4. Place an order:** `POST /orders`
```json
{
  "userId": 1,
  "restaurantId": 1,
  "items": [ { "foodId": 1, "quantity": 2 }, { "foodId": 2, "quantity": 1 } ]
}
```
Expected total: 2 x 250 + 1 x 180 = **680.00**, status `PLACED`.

**5. Other calls**
- `GET /orders/1`: one order.
- `GET /orders/user/1`: all orders of a user.
- `PATCH /orders/1/status?status=DELIVERED`: update the status.
- `GET /foods/restaurant/1`: the restaurant's menu.

**Failure tests worth trying:** order with `userId: 999` gives 404. Set the restaurant `"open": false` and order, which gives 400. Stop `food-service` and order, which gives 503.

---

## 6. Interview talking points and improvements

- **Resilience:** add Resilience4j circuit breaker and Feign fallbacks, so the order service degrades gracefully when a dependency is down.
- **Consistency:** there are no distributed transactions. For a real system, use the Saga pattern or events (Kafka/RabbitMQ).
- **Security:** add JWT authentication at the gateway.
- **Config:** use Spring Cloud Config Server instead of per-service `application.yml` passwords.
- **Observability:** add Zipkin or Micrometer Tracing, so one request can be traced across services.
- **Testing:** unit-test `OrderService` with Mockito (mock the Feign clients) and add `@DataJpaTest` repository tests.
- **Deployment:** add a `Dockerfile` per service and a `docker-compose.yml` with MySQL.
