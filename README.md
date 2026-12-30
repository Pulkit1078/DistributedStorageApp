# Distributed Storage App

Distributed Storage App is a backend application for organizing, storing, retrieving, and managing files. It uses Spring Boot for the REST API, PostgreSQL for relational metadata and ownership records, and the local filesystem for uploaded file contents.

The project separates file data from file metadata:

- PostgreSQL stores users, file names, sizes, MIME types, storage locations, timestamps, and ownership relationships.
- The local filesystem stores the uploaded file bytes.
- REST endpoints provide an HTTP interface for registration and file operations.
- Spring Data JPA manages database access and entity relationships.

This separation keeps PostgreSQL focused on structured application data and provides a foundation for replacing local file storage with an object store such as MinIO or S3 in the future.

## Features

### User management

- Register users with a unique username and email address.
- Validate registration fields, including required values and email format.
- Store passwords as BCrypt hashes rather than plain text.
- Look up users by ID.
- List registered users.
- Associate uploaded files with a user through a database relationship.

### File upload

- Accept files through HTTP multipart form requests.
- Reject empty uploads and files without a valid filename.
- Remove directory components from client-provided filenames.
- Generate a UUID-prefixed storage name for each uploaded file.
- Preserve the original filename separately from the internal storage name.
- Record the file size, MIME content type, storage path, owner, and creation timestamp.
- Clean up a stored file if database metadata persistence fails.

### File metadata

- List all file metadata.
- Retrieve metadata for a specific file.
- List all files belonging to a particular user.
- Link file metadata to a required user owner.
- Store creation timestamps with timezone-aware Java values.

### Download and deletion

- Download file contents through a REST endpoint.
- Preserve the original filename in the download response.
- Return an appropriate MIME content type when available.
- Delete the stored file and its PostgreSQL metadata together.
- Return `204 No Content` after successful deletion.
- Return `404 Not Found` for missing files or users.
- Return `400 Bad Request` for invalid input.

### Data and error handling

- Use JPA entities and repositories for persistence.
- Use centralized REST exception handling for missing users, missing file metadata, and invalid input.
- Keep database credentials out of source control by using an environment variable.
- Keep runtime file data outside the Git-tracked source tree.

## Technology

- Java 25
- Spring Boot 4.1.1
- Spring Web MVC
- Spring Data JPA / Hibernate
- PostgreSQL
- PostgreSQL JDBC Driver
- Bean Validation
- BCrypt password hashing
- Maven

## Database Schema

The PostgreSQL database contains user and file metadata records.

### `users`

| Column | Type | Constraints |
|---|---|---|
| `user_id` | `BIGINT` | Primary key, generated |
| `username` | `VARCHAR` | Not null, unique |
| `email` | `VARCHAR` | Not null, unique |
| `password` | `VARCHAR` | Not null |

### `file_metadata`

| Column | Type | Constraints |
|---|---|---|
| `file_id` | `BIGINT` | Primary key, generated |
| `original_file_name` | `VARCHAR` | Not null |
| `file_size` | `BIGINT` | File size in bytes |
| `file_type` | `VARCHAR` | MIME content type |
| `file_path` | `VARCHAR` | Local storage path |
| `created_at` | `TIMESTAMP WITH TIME ZONE` | Set during persistence |
| `owner_id` | `BIGINT` | Foreign key to `users.user_id`, not null |

### Relationship

```text
One user
    |
    +---- Many file_metadata records
```

Every file metadata record belongs to exactly one user. Existing file records must be assigned a valid owner before a non-null owner relationship is enforced.

## Setup

### Requirements

- Java 25 or newer
- PostgreSQL
- Maven or the included Maven Wrapper
- IntelliJ IDEA or another Java IDE

### Create the database

```sql
CREATE DATABASE storage;
```

The configured JDBC connection points to the `storage` database on local PostgreSQL.

### Configure the database password

Set `DB_PASSWORD` instead of storing the database password in `application.properties`.

Linux or macOS:

```bash
export DB_PASSWORD='your-postgres-password'
```

Windows PowerShell:

```powershell
$env:DB_PASSWORD="your-postgres-password"
```

The datasource configuration uses:

```properties
spring.application.name=DistributedSys
spring.datasource.url=jdbc:postgresql://localhost:5432/storage
spring.datasource.username=postgres
spring.datasource.password=${DB_PASSWORD}
spring.jpa.hibernate.ddl-auto=update
```

Do not commit the real database password.

### Run the application

Linux or macOS:

```bash
./mvnw test
./mvnw spring-boot:run
```

Windows:

```powershell
.\mvnw.cmd test
.\mvnw.cmd spring-boot:run
```

The application starts on port `8080`.

## API

| Method | Endpoint | Purpose |
|---|---|---|
| `POST` | `/api/users` | Register a user |
| `GET` | `/api/users` | List registered users |
| `GET` | `/api/users/{userId}/files` | List a user's file metadata |
| `POST` | `/api/files/upload?ownerId={userId}` | Upload a file |
| `GET` | `/api/files` | List file metadata |
| `GET` | `/api/files/{fileId}` | Get file metadata |
| `GET` | `/api/files/{fileId}/download` | Download file contents |
| `DELETE` | `/api/files/{fileId}` | Delete a file and its metadata |

### Register a user

```http
POST /api/users
Content-Type: application/json
```

```json
{
  "username": "alice",
  "email": "alice@example.com",
  "password": "choose-a-password"
}
```

The password is converted to a BCrypt hash before persistence. The password field is not exposed in the user response.

### Upload a file

```http
POST /api/files/upload?ownerId=1
Content-Type: multipart/form-data
```

Using `curl`:

```bash
curl -F "file=@/path/to/example.pdf" \
  "http://localhost:8080/api/files/upload?ownerId=1"
```

The response contains the generated file ID, original filename, size, content type, storage path, creation timestamp, and owner.

### Download a file

```http
GET /api/files/{fileId}/download
```

The response uses the original filename and the stored MIME content type when available.

### Delete a file

```http
DELETE /api/files/{fileId}
```

A successful response has HTTP status `204 No Content`.

### List a user's files

```http
GET /api/users/{userId}/files
```

This endpoint verifies that the user exists and returns all file metadata associated with that user.

## Storage Behavior

Uploaded files are stored under the `storage/` directory. Stored names use a UUID prefix to prevent files with the same original name from overwriting each other.

```text
<uuid>_<original-file-name>
```

The original filename and internal storage path are stored separately in PostgreSQL. The `storage/` directory is runtime data and is excluded from Git.

## Security Status

Passwords are validated and stored as BCrypt hashes. Registration fields are validated before persistence.

## Future Scope

- Login and Spring Security authentication
- JWT or session-based authentication
- Role-based authorization
- Verification that only an authenticated owner can read or modify a file
- Replacement of caller-provided `ownerId` values with authenticated identity
- File sharing and viewer/editor permissions
- Folder and directory support
- File versions
- Automated API and integration tests
- Database migrations instead of automatic schema updates
- Docker and Docker Compose
- MinIO or another S3-compatible object store
- Redis for caching or distributed coordination
- Swagger/OpenAPI documentation
- Multi-instance deployment
- Shared object storage and distributed consistency controls
