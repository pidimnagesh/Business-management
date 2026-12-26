# BizNexus — Business Management System

**BizNexus** is a full-stack business management starter application with a polished public landing page and a connected operations workspace.

## Included modules
- **Public website:** responsive landing page, custom hero visual, animated text/visual entrance, floating cards, animated teal/blue/green gradient CTAs, feature overview and about section.
- **Dashboard:** product, order, customer and revenue totals; team/supplier/stock summaries; low-stock watchlist.
- **Inventory:** create, edit, search and delete products; SKU, category, price, quantity and reorder threshold.
- **Orders:** create and view orders; backend validates stock and deducts inventory when an order is created.
- **Customers:** customer contact directory with CRUD operations.
- **Suppliers:** supplier contacts with CRUD operations.
- **Team:** user/team directory with CRUD operations.
- **Backend:** Java 17, Spring Boot 3, REST APIs, JPA/Hibernate and MySQL.
- **Deployment:** Dockerfiles and Docker Compose for frontend, API and MySQL.

## Project structure
```text
BizNexus/
├── backend/                 # Spring Boot REST API
│   ├── src/main/java/       # Models, repositories, controllers, config
│   ├── src/main/resources/  # Database configuration
│   └── Dockerfile
├── frontend/                # React + Vite website and workspace
│   ├── public/assets/       # Generated BizNexus hero visual
│   ├── src/                 # React components and responsive styling
│   ├── Dockerfile
│   └── nginx.conf
├── docker-compose.yml
├── .env.example
└── README.md
```

## Option A — Run locally (Eclipse + VS Code)

### Requirements
- JDK 17 or newer
- Maven 3.8+
- Node.js 18+ (20 recommended)
- MySQL 8+

### 1. Create the database
Start MySQL Workbench and run:
```sql
CREATE DATABASE biznexus;
```

### 2. Configure backend database access
Open `backend/src/main/resources/application.properties` and update:
```properties
spring.datasource.username=root
spring.datasource.password=YOUR_MYSQL_PASSWORD
```

### 3. Start the backend
In Eclipse: **File → Import → Maven → Existing Maven Projects**, select the `backend` folder, then run `BizNexusApplication.java` as a Java application.

Or use a terminal:
```bash
cd backend
mvn spring-boot:run
```
API health check: http://localhost:8080/api/health

### 4. Start the frontend
Open a second terminal:
```bash
cd frontend
npm install
npm run dev
```
Open the Vite URL (normally http://localhost:5173). The Vite development server proxies `/api` calls to `http://localhost:8080`.

## Option B — Run the full stack with Docker
Install Docker Desktop, then from the project root:
```bash
cp .env.example .env
# Edit .env and choose a local DB_PASSWORD
docker compose up --build
```
Open http://localhost:3000. The API is available at http://localhost:8080/api/health.
To stop:
```bash
docker compose down
```
To also delete the local database volume (destructive):
```bash
docker compose down -v
```

## REST API overview
| Method | Endpoint | Purpose |
|---|---|---|
| GET | `/api/health` | API status |
| GET, POST | `/api/products` | List/create products |
| GET | `/api/products/low-stock` | Low-stock list |
| PUT, DELETE | `/api/products/{id}` | Update/delete product |
| GET, POST | `/api/users` | List/create team members |
| PUT, DELETE | `/api/users/{id}` | Update/delete team member |
| GET, POST | `/api/customers` | List/create customers |
| PUT, DELETE | `/api/customers/{id}` | Update/delete customer |
| GET, POST | `/api/suppliers` | List/create suppliers |
| PUT, DELETE | `/api/suppliers/{id}` | Update/delete supplier |
| GET, POST | `/api/orders` | List/create orders |
| PUT | `/api/orders/{id}/status` | Update order status |
| GET | `/api/dashboard` | Dashboard aggregates |

## Order workflow
When an order is submitted, the API finds the product by exact product name, checks available quantity, reduces stock and saves the order. If the product does not exist or stock is insufficient, the API returns a validation error. For real deployments, this workflow should be moved into a transactional service and use product IDs rather than names.

## Important production-readiness notes
This ZIP is a complete runnable **development project**, not a fully secured commercial ERP. Before exposing it to the internet or using real customer/business data, add authentication (e.g. Spring Security with secure sessions/JWT), role-based authorization, password hashing, audit logs, pagination, stronger validation, database migrations, automated tests, backups, HTTPS, secrets management and transactional order services. The Team module is a business directory only; it does not authenticate users. Do not put real passwords or secrets in source control.

## Customization
- Replace `frontend/public/assets/biznexus-hero.png` to change the landing hero visual.
- Adjust colors, transitions and responsive breakpoints in `frontend/src/style.css`.
- Add modules by extending the backend model/repository/controller and frontend schema/navigation.
