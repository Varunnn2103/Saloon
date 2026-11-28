# Vela Salon — Deployment & Run Guide

## 🚀 Deployed Architecture

The project is fully containerized and running via **Docker Compose**:

| Service | Container Name | Internal Port | Host Port | Technology |
|---|---|---|---|---|
| **Frontend** | `saloon-frontend` | `3000` | **`3001`** | Next.js 14, React 18, Tailwind CSS |
| **Backend** | `saloon-backend` | `8080` | **`8082`** | Spring Boot 3.5, Java 21, JPA/Hibernate |
| **Database** | *Cloud Hosted* | `5432` | — | Supabase PostgreSQL 17 |

---

## 🌐 Live Access URLs

- **Web Application**: [http://localhost:3001](http://localhost:3001)
- **Backend API Direct**: [http://localhost:8082/api](http://localhost:8082/api)
- **API Health Check**: [http://localhost:8082/](http://localhost:8082/)

> **Note**: In the containerized network, all API requests from the frontend to `/api/*` are automatically proxied internally to `http://backend:8080`.

---

## 🛠️ Docker Management Commands

Run these commands from the project root (`c:\Users\Administrator\Downloads\saloon project\saloon project`):

### View Container Status
```powershell
docker compose ps
```

### View Live Logs
```powershell
# Both services
docker compose logs -f

# Frontend only
docker compose logs -f frontend

# Backend only
docker compose logs -f backend
```

### Stop Containers
```powershell
docker compose down
```

### Restart / Rebuild Containers
```powershell
docker compose up --build -d
```
