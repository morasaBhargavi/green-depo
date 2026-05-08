# Green Depo

A Spring Boot marketplace where farmers list produce and consumers buy directly — no middlemen. Built with Java 17, Spring Boot 3.4.3, Spring Security, JPA/Hibernate, Thymeleaf, and Bootstrap 5.

## Features

### Roles
- **Admin** — manages farmers, consumers, products, and coupons; can soft-delete and restore.
- **Farmer** — lists products, manages inventory, views orders & sales analytics, replies to inquiries.
- **Consumer** — browses products, adds to cart/wishlist, places orders, reviews products, messages farmers, applies coupons.

### What's included
- Authentication & authorization (Spring Security, BCrypt, custom user-type filter, role-based URL rules)
- Product catalog with images, pickup location, payment options (`pre-pickup` / `on-pickup`), stock, purchase limits
- Cart and checkout with paid + cash-on-pickup item support; each `OrderItem` tracks `paymentStatus` independently
- **Reviews & ratings** — 1–5 star ratings with comments; one review per consumer per product; product page shows average + recent reviews
- **Wishlist / favorites** — heart toggle on product page; dedicated wishlist page; one-click remove
- **Coupons / discount codes** — admin creates `PERCENT` or `FLAT` coupons with min order, validity dates, usage limit; consumer previews savings on cart
- **Inquiries / messaging** — consumer-to-farmer threaded messages tied to a product; unread badge on farmer side; reply view
- Soft-delete (admin-deleted) for farmers, consumers, products with restore
- H2 console enabled for inspection at `/h2-console`

## Quick start

### Prerequisites
- Java 17+ (project tested with Java 23)
- The Maven wrapper is bundled — no separate Maven install needed
- Set `JAVA_HOME` to your JDK install (e.g. `C:\Program Files\Java\jdk-23` on Windows)

### Build
```powershell
$env:JAVA_HOME = "C:\Program Files\Java\jdk-23"
.\mvnw.cmd -DskipTests clean package
```
On macOS/Linux:
```bash
export JAVA_HOME=/path/to/jdk
./mvnw -DskipTests clean package
```

### Run
```bash
java -jar target/green-depo-0.0.1-SNAPSHOT.jar
# or pick a different port:
java -jar target/green-depo-0.0.1-SNAPSHOT.jar --server.port=8081
```

App is available at <http://localhost:8080> (or the port you chose).

## Database

The app ships configured for a **file-backed H2 database** at `./data/greendepo.mv.db` so data persists between restarts. The first startup seeds an admin, farmers, consumers, products, orders, reviews, wishlist items, coupons, and inquiries (see *Seeded data* below).

### Switch to MySQL
Edit `src/main/resources/application.properties`:
```properties
spring.datasource.url=jdbc:mysql://localhost:3306/greendepo?createDatabaseIfNotExist=true
spring.datasource.username=root
spring.datasource.password=YOUR_PASSWORD
spring.datasource.driver-class-name=com.mysql.cj.jdbc.Driver
```
The MySQL connector is already on the classpath.

### Reset to a clean DB
Stop the app and delete the `./data/` directory, then restart — the seed runs again.

### Inspect the DB live
With the app running, visit <http://localhost:8080/h2-console>:
- JDBC URL: `jdbc:h2:file:./data/greendepo`
- User: `sa`
- Password: *(leave blank)*

## Seeded credentials

| Role | Username | Password |
|------|----------|----------|
| Admin | `admin` | `Admin@2026` |
| Farmer | `ramesh_kumar` | `Ramesh@123` |
| Farmer | `suresh_patil` | `Suresh@123` |
| Farmer | `anita_devi` | `Anita@123` |
| Farmer | `vijay_rao` | `Vijay@123` |
| Farmer | `lakshmi_iyer` | `Lakshmi@123` |
| Farmer | `hari_singh` | `Hari@123` |
| Farmer | `meera_joshi` | `Meera@123` |
| Farmer | `balu_reddy` | `Balu@123` |
| Consumer | `arjun_shah` | `Arjun@123` |
| Consumer | `priya_nair` | `Priya@123` |
| Consumer | `karan_mehta` | `Karan@123` |
| Consumer | `neha_kapoor` | `Neha@123` |
| Consumer | `rohit_verma` | `Rohit@123` |
| Consumer | `sneha_pillai` | `Sneha@123` |
| Consumer | `aditya_bose` | `Aditya@123` |
| Consumer | `kavya_menon` | `Kavya@123` |
| Consumer | `siddharth_rao` | `Sid@1234` |
| Consumer | `isha_gupta` | `Isha@123` |

