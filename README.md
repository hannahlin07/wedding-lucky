# Wedding Lucky

An interactive wedding event platform for guest participation, wedding wishes, and lucky draws.

婚禮互動活動平台，提供新人建立專屬婚禮房間，讓賓客透過 QR Code 參與活動、留下祝福及進行即時抽獎。

## Project Goals

- 建立可重複使用的多房間婚禮互動平台
- 提供手機友善的賓客操作介面
- 支援多輪抽獎及避免重複得獎
- 實作前後端分離架構
- 建立安全、可維護且可部署的完整 Web 系統

## Tech Stack

| Category             | Technology                 |
| -------------------- | -------------------------- |
| Backend              | Java 21, Spring Boot       |
| Web Framework        | Spring MVC                 |
| ORM                  | Spring Data JPA, Hibernate |
| Database             | MySQL 8.4 LTS              |
| Build Tool           | Maven                      |
| Version Control      | Git, GitHub                |
| Frontend (Planned)   | Vue 3, Vite, Pinia         |
| Security (Planned)   | Spring Security, JWT       |
| Deployment (Planned) | Docker, CI/CD              |

## Project Structure

```
wedding-lucky/
├── wedding-lucky-api/    # Spring Boot Backend
├── .gitignore
└── README.md
```

## Current Features

- Spring Boot application initialization
- MySQL database connection
- HikariCP connection pool
- RESTful Health Check API
- Environment-based database configuration

## Getting Started

### Prerequisites

- Java 21
- MySQL 8.4
- Git

### Database Configuration

Create a MySQL database named `wedding_lucky` and configure a dedicated application user.

Set the following environment variable before starting the backend:

| Variable    | Description            |
| ----------- | ---------------------- |
| DB_PASSWORD | Database user password |

Optional environment variables:

| Variable    | Default           |
| ----------- | ----------------- |
| DB_HOST     | 127.0.0.1         |
| DB_PORT     | 3306              |
| DB_NAME     | wedding_lucky     |
| DB_USERNAME | wedding_lucky_app |

### Run Backend

```
cd wedding-lucky-api
.\mvnw.cmd spring-boot:run
```

### Health Check API

```
GET http://localhost:8080/api/health
```

Example response:

```
{
  "application": "wedding-lucky-api",
  "status": "UP",
  "database": "UP"
}
```

## Development Roadmap

- [x] Backend project initialization
- [x] MySQL database configuration
- [x] Health Check API
- [ ] Vue 3 frontend initialization
- [ ] Wedding room management
- [ ] Guest registration
- [ ] Wedding wishes
- [ ] Lucky draw system
- [ ] Real-time event display
- [ ] Authentication and authorization
- [ ] Automated testing
- [ ] Production deployment

## Project Status

Under active development.
