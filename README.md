# Campus Connect backend

Java 17 Spring Boot REST API for the Campus Connect React application. The React frontend is maintained in a separate repository.

## Requirements

Install JDK 17 or later and MySQL 8. The first Maven build downloads its dependencies.

## Configure MySQL

Create the database once using MySQL Workbench or the MySQL command line:

```sql
CREATE DATABASE IF NOT EXISTS campus_connect CHARACTER SET utf8mb4;
```

From PowerShell, configure the MySQL application username and password in the backend terminal. Do not commit database credentials.

```powershell
$env:DB_USERNAME = "root"
$env:DB_PASSWORD = [System.Net.NetworkCredential]::new("", (Read-Host "MySQL password" -AsSecureString)).Password
```

Set `DB_URL` if MySQL or the database uses a different address. Its default is `jdbc:mysql://localhost:3306/campus_connect`. Hibernate updates the existing application tables on startup.

## Run

```powershell
.\mvnw.cmd spring-boot:run
```

The API listens on port 9193 by default. Set `SERVER_PORT` to change it. Set `API_TARGET` in the separate frontend project to the backend address if you change the default. The React development server forwards `/api` requests to Spring Boot.

## API

Authentication uses an HTTP session cookie. Registration and login are public. Dashboard and content endpoints require a session.

| Method | Endpoint | Purpose |
| --- | --- | --- |
| `POST` | `/api/auth/register` | Register |
| `POST` | `/api/auth/login` | Sign in |
| `POST` | `/api/auth/logout` | Sign out |
| `GET` | `/api/dashboard` | Read dashboard |
| `GET`, `POST` | `/api/messages` | Read and send messages |
| `POST`, `DELETE` | `/api/posts` | Create and delete posts |
| `POST`, `DELETE` | `/api/notes` | Add and remove note records |
| `POST` | `/api/events` | Add a campus event |

Study notes accept a PDF upload as multipart form data, up to 10 MB. Files are stored under `uploads/notes` by default. Set `NOTES_STORAGE_DIR` to choose a persistent storage directory. Signed-in users can download a note with `GET /api/notes/{id}/file`.

Student chat is a shared campus group chat. Messages support text, JPEG, PNG, GIF, WebP, MP4, WebM and PDF attachments up to 25 MB. Files are stored under `uploads/chat` by default. Set `CHAT_STORAGE_DIR` to choose another storage directory. Signed-in students can view shared images and videos or download shared PDFs.

Passwords for new accounts are hashed. Existing accounts using the original plaintext password column are upgraded on successful login.

## Build

```powershell
.\mvnw.cmd package
```
