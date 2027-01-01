# Intelligent IT Support System

<p align="center">
  An intelligent IT support ticket platform built with React, Spring Boot, Python machine learning, and Docker Compose.
</p>

---

# 📖 Project Overview

Intelligent IT Support System helps employees submit and manage IT support tickets. The React frontend communicates with a Spring Boot REST API. A separate Python service analyzes ticket text and predicts its category, urgency, impact, and priority. Ticket and user data are stored in a deployed TiDB Cloud database.

The project is organized as three services: `frontend`, `backend`, and `ML-Service`. Docker Compose builds and runs the application services together. The database and Google OAuth provider remain external services.

---

# 🛠️ Tech Stack

## 🎨 Frontend

- React 19
- Vite
- React Router
- Tailwind CSS
- Axios
- Nginx for the production container

## ⚙️ Backend

- Java 21
- Spring Boot
- Spring Security
- Spring Data JPA and Hibernate
- REST APIs
- JWT authentication
- Google OAuth 2.0
- Maven

## 🤖 ML Service

- Python
- FastAPI
- scikit-learn and joblib
- NLTK text preprocessing
- Ticket category, urgency, impact, and priority prediction

## 🗄️ Database

- TiDB Cloud, using its MySQL-compatible connection
- Spring Data JPA and Hibernate
- TLS identity verification

## 🐳 DevOps & Tools

- Docker
- Docker Compose
- Git and GitHub
- Maven
- npm
- Postman for REST API testing
- IntelliJ IDEA and Visual Studio Code

---

# 🏗️ System Architecture

<p align="center">
  <img src="frontend/public/it-support-architecture.svg" width="1100" alt="Intelligent IT Support System architecture diagram"/>
</p>

### 🔄 Architecture Overview

The browser loads the React app from the frontend container on port `5173`. The app sends API requests to the Spring Boot backend on port `8080`. For ticket analysis, the backend calls the ML service over the Compose network at `http://ml-service:8000`. The backend connects to the externally deployed TiDB Cloud database over TLS.

Google OAuth is used as an external identity provider. Credentials and database settings are provided through environment variables and should not be committed to the repository.

---

# ✨ Features

- Employee account registration and sign-in
- Google OAuth sign-in
- JWT-based authenticated API access
- Role-based access for employees and administrators
- Employee ticket submission and tracking
- Administrator ticket review and management
- ML-based ticket category prediction
- Ticket urgency prediction
- Priority calculation and manual-review indication
- Employee and department information management
- React single page application with protected routes
- REST API testing with Postman

---

# 🤖 Model Accuracy

The Support Vector Machine was selected. It achieved **86.93% test accuracy**. The evaluation set is imbalanced: class `4` accounts for 3,404 of 4,849 examples, while classes `1` and `3` have 7 and 14 examples.

| Classifier | Accuracy |
|---|---:|
| Support Vector Machine | 86.93% test accuracy (86.84% during model comparison) |
| Logistic Regression | 86.66% |
| SGD Classifier | 86.27% |
| Random Forest | 85.96% |
| Complement Naive Bayes | 85.50% |
| K-Nearest Neighbors | 84.86% |
| Multinomial Naive Bayes | 84.00% |
| Decision Tree | 81.38% |
# 📂 Project Structure

```text
Intelligent-IT-Support-System/
├── frontend/
│   ├── public/
│   │   └── it-support-architecture.svg
│   ├── src/
│   ├── Dockerfile
│   ├── nginx.conf
│   ├── package.json
│   └── vite.config.js
├── backend/
│   ├── src/
│   ├── .mvn/
│   ├── Dockerfile
│   ├── mvnw
│   └── pom.xml
├── ML-Service/
│   ├── models/
│   ├── notebook/
│   ├── main.py
│   ├── prediction.py
│   ├── preprocess.py
│   ├── Dockerfile
│   └── requirements.txt
├── docker_compose.yml
├── .env                 # Local only; ignored by Git
└── .gitignore
```

---

# 🧪 Run Locally

Start each service in its own terminal from the indicated folder.

## 1. ML Service

```powershell
cd D:\PERSONAL\IT-Support\ML-Service
"D:\anaconda\python.exe" -m uvicorn main:app --reload --port 8000
```

The ML API runs at `http://localhost:8000`.

## 2. Backend

```powershell
cd D:\PERSONAL\IT-Support\backend
.\mvnw.cmd spring-boot:run
```

Set the database, JWT, and Google OAuth environment variables before starting the backend. It runs at `http://localhost:8080`.

## 3. Frontend

```powershell
cd D:\PERSONAL\IT-Support\frontend
npm install
npm run dev
```

The Vite development server runs at `http://localhost:5173`.

## How the Backend Communicates with the ML Service

When an employee submits a ticket, the React frontend sends the ticket request to the Spring Boot REST API. The backend sends the ticket title and description to the ML service with an HTTP `POST` request to `/predict`. When both services run locally, the backend uses `http://127.0.0.1:8000`; in Docker Compose, it uses `http://ml-service:8000`.

The ML service preprocesses the text, predicts the ticket category, urgency, and impact, then derives the priority and whether manual review is needed. It returns the prediction as JSON to the backend, which handles the result as part of the ticket workflow.

---
# ⚙️ Run with Docker Compose

## 1. Configure environment variables

Create a `.env` file in the repository root. Set the values for the deployed database and OAuth app, plus a strong JWT secret. Do not commit `.env`.

```dotenv
SPRING_DATASOURCE_URL=jdbc:mysql://your-db-host:4000/your_database?sslMode=VERIFY_IDENTITY
SPRING_DATASOURCE_USERNAME=your_database_username
SPRING_DATASOURCE_PASSWORD=your_database_password
APP_JWT_SECRET=your_long_random_secret
GOOGLE_CLIENT_ID=your_google_client_id
GOOGLE_CLIENT_SECRET=your_google_client_secret
```

The `docker_compose.yml` file passes these settings into the backend container and configures the backend to reach ML using the Compose service name.

## 2. Build and start the services

Run from the repository root:

```powershell
docker compose -f .\docker_compose.yml up --build
```

Open the frontend at `http://localhost:5173`. The backend API is published at `http://localhost:8080`, and the ML service at `http://localhost:8000`.

Stop the services with:

```powershell
docker compose -f .\docker_compose.yml down
```

---

# 🔒 Security Notes

- Keep `.env` out of Git; `.gitignore` should exclude it.
- Supply database, JWT, and OAuth credentials through environment variables.
- Rotate any credentials that were shared or exposed, then update the local `.env`.
- The frontend API base URL is public configuration and is built into the frontend image.

---

# 👨‍💻 Developer

### Durga Prasad Koppula

GitHub: [KoppulaDurgaPrasad](https://github.com/KoppulaDurgaPrasad)

---

# ⭐ Support

If you find this project useful, consider giving the repository a star.










