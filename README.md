# Kerala Tourism RAG Assistant

An AI-powered Kerala tourism website that combines destination guides, user accounts,
enquiries, and a retrieval-augmented assistant powered by Ollama.

![Java](https://img.shields.io/badge/Java-17-orange)
![Spring Boot](https://img.shields.io/badge/Spring%20Boot-3.2.12-brightgreen)
![MySQL](https://img.shields.io/badge/MySQL-Database-blue)
![Ollama](https://img.shields.io/badge/Ollama-TinyLlama-black)
![Frontend](https://img.shields.io/badge/Frontend-HTML%20%7C%20CSS%20%7C%20JavaScript-yellow)

## Overview

Kerala Tourism RAG Assistant is a full-stack tourism application for exploring Kerala.
It includes destination pages, hill stations, backwaters, beach locations, a tourism
enquiry form, signup/login, an admin dashboard, and an AI chatbot.

The assistant loads tourism content from `backend/src/main/resources/AIData.txt`,
finds the most relevant destination section, and sends that context with the user's
question to a local Ollama model. This keeps responses grounded in the project's
tourism data.

## Features

- Responsive Kerala tourism website
- Destination, hill station, backwater, and beach guides
- Interactive map pages and attractions
- Signup and login with JWT authentication
- Enquiry submission and storage
- Admin dashboard for viewing application users
- Session-based chatbot interface
- RAG-style retrieval from the local tourism knowledge file
- Local AI responses through Ollama; no external AI API is required

## Tech Stack

| Layer | Technology |
| --- | --- |
| Frontend | HTML5, CSS3, JavaScript |
| Backend | Java 17, Spring Boot 3.2.12 |
| Database | MySQL |
| ORM | Spring Data JPA / Hibernate |
| Authentication | Spring Security, JWT |
| AI runtime | Ollama with the `tinyllama` model |
| Build tool | Maven |

## Project Structure

```text
.
├── backend/
│   ├── src/main/java/com/tourism/
│   │   ├── controller/       # REST controllers
│   │   ├── service/          # Service interfaces
│   │   ├── serviceImpl/      # Business logic and RAG implementation
│   │   ├── repository/       # JPA repositories
│   │   ├── model/            # Database entities
│   │   ├── bean/             # Request/response objects
│   │   └── security/         # JWT utilities and filter
│   └── src/main/resources/
│       ├── application.properties
│       ├── AIData.txt        # Tourism knowledge source
│       └── places.json
└── frontend/
    ├── MainPage.html         # Main website entry page
    ├── chatbot.js            # Chatbot client
    ├── chatbot.css
    └── ...                   # Tourism pages and assets
```

## Prerequisites

Install the following before running the project:

- [Java 17](https://www.oracle.com/java/technologies/javase/jdk17-archive-download.html)
- [MySQL](https://www.mysql.com/)
- [Ollama](https://ollama.com/)

Maven is included through the Maven Wrapper.

## Setup

### 1. Clone the repository

```bash
git clone https://github.com/Bhavana-36/kerala-tourism-rag-assistant.git
cd kerala-tourism-rag-assistant
```

### 2. Configure MySQL

Create a database named `tourism_db`:

```sql
CREATE DATABASE tourism_db;
```

Update the database credentials in
`backend/src/main/resources/application.properties`:

```properties
spring.datasource.url=jdbc:mysql://localhost:3306/tourism_db
spring.datasource.username=root
spring.datasource.password=YOUR_MYSQL_PASSWORD
```

Hibernate's `ddl-auto=update` setting creates or updates the required tables when
the backend starts.

### 3. Install and start Ollama

Pull the model used by the application:

```bash
ollama pull tinyllama
```

Start the Ollama server if it is not already running:

```bash
ollama serve
```

The backend expects Ollama at `http://localhost:11434`. The chat implementation
uses the `/api/generate` endpoint.

### 4. Run the backend

```bash
cd backend
./mvnw spring-boot:run
```

On Windows:

```powershell
cd backend
.\mvnw.cmd spring-boot:run
```

The Spring Boot API runs on `http://localhost:8080`.

### 5. Run the frontend

Open `frontend/MainPage.html` directly in a browser, or serve the frontend with a
small local HTTP server:

```bash
cd frontend
python -m http.server 5500
```

Then visit `http://localhost:5500/MainPage.html`.

## API Endpoints

| Method | Endpoint | Description |
| --- | --- | --- |
| `POST` | `/chat` | Send a message to the tourism assistant |
| `POST` | `/user` | Register a user |
| `POST` | `/login` | Authenticate a user |
| `GET` | `/users` | Retrieve registered users |
| `POST` | `/enquiry` | Submit a tourism enquiry |

Example chatbot request:

```bash
curl -X POST http://localhost:8080/chat \
  -H "Content-Type: application/json" \
  -d '{"message":"What are the top places to visit in Munnar?"}'
```

## Configuration

| Setting | Default |
| --- | --- |
| Backend port | `8080` |
| Frontend port when using Python | `5500` |
| MySQL database | `tourism_db` |
| Ollama URL | `http://localhost:11434` |
| Ollama model | `tinyllama` |

The frontend currently uses `http://localhost:8080` as its API base URL.

## RAG Flow

1. The backend loads `AIData.txt` when it starts.
2. Tourism content is split into destination-based sections.
3. The user's question is matched to the relevant section.
4. The question and relevant context are sent to Ollama.
5. The selected `tinyllama` model generates an answer based on the provided context.

## Troubleshooting

### AI server not running or error occurred

Make sure Ollama is running and the model is installed:

```bash
ollama serve
ollama pull tinyllama
```

### Database connection errors

- Confirm that MySQL is running.
- Confirm that `tourism_db` exists.
- Verify the username and password in `application.properties`.

### Frontend cannot reach the backend

- Confirm the Spring Boot backend is running on port `8080`.
- Do not change the chatbot API base URL unless the backend port also changes.
- Use a local HTTP server for the frontend instead of relying on cross-page file links.

## Author

Built by [Bhavana-36](https://github.com/Bhavana-36).
