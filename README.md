## Notes App API

RESTful Spring Boot + MongoDB service for creating, updating, deleting, listing and analysing personal notes.

### Requirements
- Java 22
- Docker & Docker Compose (optional, for containerised run)
- MongoDB 7.x (local) or Docker

### Running locally
1. Start MongoDB (default URI `mongodb://localhost:27017/notes_app`).
2. From the project root run:
   ```
   ./gradlew bootRun
   ```
3. API becomes available at `http://localhost:8080`.

### Running with Docker
Build and start MongoDB + the API:
```
docker compose up --build
```

### Tests
```
./gradlew test
```

### API overview
- `POST /api/notes` – create note (title, text, optional tags).
- `GET /api/notes` – list summaries (title + created date) with optional `tags` filter, pagination (`page`, `size`), sorted newest first.
- `GET /api/notes/{id}` – fetch full note (includes text + tags).
- `PUT /api/notes/{id}` – update note content and tags.
- `DELETE /api/notes/{id}` – remove note.
- `GET /api/notes/{id}/stats` – word-occurrence stats for a note’s text, sorted by count desc.

Allowed tags: `BUSINESS`, `PERSONAL`, `IMPORTANT`. Requests missing title or text are rejected with `400`.

### Environment
- `SPRING_DATA_MONGODB_URI` – overrides Mongo connection string (used by Docker compose and Testcontainers).

