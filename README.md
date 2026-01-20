# Ticketing System

A Spring Boot-based RESTful API designed to simulate a real-world IT Support or Customer Service ticketing environment. The system manages user registration, ticket lifecycle, and communication via email notifications.

---

## 🚀 Features

* **User Management**: Supports multiple roles including `USER`, `ADMIN`, and `SUPPORT_AGENT`.
* **Ticket Lifecycle**: Users can create tickets, while agents can claim or be assigned to them to move status from `OPEN` → `IN_PROGRESS` → `RESOLVED` → `CLOSED`.
* **Commenting System**: Secure commenting on tickets accessible to the ticket owner, assigned agent, or admins.
* **Search & Filtering**: Advanced ticket searching based on status, priority, and keywords using JPA Specifications.
* **Email Notifications**: Asynchronous email alerts sent to users upon successful ticket creation.
* **Security**: Stateless authentication using JWT (JSON Web Tokens) and Spring Security.
* **Dockerized**: Ready for containerized deployment with MySQL integration.

---

## 🛠 Tech Stack

* **Language**: Java 17
* **Frameworks**: Spring Boot 4.0.0, Spring Data JPA, Spring Security
* **Authentication**: JWT
* **Database**: MySQL
* **Build Tool**: Maven
* **Utilities**: Lombok
* **DevOps**: Docker, Docker Compose

---

## ⚙️ Getting Started

### Prerequisites

* Docker & Docker Compose
* Java 17 (if running locally)
* Maven (if running locally)

---

## 🔧 Configuration

The application requires the following environment variables:

```env
DB_USERNAME=your_db_username
DB_PASSWORD=your_db_password
MAIL_USERNAME=your_email
MAIL_PASSWORD=your_email_password
SECRET=your_jwt_secret_key
```

---

## ▶️ Running with Docker

1. Clone the repository:

```bash
git clone https://github.com/shreyasnandurkar/Ticketing-System.git
cd ticketing-system
```

2. Build and start the containers:

```bash
docker-compose up --build
```

3. The application will be available at:

```
http://localhost:8080
```

---

## 📡 API Endpoints

### Authentication

* `POST /api/auth/register` – Register a new user
* `POST /api/auth/login` – Login to receive a JWT token

### Tickets

* `POST /api/tickets` – Create a new ticket
* `GET /api/tickets` – Retrieve tickets based on user role
* `GET /api/tickets/search` – Search tickets with filters
* `PUT /api/tickets/{id}/claim` – Agents can claim a ticket

### Comments

* `POST /api/tickets/{ticketId}/comments` – Add a comment to a ticket
* `GET /api/tickets/{ticketId}/comments` – View all comments for a ticket

### Admin (Admin only)

* `GET /api/admin/users` – List all registered users
* `PUT /api/admin/users/{id}/role` – Update a user's role

---

## 📄 API Documentation

Once the application is running, Swagger UI is available at:

```
http://localhost:8080/swagger-ui.html
```

---

⭐ If you find this project useful, consider giving it a star!
