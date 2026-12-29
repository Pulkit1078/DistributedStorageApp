# Distributed Storage App

A learning project for building a file-storage backend with Spring Boot, PostgreSQL, and local filesystem storage. PostgreSQL stores file metadata; uploaded file contents are stored under the local `storage/` directory.

## Features

- Register users with username, email, and a BCrypt-hashed password.
- Upload files and associate their metadata with a user.
- Store file contents locally and metadata in PostgreSQL.
- List file metadata, download files, and delete files.
- List metadata belonging to a user.
- Validate user registration and reject invalid or empty uploads.

## Technology

- Java 25
- Spring Boot 4.1.1
- Spring Web MVC
- Spring Data JPA / Hibernate
- PostgreSQL
- Bean Validation
- BCrypt password hashing
- Maven

## Setup

### Requirements

- Java 25 or newer
- PostgreSQL
- A PostgreSQL database named `storage`

Create the database if needed:

```sql
CREATE DATABASE storage;
```

The application is configured for PostgreSQL at `localhost:5432` with username `postgres`. Set the database password in the `DB_PASSWORD` environment variable.

Linux/macOS:

```bash
export DB_PASSWORD='your-postgres-password'
./mvnw test
./mvnw spring-boot:run
```

The server starts on port `8080`. Uploaded files are saved under `storage/`, relative to the application's working directory. This directory is excluded from Git.

Hibernate uses `ddl-auto=update` for development. When upgrading a database containing older file records, ensure every record has a valid owner before applying the required `owner_id` constraint.

## API

| Method | Endpoint | Purpose |
|---|---|---|
| `POST` | `/api/users` | Register a user |
| `GET` | `/api/users` | List users |
| `GET` | `/api/users/{userId}/files` | List a user's file metadata |
| `POST` | `/api/files/upload?ownerId={userId}` | Upload a file |
| `GET` | `/api/files` | List all file metadata |
| `GET` | `/api/files/{fileId}` | Get file metadata |
| `GET` | `/api/files/{fileId}/download` | Download file contents |
| `DELETE` | `/api/files/{fileId}` | Delete the file and its metadata |

### Register a user

Send JSON to `POST /api/users`:

```json
{
  "username": "alice",
  "email": "alice@example.com",
  "password": "choose-a-password"
}
```

The application hashes the password before saving it.

### Upload a file

Send a multipart request with a `file` part and an existing user ID:

```bash
curl -F "file=@/path/to/example.pdf" \
  "http://localhost:8080/api/files/upload?ownerId=1"
```

## Security status

**Authentication and authorization are not implemented yet.** Passwords are hashed, but there is no login endpoint or Spring Security protection. The `ownerId` is currently supplied by the caller, and file endpoints are not restricted by authenticated ownership. This is a learning-stage project and is not ready for production use.

## Planned work

- Login and Spring Security authentication/authorization
- Enforce file ownership on file operations
- Automated API tests
- Folders and file sharing
- Object storage such as MinIO or S3