# Gatekeeper – Custom API Gateway

A custom API Gateway built with **Spring Boot** to manage API traffic through centralized routing, authentication, authorization, rate limiting, and request processing. The project follows a multi-service architecture and uses Redis and Apache Kafka to support traffic management and asynchronous event publishing.

## 🚀 Features

- **Dynamic Routing:** Routes incoming requests to configured backend services.
- **JWT Authentication:** Secures API access using JSON Web Tokens.
- **Role-Based Access Control (RBAC):** Restricts access to APIs based on user roles.
- **Redis-Based Rate Limiting:** Controls request frequency to prevent excessive API traffic.
- **Kafka-Based Asynchronous Event Publishing:** Publishes events asynchronously using Apache Kafka.
- **POST Request Idempotency:** Helps prevent duplicate processing of POST requests.
- **Route-Level Timeouts:** Configures timeouts for individual routes to handle slow backend services.
- **Request/Response Transformation:** Modifies incoming requests and outgoing responses as required.
- **Request Correlation IDs:** Tracks requests across services for easier debugging and tracing.
- **AOP-Based Admin Auditing:** Uses Spring AOP to capture administrative operations for auditing.

## 🛠️ Tech Stack

| Technology | Purpose |
|---|---|
| Java | Core programming language |
| Spring Boot | Backend application framework |
| Spring Security | Authentication and authorization |
| JWT | Token-based authentication |
| MySQL | Relational database |
| Redis | Rate limiting |
| Apache Kafka | Asynchronous event publishing |
| MongoDB | NoSQL data storage |
| Spring AOP | Administrative auditing |
| Maven | Dependency and build management |
| Docker Compose | Local infrastructure setup |

## 🏗️ Project Structure

```text
gatekeeper/
│
├── api-management-service/
│   └── src/
│
├── smart-gateway-service/
│   └── src/
│
├── analytics-service/
│
├── compose.yaml
├── .env.example
├── .gitignore
└── README.md
```

### Services

**1. API Management Service**
- Manages API and gateway configurations.
- Provides management APIs.
- Handles administrative operations and access control.

**2. Smart Gateway Service**
- Acts as the entry point for incoming API requests.
- Handles dynamic routing and request processing.
- Applies authentication, authorization, rate limiting, and other gateway policies.

**3. Analytics Service**
- Reserved for future development.

## ⚙️ Prerequisites

Make sure you have the following installed:

- Java (compatible with your project's configured version)
- Maven
- Docker Desktop
- MySQL
- IntelliJ IDEA or another Java IDE

## 🔧 Getting Started

### 1. Clone the repository

```bash
git clone <YOUR_GITHUB_REPOSITORY_URL>
cd gatekeeper
```

### 2. Configure environment variables

Create your local `.env` file using the example:

**Windows PowerShell:**

```powershell
Copy-Item .env.example .env
```

Update `.env` with your local database credentials, JWT secret, and gateway credentials.

> Keep your `.env` file private. Never commit credentials or secrets to GitHub.

**Important:** Spring Boot does not automatically load a standard `.env` file. Configure these variables in your IDE's run configuration or your environment before starting the services.

### 3. Start Redis and Kafka

Run the following command from the project root:

```bash
docker compose up -d
```

This starts the infrastructure services defined in `compose.yaml`.

### 4. Configure the database

Create the required MySQL database and configure its connection details through the environment variables.

Make sure the database is available before starting the API Management Service.

### 5. Run the services

Open the project in IntelliJ IDEA and configure the required environment variables for each service.

Start the services in the following order:

1. API Management Service
2. Smart Gateway Service

The configured application ports are:

| Service | Port |
|---|---:|
| Smart Gateway Service | 8080 |
| API Management Service | 8081 |
| Redis | 6379 |
| Kafka | 9092 |

## 🔐 Configuration

The project uses environment variables to keep sensitive configuration outside the source code.

Refer to `.env.example` for the required variable names and example values.

Typical configuration includes:

- Database URL, username, and password
- JWT signing secret
- Gateway management credentials
- Kafka bootstrap server
- Kafka topic and consumer group

## 🧪 Testing

Use Postman or another API client to test the gateway endpoints.

Suggested areas to verify:

- Dynamic route configuration and request forwarding
- JWT authentication and invalid-token handling
- Role-based access restrictions
- Redis rate-limit behavior
- POST idempotency for repeated requests
- Route timeout behavior
- Request and response transformations
- Correlation ID propagation
- Kafka event publishing
- Administrative audit logging

## 🎯 Project Objective

The objective of Gatekeeper is to build a centralized API traffic management layer that provides security, controlled access, request processing, and reliable communication between backend services.

The project demonstrates practical implementation of backend engineering concepts using Spring Boot and supporting infrastructure technologies.

## 👨‍💻 Author

**Abhay Agrawal**

- GitHub: [github.com/Abhayagrawal18](https://github.com/Abhayagrawal18)

---

⭐ If you find this project interesting, feel free to explore the repository and share your feedback.