You can sign in with the username, the auto-generated unique ID, or the registered phone number.

## Seeded data summary

After first startup the database contains:
- 8 farmers across Punjab, Maharashtra, UP, Karnataka, Tamil Nadu, Rajasthan, MP, Andhra Pradesh
- 10 consumers across major Indian cities
- 25 products across cereals, pulses, vegetables, fruits, spices, dry fruits, beverages, oilseeds, sweeteners
- 10 orders with mixed `PENDING` / `PAID` / `READY_FOR_PICKUP` / `COMPLETED` statuses, mixed pre-pickup and on-pickup payments
- 10 product reviews (3–5 stars)
- 12 wishlist entries spread across consumers
- 5 coupons (`WELCOME10`, `FRESH50`, `HARVEST15`, `MONSOON25`, `EXPIRED5` for demo)
- 4 inquiries (3 with farmer replies, 1 awaiting response)

## Key URLs

### Public
- `/` — home page
- `/login` — consumer & farmer login
- `/login/adminportal` — admin login
- `/register/farmer`, `/register/consumer` — registration

### Consumer
- `/consumer-dashboard` — browse products
- `/consumer/product/{productId}` — product details + reviews + Q&A + wishlist toggle
- `/consumer/my-kart` — cart with coupon preview
- `/consumer/my-orders` — order history
- `/consumer/wishlist` — saved items
- `/consumer/inquiries` — messages with farmers

### Farmer
- `/farmer-dashboard` — overview
- `/farmer/products` — manage own products
- `/farmer/orders` — incoming orders
- `/farmer/sales-analytics` — totals
- `/farmer/inquiries` — incoming consumer questions

### Admin
- `/admin-dashboard` — overview cards
- `/admin/farmers`, `/admin/consumers`, `/admin/products` — manage entities
- `/admin/coupons` — create and toggle coupons

## Project layout

```
src/main/java/com/example/demo/
├── GreenDepoApplication.java        # main
├── config/
│   ├── DataInitializer.java         # seeds DB on first run
│   └── SecurityConfig.java          # security rules
├── controller/                      # @Controller endpoints (HTTP layer)
├── model/                           # JPA entities
├── repository/                      # Spring Data repositories
├── service/                         # business logic
├── security/UserTypeAuthenticationFilter.java
└── util/                            # ID generators

src/main/resources/
├── application.properties           # DB + server config
├── data/                            # static JSON (states, product types)
├── static/                          # static assets
└── templates/                       # Thymeleaf views
```

## Development notes

- `spring.jpa.hibernate.ddl-auto=update` — schema is created/updated automatically from the entity classes.
- `spring.jpa.show-sql=true` and `org.springframework.security` set to DEBUG — handy for local debugging, **disable in production**.
- `spring.devtools` is included; LiveReload restarts the app on classpath change.
- Passwords are BCrypt-hashed via `BCryptPasswordEncoder`.
- CSRF is enabled (Spring Security default). All Thymeleaf forms use `th:action` so the CSRF token is auto-injected.

## Production checklist (before deploying)

- [ ] Set strong admin password and rotate seeded user passwords
- [ ] Switch to a production DB (MySQL/Postgres) and disable `ddl-auto=update` in favour of migrations (Flyway/Liquibase)
- [ ] Disable H2 console (`spring.h2.console.enabled=false`)
- [ ] Lower logging levels (`logging.level.org.springframework.security=INFO`)
- [ ] Remove `/test/**` debug endpoints in `TestController`
- [ ] Remove the raw-password DEBUG logs in `UserService` (lines noted in code comments)
- [ ] Configure HTTPS, secure cookies, HSTS
- [ ] Externalize secrets via environment variables, not `application.properties`

## License

Demo project. No license attached.
