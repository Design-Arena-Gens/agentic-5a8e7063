# Cake Couture – Spring Boot Cake Ordering Platform

Cake Couture is a full-stack cake ordering web application built with Spring Boot, Thymeleaf, Spring Security, and MySQL. Customers can browse cakes, customize orders with special instructions and design uploads, manage their cart, and place simulated payments. Administrators manage the catalog, orders, and customers from a dedicated dashboard.

## Features

- **Customer experience**
  - Account registration & secure login
  - Cake catalog with search, filters, and featured items
  - Detailed cake pages, customizable order options, session-based cart
  - Checkout with dummy payment simulation and custom design uploads
  - Order history with status tracking and stored design previews
- **Admin capabilities**
  - Role-based admin portal protected by Spring Security
  - CRUD management for cakes with image uploads
  - Order management with status updates (Pending → Delivered)
  - Customer overview and sales dashboard with revenue metrics
- **Technology stack**
  - Spring Boot 3 (MVC, Security, Data JPA, Validation)
  - Thymeleaf templating & Bootstrap 5 UI
  - Hibernate ORM with MySQL (configurable via environment variables)
  - File-system storage for product and custom design images

## Getting Started

### Prerequisites

- JDK 17+
- Maven 3.9+
- A MySQL instance (local or remote)

### Configuration

Set the following environment variables (or adjust `src/main/resources/application.properties`):

- `DATABASE_URL` (default `jdbc:mysql://localhost:3306/cake_shop?createDatabaseIfNotExist=true&useSSL=false`)
- `DATABASE_USERNAME` (default `root`)
- `DATABASE_PASSWORD` (default `password`)
- `APP_STORAGE_ROOT` (optional, defaults to `uploads` inside the project root)

### Run Locally

```bash
mvn spring-boot:run
```

The application seeds an administrator (`admin@cakeshop.com` / `admin123`) and a featured cake catalog on first launch. Uploaded images are saved under the `uploads/` directory.

### Build

```bash
mvn clean package
```

Produces a runnable JAR in `target/cake-shop-0.0.1-SNAPSHOT.jar`.

## Project Structure

```
├── pom.xml
├── src
│   ├── main
│   │   ├── java/com/example/cakeshop
│   │   │   ├── config/        # Security, data seeding, resource handlers
│   │   │   ├── controller/    # MVC controllers for public & admin flows
│   │   │   ├── dto/           # Form and view models
│   │   │   ├── model/         # JPA entities and enums
│   │   │   ├── repository/    # Spring Data repositories
│   │   │   └── service/       # Business services & implementations
│   │   └── resources
│   │       ├── templates/     # Thymeleaf pages
│   │       └── static/        # CSS, JS, images
└── uploads/                   # Created at runtime for file uploads (ignored by Git)
```

## Environment Notes

- CSRF protection is disabled for simplicity; enable and configure it before production use.
- Payment processing is simulated. Integrate a real payment provider for live deployments.
- For deployments, provision the Spring Boot service separately (containers, VMs, etc.) and expose it to the frontend (if migrating to SPA/Next.js for Vercel).

## License

This project is released under the MIT License.

