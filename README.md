# Let's Play API

Let's Play is an educational Spring Boot REST API under incremental development.
It currently exposes safe public User registration and token login, secured User
CRUD, public Product reads, authenticated Product creation, owner/admin Product
updates and Product deletion backed by MongoDB; an opt-in local HTTPS profile is
available.

## Current status

- Spring Boot 4.1.0 with a Java 21 compilation target.
- Maven Wrapper-based build; a global Maven installation is not required.
- A CI-verified 92-test suite on `main` covering application, MongoDB, DTO, error,
  password-encoding, registration, login, bearer authentication and secured User
  CRUD behavior.
- Gitea Actions workflow configured for pushes and pull requests.
- Environment-based MongoDB configuration with a local Docker Compose service.
- Public `POST /users` registration with fixed `user` role, encoded passwords,
  safe responses and RFC 9457 validation/duplicate errors.
- Public `POST /auth/login` returns a short-lived Bearer JWT when `JWT_SECRET` is
  configured; protected requests require a valid token.
- `GET /users` is admin-only. `GET /users/{id}` is available to that user or an
  admin; anonymous callers receive 401 and other authenticated users receive 403.
- `GET /products` and `GET /products/{id}` are public. Authenticated users and
  admins may create Products with `POST /products`; ownership comes from the
  bearer token.

This bootstrap is for local learning and verification, not production use.

## Prerequisites

- Git.
- A JDK compatible with the Java 21 target and Spring Boot 4.1.0.
- Docker Desktop using Linux containers.
- Windows PowerShell for the commands below.

The current local verification uses Java 26.0.1 and compiles with Java
`release 21`. Confirm the selected JDK before building:

```powershell
java -version
```

## Clone

```powershell
git clone https://platform.zone01.gr/git/mfoteino/lets-play.git
Set-Location lets-play
```

## Build and test

Start the pinned local MongoDB service and wait for its health check:

```powershell
docker compose up --detach --wait
```

Point this PowerShell session at a test database, then run the project-owned
Maven Wrapper:

```powershell
$env:MONGODB_URI = 'mongodb://localhost:27017/lets_play_test'
.\mvnw.cmd clean verify
```

A successful current build reports 92 tests with no failures or errors and ends
with `BUILD SUCCESS`. The suite includes a connection ping plus real repository
and registration behavior; the ping alone proves only connectivity. Generated
output is written under `target/` and is not committed.

Stop and remove the temporary container and network after testing:

```powershell
docker compose down
Remove-Item Env:MONGODB_URI
```

The downloaded image remains cached. This Compose service has no volume, so its
data is temporary and is removed with the container.

## Continuous integration

`.gitea/workflows/verify.yml` requests the repository's `ubuntu-22.04` runner,
checks out the commit, selects Temurin Java 21, restores Maven dependencies when
a matching cache exists, starts a `mongo:8.0.26` service and runs:

```sh
./mvnw clean verify
```

On the approved Windows development environment, the equivalent command is:

```powershell
.\mvnw.cmd clean verify
```

The workflow configuration alone is not proof of a passing run. The actual result
must be checked in Gitea Actions after each relevant push, pull request and merge.
A cache miss is normal: Maven downloads the dependencies and a successful job
saves them for a later run. The cache contains reusable Maven dependencies, not
`target/` build output, and `clean verify` still compiles, tests and packages the
current commit on every run. A `pom.xml` change produces a different cache key.
The CI job reaches MongoDB at the internal hostname `mongodb`; it does not mount
the runner's Docker control socket into the job.

## Run the packaged application

After a successful build, make sure the Compose MongoDB service is running, then
start the executable JAR:

```powershell
docker compose up --detach --wait
java -jar .\target\lets-play-0.0.1-SNAPSHOT.jar
```

Successful startup includes messages similar to:

```text
Tomcat started on port 8080 (http)
Started LetsPlayApplication
```

Stop the application with `Ctrl+C`, then run `docker compose down` when the local
database is no longer needed.

### Run the local HTTPS profile

P10.1 adds an opt-in `https` profile on port `8443`. It expects a PKCS#12
keystore path and password from the environment. Generate a disposable,
self-signed certificate outside the repository:

```powershell
$keystorePath = Join-Path $env:TEMP 'lets-play-https.p12'
keytool -genkeypair -alias lets-play -keyalg RSA -keysize 2048 -validity 1 `
    -storetype PKCS12 -keystore $keystorePath -storepass changeit `
    -keypass changeit -dname 'CN=localhost' -noprompt
```

Start MongoDB and the packaged application with the profile variables:

```powershell
$env:HTTPS_KEYSTORE_PATH = "file:$keystorePath"
$env:HTTPS_KEYSTORE_PASSWORD = 'changeit'
docker compose up --detach --wait
java -jar .\target\lets-play-0.0.1-SNAPSHOT.jar --spring.profiles.active=https
```

Call it with `curl.exe -k` because the disposable certificate is not a trusted
public certificate:

```powershell
curl.exe -k -i 'https://localhost:8443/products'
```

Never commit the generated `.p12` file or its password. This profile proves a
reproducible local TLS call; it is not a production certificate or deployment.

## Calling the application

With the packaged application running, submit a local test registration from a
second PowerShell window:

```powershell
$body = @{
    name = 'Ada Lovelace'
    email = 'ADA@example.com'
    password = 'local-test-password-42!'
} | ConvertTo-Json

$body | curl.exe -i -X POST 'http://localhost:8080/users' `
    -H 'Content-Type: application/json' `
    --data-binary '@-'
```

A successful request returns `201 Created`, a
`Location: /users/{generated-id}` header and JSON shaped like:

```json
{
  "id": "generated MongoDB id",
  "name": "Ada Lovelace",
  "email": "ada@example.com",
  "role": "user"
}
```

The public request contract has no role field, and the service always stores
`user`; registration cannot create an admin. A case-insensitive duplicate email
returns a safe `409 Conflict` Problem Detail. Invalid fields or malformed JSON
return safe `400 Bad Request` Problem Details. Responses contain neither the
submitted password nor its stored encoding.

To log in, configure a development-only secret of at least 32 UTF-8 bytes before
starting the application:

```powershell
$env:JWT_SECRET = 'replace-this-with-a-local-secret-of-at-least-32-bytes'
```

Then exchange the registered credentials for a token:

```powershell
$loginBody = @{
    email = 'ada@example.com'
    password = 'local-test-password-42!'
} | ConvertTo-Json

$loginBody | curl.exe -i -X POST 'http://localhost:8080/auth/login' `
    -H 'Content-Type: application/json' `
    --data-binary '@-'
```

The response contains `accessToken`, `tokenType: Bearer` and `expiresIn: 900`.
Treat the access token as sensitive: do not print or commit it. Invalid or
unknown credentials return the same generic `401 Unauthorized` Problem Detail.

Use the returned access token in the `Authorization` header for secured User
reads. An admin token may list users:

```powershell
$accessToken = '<paste-the-token-value-here>'
curl.exe -i 'http://localhost:8080/users' `
    -H "Authorization: Bearer $accessToken"
```

A normal user may call `GET /users/{their-id}` only for their own ID. An admin
may call that path for any ID; another authenticated user receives `403
Forbidden`. A missing ID returns `404 User not found` as an RFC 9457 Problem
Detail. Do not commit a real token or place one in shell history.

Users may replace their own writable fields with `PUT /users/{their-id}`; an
admin may update any User. The JSON body contains only `name` and `email`:

```powershell
$updateBody = @{ name = 'Ada Updated'; email = 'ada.updated@example.com' } | ConvertTo-Json
curl.exe -i -X PUT 'http://localhost:8080/users/<user-id>' `
    -H "Authorization: Bearer $accessToken" `
    -H 'Content-Type: application/json' `
    --data-binary $updateBody
```

Email comparisons are case-insensitive and duplicate email updates return `409`.
The update cannot change the stored role or password hash.

Users may delete themselves, and admins may delete any User, with `DELETE /users/{id}`.
The response is `204 No Content` only when the User owns no
Products. A User with owned Products receives `409 User deletion conflict`; the
User and Products remain unchanged. This policy prevents silent cascading data
loss and orphaned ownership records.

Product reads are public:

```powershell
curl.exe -i 'http://localhost:8080/products'
curl.exe -i 'http://localhost:8080/products/<product-id>'
```

Missing Products return `404 Product not found` as an RFC 9457 Problem Detail.

Authenticated Product creation requires the bearer token returned by login:

```powershell
$productBody = @{ name = 'Board Game'; description = 'A cooperative game'; price = 20.0 } | ConvertTo-Json
curl.exe -i -X POST 'http://localhost:8080/products' `
    -H "Authorization: Bearer $accessToken" `
    -H 'Content-Type: application/json' `
    --data-binary $productBody
```

The server sets `userId` from the JWT subject; a client cannot choose another
owner. Anonymous creation returns `401`, and invalid Product fields return `400`.

The Product owner or an admin can fully replace the writable Product fields:

```powershell
$updateBody = @{ name = 'Updated Game'; description = 'Updated description'; price = 25.0 } | ConvertTo-Json
curl.exe -i -X PUT 'http://localhost:8080/products/<product-id>' `
    -H "Authorization: Bearer $accessToken" `
    -H 'Content-Type: application/json' `
    --data-binary $updateBody
```

The stored owner remains unchanged. Non-owners receive `403`, missing Products
return `404`, and invalid fields return `400`.

The Product owner or an admin can delete a Product:

```powershell
curl.exe -i -X DELETE 'http://localhost:8080/products/<product-id>' `
    -H "Authorization: Bearer $accessToken"
```

Successful deletion returns `204 No Content`; it does not delete Users or other
Products. Non-owners receive `403`, and missing Products return `404` for admins.

This endpoint uses development HTTP by default. The opt-in HTTPS profile is
documented above; neither mode is a production deployment design.

## Configuration and security

Spring reads the MongoDB connection from `MONGODB_URI`. If it is absent, local
development defaults to `mongodb://localhost:27017/lets_play`. For example:

```powershell
$env:MONGODB_URI = 'mongodb://localhost:27017/lets_play'
```

The application binds to `127.0.0.1` by default so a local run is not exposed on
the network. Set `SERVER_ADDRESS` explicitly when a container or deployment
needs another interface, for example `$env:SERVER_ADDRESS = '0.0.0.0'`.
The committed local and CI MongoDB instances are disposable development/test
services without authentication; CI exposes MongoDB only on the job's internal
container network. Never commit a real MongoDB URI containing credentials.
`JWT_SECRET` is the environment-only signing secret for the login/token feature;
use a different secret outside local testing and never commit it. If it is
absent, public registration and Product reads remain available, but protected
routes deny access rather than running without a security filter.
Unexpected server errors do not include messages, stack traces or exception
class names in the default HTTP error response. These fail-safe settings are
declared explicitly in `application.properties` and covered by a configuration
test; they do not replace server-side diagnostics and monitoring.

## Project documentation

- [Project specification](docs/PROJECT_SPEC.md)
- [Execution plan](PLAN.md)
- [Study guide](docs/STUDY_GUIDE.md)
- [Learning log](docs/LEARNING_LOG.md)
- [Audit preparation](docs/AUDIT_PREP.md)
- [Working agreement](AGENTS.md)
