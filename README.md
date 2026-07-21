# Let's Play API

Educational Spring Boot REST API with MongoDB, User/Product CRUD, JWT
authentication, authorization, validation, and an optional local HTTPS profile.

## Prerequisites

- Git
- Java 21+ (the project compiles for Java 21)
- Docker Desktop using Linux containers (recommended for MongoDB; native MongoDB is also supported)
- Windows PowerShell for the commands below

## Quick start (Windows)

Clone the repository and start MongoDB:

```powershell
git clone https://platform.zone01.gr/git/mfoteino/lets-play.git
Set-Location lets-play
docker compose up --detach --wait
```

Run the full 92-test verification. Do **not** set `JWT_SECRET` for this step;
the suite includes a test for the secretless, fail-closed security mode.

```powershell
$env:MONGODB_URI = 'mongodb://localhost:27017/lets_play'
Remove-Item Env:JWT_SECRET -ErrorAction SilentlyContinue
.\mvnw.cmd clean verify
```

After `BUILD SUCCESS`, start the packaged application. Set `JWT_SECRET` only if
you want login and protected endpoints:

```powershell
$env:JWT_SECRET = 'local-secret-at-least-32-characters-long'
java -jar .\target\lets-play-0.0.1-SNAPSHOT.jar
```

In another PowerShell window:

```powershell
curl.exe -i http://localhost:8080/products
```

Expected result: `HTTP 200` with a JSON array (initially `[]`). The server binds
to `127.0.0.1` by default.

## Alternative: native MongoDB on Windows

Docker Compose is the recommended local setup, but the application only requires
a reachable MongoDB instance. You can install MongoDB Community Server 8.0 as a
Windows service and install `mongosh` if it is not included. Follow the
[official MongoDB Windows guide](https://www.mongodb.com/docs/v8.0/tutorial/install-mongodb-on-windows/).

Do not run native MongoDB and the Compose service on the same port:

```powershell
docker compose down
Start-Service MongoDB
Get-Service MongoDB
```

Use a separate database for verification, then follow the application startup
steps above with `MONGODB_URI` set to `mongodb://localhost:27017/lets_play`:

```powershell
$env:MONGODB_URI = 'mongodb://localhost:27017/lets_play_test'
Remove-Item Env:JWT_SECRET -ErrorAction SilentlyContinue
.\mvnw.cmd clean verify
```

Stop the native service when finished:

```powershell
Stop-Service MongoDB
```

## Main endpoints

| Method | Path | Access |
|---|---|---|
| `POST` | `/users` | Public registration; role is always `user` |
| `POST` | `/auth/login` | Public when `JWT_SECRET` is configured |
| `GET` | `/products`, `/products/{id}` | Public |
| `POST` | `/products` | Authenticated user/admin |
| `GET` | `/users`, `/users/{id}` | Admin, or the user reading their own record |
| `PUT`/`DELETE` | `/users/{id}` | Admin, or the user operating on their own record |
| `PUT`/`DELETE` | `/products/{id}` | Admin or Product owner |

Login returns a short-lived Bearer token. Send it as:

```powershell
curl.exe -i http://localhost:8080/users `
  -H "Authorization: Bearer $accessToken"
```

Without `JWT_SECRET`, public registration and Product reads remain available;
protected routes fail closed.

## Configuration

- `MONGODB_URI` — MongoDB connection string; defaults to local MongoDB.
- `JWT_SECRET` — signing secret of at least 32 UTF-8 bytes; never commit it.
- `SERVER_ADDRESS` — bind address; defaults to `127.0.0.1`.
- `HTTPS_KEYSTORE_PATH`, `HTTPS_KEYSTORE_PASSWORD` — required by the optional
  `https` profile.

For local HTTPS, provide a disposable PKCS#12 keystore and start with:

```powershell
java -jar .\target\lets-play-0.0.1-SNAPSHOT.jar --spring.profiles.active=https
```

The HTTPS profile listens on port `8443`; local self-signed certificates are
for testing only.

## Stop local services

Stop the application with `Ctrl+C`, then remove the disposable Compose MongoDB
service:

```powershell
docker compose down
Remove-Item Env:MONGODB_URI -ErrorAction SilentlyContinue
Remove-Item Env:JWT_SECRET -ErrorAction SilentlyContinue
```

More audit evidence and study notes are in [`docs/AUDIT_PREP.md`](docs/AUDIT_PREP.md),
[`docs/STUDY_GUIDE.md`](docs/STUDY_GUIDE.md), and [`PLAN.md`](PLAN.md).
