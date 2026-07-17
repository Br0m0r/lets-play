# Let's Play — Progressive Study Guide

This is a just-in-time syllabus. Expand a module shortly before using it, then
update its status after real implementation and explanation. Do not generate a
large generic textbook unrelated to the repository.

## Status meanings

| Status | Meaning |
|---|---|
| `NOT STARTED` | Not yet assessed or studied here |
| `STUDY NEXT` | Required before the active implementation increment |
| `INTRODUCED` | Explained and recognized in a small example |
| `PRACTISED` | Used and tested in this project |
| `AUDIT READY` | Student can explain it and point to verified evidence |

## Curriculum map

| ID | Module | First needed | Status |
|---|---|---|---|
| S-01 | Java project essentials and Maven | P0/P1 | INTRODUCED |
| S-02 | HTTP, JSON and REST semantics | P0/P4 | INTRODUCED |
| S-03 | Spring Boot, beans and dependency injection | P0/P1 | INTRODUCED |
| S-04 | Spring MVC controllers and serialization | P4 | PRACTISED |
| S-05 | MongoDB and Spring Data MongoDB | P3 | PRACTISED |
| S-06 | DTOs, mapping and Bean Validation | P4 | PRACTISED |
| S-07 | Exceptions and global HTTP error handling | P4 | PRACTISED |
| S-08 | Passwords, authentication and tokens | P5/P6 | STUDY NEXT |
| S-09 | Roles, authorities and ownership authorization | P6/P7 | PRACTISED |
| S-10 | JUnit, Mockito, MockMvc and integration tests | P1 onward | PRACTISED |
| S-11 | Git branches, commits, PRs and Gitea Actions | P0/P2 | PRACTISED |
| S-12 | HTTPS, TLS, certificates and secret handling | P10 | NOT STARTED |

## Required shape of every expanded module

When a module becomes `STUDY NEXT`, add:

1. Plain-language explanation.
2. Why this phase needs it.
3. A small example connected to actual or imminent project code.
4. A useful Go comparison, only if it clarifies the idea.
5. Common mistakes and security implications.
6. Commands or annotations introduced.
7. Links to official documentation.
8. Two or three check questions.
9. A short “show me in this repository” task.

## S-01 — Java project essentials and Maven

Study: packages and imports; classes/interfaces; constructors and access control;
collections/generics; enums; `Optional`; exceptions; annotations; records if used;
Maven `pom.xml`, dependencies, plugins, wrapper and lifecycle; `test`, `package`,
`verify`, `spring-boot:run`.

Readiness check: explain how `pom.xml` differs from and overlaps with `go.mod`, and
run the wrapper commands without relying on a globally installed Maven version.

### P1.1 study notes

- **Plain language:** Maven reads `pom.xml` to learn the project coordinates,
  Java target, dependencies and build plugins. `mvnw`/`mvnw.cmd` are project-owned
  launchers that obtain the Maven version named in
  `.mvn/wrapper/maven-wrapper.properties`; a global Maven install is unnecessary.
- **Why now:** P1.1 needs a reproducible build before application behavior grows.
- **Repository example:** `pom.xml` targets Java 21 and obtains the Spring Web MVC
  and test starters through the Spring Boot 4.1.0 parent. On Windows,
  `.\mvnw.cmd clean verify` cleans generated output, compiles, runs available tests
  and packages the executable JAR.
- **Go comparison:** `pom.xml` overlaps with `go.mod` in declaring module identity
  and dependencies, but it also configures build plugins and lifecycle behavior.
  The Maven Wrapper is closer to a project-pinned build-tool launcher; `go.mod`
  does not itself bundle the Go command.
- **Common mistakes/security:** relying on an undocumented global Maven version
  makes local and CI results drift; committing `target/` adds generated binaries;
  adding dependencies without purpose increases maintenance and attack surface.
- **Introduced:** `pom.xml`, Maven coordinates, dependency scopes, `clean`,
  `verify`, the Maven Wrapper and Java `release 21` compilation.
- **Official references:** [Maven POM](https://maven.apache.org/pom.html),
  [Maven lifecycle](https://maven.apache.org/guides/introduction/introduction-to-the-lifecycle.html),
  [Maven Wrapper](https://maven.apache.org/wrapper/).
- **Check questions:** What information belongs in `pom.xml` rather than Java
  source? Why does CI use the wrapper instead of a global `mvn` command?
- **Show me:** point to the Java target, web dependency and wrapper Maven version,
  then run `.\mvnw.cmd clean verify`.

## S-02 — HTTP, JSON and REST semantics

Study: request/response, headers and bodies; JSON; resource paths; GET/POST/PUT/
PATCH/DELETE; path variables and query parameters; idempotency; 200/201/204/400/
401/403/404/409/500; especially authentication (401) versus permission (403).

Readiness check: design one create, read, update and delete contract with expected
success and failure statuses.

## S-03 — Spring Boot and dependency injection

Study: `@SpringBootApplication`; starters; auto-configuration; application context;
beans; component scanning; inversion of control; constructor injection; roles of
controller/service/repository/configuration packages; appropriate `@Autowired` use.

Readiness check: explain why a service receives a repository rather than calling
`new UserRepository(...)`.

### P1.1 study notes

- **Plain language:** `main` calls `SpringApplication.run(...)` to create the
  application context. `@SpringBootApplication` marks the configuration root and
  enables Boot auto-configuration and component scanning from its package down.
- **Why now:** P1.1 needs the smallest executable application before controllers,
  services or repositories are introduced.
- **Repository example:** `LetsPlayApplication` is in
  `com.mfoteino.letsplay`, so future application components placed below that
  package can be discovered. The web starter lets Boot auto-configure embedded
  Tomcat and Spring MVC; the verified startup used port 8080.
- **Go comparison:** `SpringApplication.run` constructs and wires an application
  container. In a Go program, `main` would usually create dependencies explicitly
  and pass them to constructors; Spring manages that object graph as beans.
- **Common mistakes/security:** placing the entry point below application
  packages can prevent component scanning; treating `@SpringBootApplication` as
  magic hides which starter triggered an auto-configuration; field injection
  obscures required dependencies and complicates tests.
- **Introduced:** `@SpringBootApplication`, `SpringApplication.run`, application
  context, component scanning, auto-configuration and an embedded web server.
- **Official references:** [Spring Boot application](https://docs.spring.io/spring-boot/tutorial/first-application/index.html),
  [structuring code](https://docs.spring.io/spring-boot/reference/using/structuring-your-code.html),
  [beans and dependency injection](https://docs.spring.io/spring-boot/reference/using/spring-beans-and-dependency-injection.html).
- **Check questions:** Which call actually starts the application? From which
  package does component scanning begin here?
- **Show me:** trace `main` into `SpringApplication.run`, then locate the log lines
  proving the application context and Tomcat started.

## S-04 — Spring MVC

Study: `@RestController`, `@RequestMapping`, mapping annotations, `@RequestBody`,
`@PathVariable`, `@RequestParam`, `@Valid`, `ResponseEntity`, JSON serialization
and controller responsibility boundaries.

Readiness check: trace an HTTP request from JSON input to DTO to service and back.

### P8.1 study notes

- **Read boundary:** `UserController` maps `GET /users` and `GET /users/{id}`;
  `UserService` performs repository lookups and maps documents to `UserResponse`.
  The controller does not expose `UserDocument` or its password field.
- **Authorization:** `@PreAuthorize` checks the role or JWT subject before the
  service runs. Listing requires `admin`; a single-user read allows the matching
  subject or `admin`. A valid but disallowed caller receives 403, while an absent
  or invalid token receives 401.
- **Expected missing data:** `UserNotFoundException` is translated by
  `@RestControllerAdvice` into a stable 404 RFC 9457 Problem Detail. This is
  different from authorization: a non-owner is rejected before lookup and does
  not learn whether another user's record exists.
- **Boundary:** P8.1 adds reads only. User updates and deletion, including the
  open D-08 product-ownership consequence, remain later increments.

### P8.2 study notes

- **Full replacement:** `PUT /users/{id}` accepts the complete writable User
  shape (`name` and `email`). The update DTO intentionally has no role or
  password field, so a client cannot elevate itself or overwrite credentials.
- **Safe uniqueness:** email input is normalized with `Locale.ROOT` before the
  duplicate check and save. The MongoDB unique index remains the final race-safe
  constraint; both early and save-time conflicts become the same 409 response.
- **Authorization before mutation:** `@PreAuthorize` runs before `UserService`
  loads or changes the record. A different authenticated user therefore receives
  403 without learning whether the target exists.
- **Boundary:** P8.2 does not implement deletion. D-08 still controls the
  consequences for owned Products when a User is deleted.

### P8.3 study notes

- **D-08 decision:** a User with owned Products cannot be deleted. The API
  returns 409 and leaves both collections unchanged; a User without Products
  can be deleted with 204. This avoids silent cascade deletion and orphaned
  ownership references.
- **Repository existence query:** `existsByOwnerId` asks MongoDB only whether an
  owned Product exists. It avoids loading or deleting Product documents and is a
  derived Spring Data query rather than a raw client-built query.
- **Deletion ordering:** the service verifies the User exists, checks ownership,
  then deletes the User. Authorization runs before this service method, so a
  non-owner receives 403 without learning deletion details.
- **Boundary:** Product CRUD and Product write authorization remain P9 work.

### P9.1 study notes

- **Public read boundary:** `ProductController` exposes `GET /products` and
  `GET /products/{id}` without a bearer token because Product reads are public
  by D-05. Product writes will use authentication and ownership later.
- **Response mapping:** `ProductService` maps `ProductDocument` instances to
  `ProductResponse`; the persistence type is never returned directly.
- **Missing resource:** `ProductNotFoundException` becomes a stable 404 Problem
  Detail through the shared controller advice, just like missing Users.
- **Transition lesson:** the old test-only `/products` probe was removed once the
  production controller existed, preventing duplicate Spring MVC mappings while
  retaining the anonymous-access assertion against the real endpoint.

### P9.2 study notes

- **Ownership trust boundary:** `ProductCreateRequest` contains only client-
  writable fields. `ProductController` receives the authenticated principal and
  passes `authentication.name` (the JWT `sub`) to `ProductService`; request JSON
  cannot select `userId`.
- **Create contract:** a successful `POST /products` returns `201 Created` and a
  `Location` header for the generated Product ID. The service owns persistence
  construction and maps the saved document back to `ProductResponse`.
- **Role rule:** `@PreAuthorize("hasAnyRole('user', 'admin')")` permits both
  approved roles while the security filter returns `401` before method security
  for anonymous requests. Bean Validation returns a safe `400` before saving an
  invalid request.
- **Evidence boundary:** P9.2 tests prove creation and ownership locally;
  update/delete and CI evidence remain later gates.

### P9.3 study notes

- **Authorization before mutation:** `ProductAuthorizationService.isOwner` checks
  the stored owner in a `@PreAuthorize` expression. A non-owner is rejected
  before `ProductService.update` changes or saves the document.
- **Admin bypass:** the `hasRole('admin')` branch allows an admin to update any
  existing Product; the service still preserves the stored owner because the
  update DTO contains only name, description and price.
- **Full replacement:** `PUT` requires every writable field through the existing
  `ProductUpdateRequest` constraints. Invalid input is rejected at the MVC
  boundary, and missing Products are translated to the shared 404 Problem Detail.
- **Boundary:** P9.3 does not implement Product deletion; its owner/admin rule
  and no-mutation behavior remain to be applied and tested in P9.4.

### P9.4 study notes

- **Deletion authorization:** Product deletion reuses the same pre-mutation owner
  check as update. Admins bypass ownership; other authenticated users receive
  `403` and the Product remains.
- **No cascade:** `ProductService.delete` deletes only the identified Product.
  It does not load or remove Users or any other Product, so the operation cannot
  create the User-deletion/orphaning problem covered by D-08.
- **HTTP contract:** successful deletion returns `204 No Content`; an admin
  deleting a missing Product receives the shared 404 Problem Detail. A user
  attempting a missing ID receives 403 because the authorization check does not
  disclose resource existence.
- **Boundary:** P9.4 completes Product CRUD; HTTPS and final hardening remain P10.

## S-05 — MongoDB and Spring Data MongoDB

Study: databases, collections, documents, BSON and `_id`; references versus
embedding; indexes and unique indexes; `@Document`, `@Id`, `@Field`;
`MongoRepository`; derived queries; connection configuration; safe query building;
reproducible persistence testing.

Readiness check: explain how a repository interface gains CRUD behavior without a
handwritten implementation.

### P3.1 study notes

- **Plain language:** MongoDB stores BSON documents in collections. Spring Data
  MongoDB supplies a Java driver and higher-level tools such as `MongoTemplate`.
  P3.1 establishes the connection only; domain documents and repositories come
  in later P3 increments.
- **Configuration:** `application.properties` reads `MONGODB_URI` and falls back
  to a localhost development URI. The environment variable lets the same JAR use
  `localhost` locally and the service hostname `mongodb` in CI without committing
  machine-specific settings or credentials.
- **Reproducibility:** local development and CI both use the pinned
  `mongo:8.0.26` image. Compose binds the local port to loopback only and stores no
  persistent volume. CI creates a runner-managed service container on the job's
  internal network.
- **Integration test:** `MongoConnectionIntegrationTests` receives a
  `MongoTemplate` through constructor injection and sends `{ ping: 1 }`. An
  `ok: 1.0` response proves Spring configuration, the driver and a real database
  connection work together. It does not prove CRUD, indexes or safe query paths.
- **`@Autowired`:** the annotation asks Spring's test support to supply the
  constructor argument. The dependency is final and explicit; this is constructor
  injection, not mutable field injection.
- **Socket safety:** Docker's socket is an administration interface, not a normal
  database connection. Mounting it would let workflow code ask the runner's Docker
  engine to create powerful containers or mount host paths. A service container
  gives the job only network access to MongoDB while the runner retains Docker
  control.
- **Check answers:** the MongoDB image is infrastructure and is not packaged in
  the application JAR; ping proves a live connection but not CRUD; avoiding a
  Docker-socket mount limits the job to the database network interface.
- **Show me:** trace `MONGODB_URI` into `spring.mongodb.uri`, then trace the injected
  `MongoTemplate` to the literal ping command and its assertion.

### P3.2 study notes

- **Persistence documents:** `UserDocument` and `ProductDocument` describe the
  BSON shape Spring Data uses for MongoDB. They are not HTTP request/response DTOs,
  services or repositories, and declaring them does not insert any data.
- **`@Document`:** fixes the collection names as `users` and `products` instead of
  relying on a name derived from the Java class. The mapping test asks
  `MongoTemplate` for each resolved collection name.
- **`@Id`:** maps the Java `id` property to MongoDB's `_id` key. The annotation
  identifies the field; it does not by itself validate an ID or save a document.
- **Meaningful `@Field`:** Java uses `passwordHash` to communicate that persistence
  must receive encoded data while MongoDB retains the exercise key `password`.
  Product uses `ownerId` to express ownership while MongoDB retains `userId`.
  Fields whose Java and MongoDB names already match are not decorated needlessly.
- **Evidence boundary:** `MongoDocumentMappingTests` uses Spring Data's real mapping
  converter to inspect BSON keys without saving records. The existing ping test
  separately proves real connectivity. Repository saves, reads, indexes and
  uniqueness behavior remain P3.3.
- **Security boundary:** a Java name such as `passwordHash` communicates intent but
  does not encode a supplied value. P5 must encode before persistence, and later
  response DTOs must structurally exclude both plaintext and encoded passwords.
- **Check questions:** Does `@Document` insert anything? Which MongoDB key receives
  `passwordHash`? Does that Java field name guarantee the value is encoded?
- **Show me:** point from each class annotation to its asserted collection name,
  then point from `@Id`/`@Field` to the corresponding `_id`, `password` and
  `userId` mapping assertions.

### P3.3 study notes

- **Repository proxy:** `UserRepository` and `ProductRepository` are interfaces.
  Spring Data creates runtime implementations that supply inherited CRUD methods
  from `MongoRepository`; there is no handwritten query implementation to keep in
  sync with those standard operations.
- **Derived queries:** Spring parses `findByEmail`, `existsByEmail` and
  `findAllByOwnerId` into constrained queries using Java property names and the
  document mapping metadata. Arguments are bound as values rather than accepted as
  client-built BSON query documents.
- **Injection evidence:** the repository test passes `{\"$ne\": null}` as an
  email argument. It is treated as an ordinary string and matches nothing; it does
  not become MongoDB's `$ne` operator.
- **Unique index:** `@Indexed(unique = true)` describes an exact unique index on
  email. Because automatic index creation is disabled by default, the project
  explicitly enables `spring.data.mongodb.auto-index-creation`. The test verifies
  the named index exists and that MongoDB rejects a second identical email.
- **Race condition:** `existsByEmail` can improve an application response, but two
  concurrent requests could both observe false before either saves. The database
  index evaluates each write and is the final constraint that prevents both from
  succeeding.
- **Normalization boundary:** the exact index is case-sensitive, so differently
  cased strings are distinct. P5 must normalize email before checking and saving;
  P3.3 does not silently invent that service behavior.
- **Test isolation:** repository tests delete Product and User records before and
  after each test. Compose has no persistent volume, so local/CI databases are
  disposable as an additional isolation boundary.
- **Check answers:** the student recognized the unique index as the final database
  constraint, correctly rejected raw-query string construction and correctly
  expected case variants to remain distinct. The check-then-write race and derived
  parameter binding were clarified.
- **Show me:** trace a repository method name to its document property, then point
  to the duplicate-email exception assertion and the operator-like string test.

## S-06 — DTOs, mapping and validation

Study: persistence document versus request/response/auth DTO; mapping; immutable
responses; `@NotBlank`, `@NotNull`, `@Size`, `@Email`, `@Positive`, `@Valid`;
normalization; why role and `userId` cannot be trusted from a public body.

Readiness check: show structurally why a response DTO cannot leak a password hash.

### P4.1 study notes

- **DTO boundary:** a data transfer object defines data accepted from or returned
  through HTTP. It is separate from a MongoDB document so persistence changes do
  not silently become public API changes. `UserResponse` has no password field,
  so its JSON serializer has no password value available to expose.
- **Java records:** the request and response DTOs are records: concise immutable
  data carriers whose declared components become constructor parameters and
  accessors. They fit fixed API messages and avoid mutable DTO boilerplate.
- **Trust boundary:** `UserCreateRequest` omits `role`; Product write requests omit
  `userId`/`ownerId`. Those values represent authority and must later come from
  application policy or the authenticated identity, not untrusted JSON.
- **Bean Validation:** `@NotBlank` rejects null, empty and whitespace-only text;
  `@Size` sets length bounds; `@Email` checks email shape; `@NotNull` requires a
  value; and `@Positive` rejects zero and negative prices. Validation describes
  acceptable input but does not normalize email or encode passwords.
- **PUT semantics:** the approved API uses PUT as full replacement of the fields a
  client is allowed to edit. Therefore all writable fields remain required on an
  update DTO; omitting one is invalid instead of silently retaining its old value.
- **Response serialization:** the Jackson test serializes real response records.
  It proves the User response JSON lacks password data and Product exposes the
  public `userId` name rather than the persistence-only Java name `ownerId`.
- **Security boundary:** no controller, mapper or persistence write was added.
  P5 must normalize email and encode the registration password before constructing
  a `UserDocument`.
- **Official references:** [Spring MVC validation](https://docs.spring.io/spring-framework/reference/web/webmvc/mvc-controller/ann-validation.html),
  [Jakarta Validation constraints](https://jakarta.ee/specifications/bean-validation/),
  [Java records](https://docs.oracle.com/en/java/javase/21/language/records.html).
- **Check answers:** returning `UserDocument` risks serializing `passwordHash`;
  public clients cannot choose roles or ownership; a PUT missing email is a 400
  validation failure once the controller is introduced.
- **Show me:** compare `UserDocument` with `UserResponse`, then point to the
  serialization assertion and to the request records where role and ownership are
  structurally absent.

### P4.2 study notes

- **Explicit response mapping:** `UserResponseMapper` and
  `ProductResponseMapper` are pure document-to-response functions. Every copied
  field is visible in one place. User password data has no destination, while
  Product's internal `ownerId` deliberately becomes public `userId`.
- **Why static mappers:** these functions have no dependencies or state, so making
  them Spring beans would add container wiring without useful behavior. They are
  final utility classes and reject a null document as a programming error.
- **One-way security boundary:** P4.2 does not map `UserCreateRequest` into
  `UserDocument`. P5 must introduce that direction only together with email
  normalization and password encoding.
- **Problem Details:** `ApiExceptionHandler` is a global
  `@RestControllerAdvice` based on Spring's `ResponseEntityExceptionHandler`.
  Invalid fields and malformed JSON both produce RFC 9457
  `application/problem+json` responses with status, title, safe detail and path.
  Validation responses additionally contain a deterministic field-error map.
- **Expected versus unexpected errors:** the handler customizes known client
  failures. It does not catch every `Exception`, because hiding a programming bug
  behind a client 4XX would make diagnosis and status semantics incorrect.
- **MockMvc:** the test sends JSON through Spring's dispatcher, Jackson converter,
  Bean Validation and production advice without opening a network port. Its
  nested controller exists only in test output and is absent from the packaged
  application.
- **Logging discovery:** the first successful DEBUG run revealed that Spring's
  resolved validation exception included the rejected password and the record's
  generated `toString()` included every component. The request record now renders
  only a redacted marker, the verbose resolver log is fixed at INFO, and an output
  capture test proves a password sentinel is absent even with MVC DEBUG enabled.
- **Official references:** [Spring MVC Problem Details](https://docs.spring.io/spring-framework/reference/web/webmvc/mvc-ann-rest-exceptions.html),
  [controller advice](https://docs.spring.io/spring-framework/reference/web/webmvc/mvc-controller/ann-advice.html),
  [MockMvc](https://docs.spring.io/spring-framework/reference/testing/mockmvc/overview.html).
- **Check answers:** request-to-document mapping waits for the encoder; raw parser
  messages can expose internals or submitted data; a test-only controller proves
  MVC behavior but does not create a packaged endpoint.
- **Show me:** trace `UserDocument` through its mapper to `UserResponse`, then trace
  invalid test JSON through `@Valid` to the Problem Details assertions and the
  captured-log password assertion.

## S-07 — Exceptions and HTTP errors

Study: checked/unchecked and custom exceptions; expected versus unexpected failure;
`@RestControllerAdvice`; `@ExceptionHandler`; validation errors; consistent safe
error envelopes; logging without secrets.

Readiness check: map duplicate email, missing resource, invalid body, missing token
and forbidden operation to appropriate statuses.

## S-08 — Passwords, authentication and tokens

Study: hashing versus encryption; adaptive hashes and salts; `PasswordEncoder`;
credential verification; bearer tokens; JWT only if selected; signing, validation,
expiry, secret sources, stateless logout limitations and safe 401 responses.

Readiness check: explain why passwords are never decrypted during login.

### P5.1 study notes

- **Hashing, not encryption:** password encoding is a one-way transformation.
  Login later supplies a candidate plaintext password to `matches`; the stored
  value is never decrypted.
- **Salt:** bcrypt generates a random salt for each encoding and includes it in
  the stored result. Therefore the same plaintext produces different valid
  encodings, frustrating precomputed hash lookups.
- **Adaptive work:** bcrypt is deliberately expensive and has a configurable work
  factor so password guessing can be made more costly as hardware improves.
- **Delegating format:** `PasswordEncoderFactories.createDelegatingPasswordEncoder()`
  currently encodes with bcrypt and prefixes the stored result with `{bcrypt}`.
  The identifier lets later authentication select the matching algorithm and
  permits controlled format migration.
- **Bean boundary:** `PasswordEncodingConfiguration` makes one `PasswordEncoder`
  available for later services through constructor injection. Adding the small
  crypto module does not create a security filter, login page or public endpoint.
- **Evidence boundary:** `PasswordEncoderTests` proves the bean's format, salt
  variation and matching behavior. P5.1 does not claim that stored application
  users are safe because no registration persistence path exists yet.
- **Official reference:** [Spring Security password storage](https://docs.spring.io/spring-security/reference/features/authentication/password-storage.html).
- **Check answers:** login does not decrypt; random salt explains different
  encodings; configuring an encoder does not authorize registration.
- **Show me:** point from the `@Bean` method to the injected test dependency, then
  trace `encode` and `matches` assertions without printing either credential form.

### P5.2 study notes

- **Service boundary:** `UserRegistrationService` owns the complete safe write
  sequence: normalize email, reject a known duplicate, encode the password,
  construct the persistence document, save it and map only to `UserResponse`.
  Controllers must not reproduce or bypass this sequence.
- **Canonical email:** valid email input is lowercased with `Locale.ROOT` before
  both lookup and storage. `Ada@Example.COM` and `ada@example.com` therefore reach
  the same stored key. Surrounding whitespace is not trimmed; DTO validation
  remains responsible for rejecting it.
- **Check-then-write race:** `existsByEmail` provides an early expected failure,
  but two concurrent calls can both observe no record. MongoDB's unique index is
  the final constraint, and a save-time `DuplicateKeyException` is translated to
  the same fixed `DuplicateEmailException`.
- **No database details:** the application exception has a stable message, does
  not echo the email and does not retain the database exception as its cause.
  The next HTTP increment can map it to a fixed 409 Problem Detail.
- **Role boundary:** the request has no role component and the service always
  stores `user`. Public input therefore cannot select `admin`; initial-admin
  bootstrap remains a separate unresolved design.
- **Encode before construction:** the raw password is supplied only to
  `PasswordEncoder.encode`. `UserDocument` is constructed with the returned hash,
  never with plaintext, and the service returns the password-free response DTO.
- **Constructor injection:** Spring creates the `@Service` and supplies its final
  repository and encoder dependencies through an `@Autowired` constructor. This
  is explicit production evidence without mutable field injection.
- **Check answers:** the unique index closes the concurrency race; registration
  receives `user`; normalized case variants represent the same account.
- **Show me:** trace the request password into `encode`, then the hash into the
  document and the saved document into `UserResponse`; point to both duplicate
  paths and their shared safe exception.

### P5.3 study notes

- **Request path:** `POST /users` enters `UserController`, where Jackson creates a
  `UserCreateRequest` from JSON and `@Valid` triggers its constraints. The
  controller delegates to `UserRegistrationService`; the service normalizes,
  checks, encodes and saves; the controller returns the safe `UserResponse`.
- **Controller annotations:** `@RestController` makes return values response
  bodies, `@RequestMapping("/users")` supplies the resource base path and
  `@PostMapping` selects POST. The service is supplied through an `@Autowired`
  constructor, so the dependency is explicit and the final field cannot be
  replaced after construction.
- **201 and `Location`:** creation returns 201 rather than a generic 200. The
  `Location: /users/{id}` header identifies the URI of the newly created resource;
  the body contains only `id`, `name`, normalized `email` and fixed role `user`.
- **400 versus 409:** invalid fields or malformed JSON mean the request itself is
  unusable and return 400. A valid request whose normalized email already exists
  conflicts with current state and returns a fixed RFC 9457 409 without echoing
  the email or database details.
- **Public does not mean privileged:** public registration is intentionally
  reachable without a token, but its DTO has no role field and the service always
  creates `user`. Initial admin creation is a separate later bootstrap, disabled
  by default and configured outside committed source. When Spring Security is
  introduced, an explicit anonymous-access rule and test must preserve this
  approved behavior.
- **MockMvc versus a listening port:** MockMvc proves the production MVC mapping,
  JSON conversion, validation, advice and real MongoDB write without opening a
  socket. The separate packaged-JAR check proved Tomcat actually listened on
  port 8080 and a real HTTP client received the expected 201 contract. Both are
  useful because neither one alone proves every layer.
- **Check answers:** a bean is an object created and managed by Spring; `@Valid`
  activates DTO validation at this boundary; a ping proves database connectivity
  but not this HTTP-to-persistence flow; a client-supplied `admin` property cannot
  change the fixed service role.
- **Show me:** trace one valid request from `UserController` to the unique index,
  then trace an invalid and a duplicate request through `ApiExceptionHandler`;
  point to the response DTO and captured-log assertions that exclude credentials.

### P6 decision notes

- **Authentication versus authorization:** login authenticates a credential pair
  and issues a token. Authorization later uses the token's identity and role to
  decide whether a requested operation is allowed. A valid token alone does not
  grant every operation.
- **Approved token:** P6 uses a short-lived HS256-signed JWT. Its claims are the
  user ID (`sub`), fixed role (`role`), issued-at (`iat`) and expiry (`exp`). The
  signing secret is supplied by `JWT_SECRET`, never committed or logged, and the
  expiry is 15 minutes. The response uses Bearer-token terminology and does not
  add refresh or revocation behavior yet.
- **Credential verification:** login supplies the candidate password to
  `PasswordEncoder.matches`; it never decrypts the stored bcrypt value. Invalid
  email and invalid password must produce the same generic 401 response so the
  endpoint does not reveal whether an account exists.
- **Stateless limitation:** a signed token remains valid until expiry unless a
  later revocation design is added. “Logout” in this phase means the client
  discards its token; it is not server-side invalidation.

### P6.1 study notes

- **Credential boundary:** `LoginRequest` is a validation DTO with a redacted
  `toString`; it is not a persistence document and cannot expose a password in
  ordinary debug output.
- **Lookup and match:** `UserAuthenticationService` lowercases the email with
  `Locale.ROOT`, finds the document through the repository and calls
  `PasswordEncoder.matches`. It returns only `AuthenticatedUser` identity data
  (`id` and `role`), never the document or password hash.
- **Safe failure:** an unknown email and a wrong password both raise the same
  fixed `InvalidCredentialsException` without a cause or email. The later HTTP
  controller will map that exception to the approved generic 401 response.
- **Boundary:** P6.1 deliberately does not issue JWTs, open `/auth/login`, add a
  security filter or protect routes. Those changes belong to the next increments
  and must not be inferred from a service-only credential test.

### P6.2 study notes

- **JOSE dependency:** `spring-security-oauth2-jose` supplies Spring Security's
  JWT encoder and Nimbus JOSE implementation. P6.2 uses it rather than writing
  signing or parsing code manually.
- **Claims and lifetime:** `JwtTokenService` issues an HS256 JWT with `sub`,
  `role`, `iat` and `exp`. The fixed 15-minute lifetime is returned as
  `expiresIn: 900` with `tokenType: Bearer`.
- **Secret boundary:** `JwtTokenConfiguration` reads `jwt.secret`, which is
  supplied from the environment as `JWT_SECRET` in deployment. It rejects fewer
  than 32 UTF-8 bytes and has no committed fallback. Until the endpoint is added,
  the encoder/service beans are conditional so existing development startup does
  not silently invent a secret.
- **Deterministic tests:** production uses `Clock.systemUTC`; the unit test uses
  a fixed `Clock` and decodes the signed token with the matching test key. This
  proves the signature, subject, role, issue time and expiry without printing the
  token or key.
- **Boundary:** P6.2 does not authenticate an HTTP request. `/auth/login`, the
  401 mapping and bearer filter remain P6.3 work.

### P6.3 study notes

- **Login controller:** `AuthController` composes the existing credential
  service with `JwtTokenService`; it returns only the token response and never
  returns a user document or password field.
- **401 versus 403:** `401 Unauthorized` means the request has no valid
  authentication. `403 Forbidden` is a later authorization decision for a
  recognized identity; P6.3 does not implement roles or ownership rules.
- **Security filter chain:** `SecurityConfiguration` disables server-side
  sessions for this stateless API, permits only registration and login
  anonymously, and sends other requests through the JWT decoder. Invalid,
  missing and expired bearer tokens are rejected before a protected controller
  runs.
- **Secretless startup (before P10.3):** The login controller and JWT-enabled
  security beans activated only when `jwt.secret` was present. P10.3 keeps the
  login controller conditional but adds a deny-by-default web security chain so
  missing configuration cannot expose protected routes.
- **Logging boundary:** `TokenResponse.toString()` redacts `accessToken`, and
  the integration test captures logs to prove the issued JWT is not written.
- **Test-only protected probe:** The protected route used by the integration
  test exists only in test code. It proves filter behavior without adding an
  artificial production resource before the real CRUD controllers exist.

## S-09 — Authorization

Study: authentication versus authorization; roles and authorities; request-level
versus method-level rules; ownership; `SecurityFilterChain`; `@EnableWebSecurity`,
`@EnableMethodSecurity`, `@PermitAll`, `@PreAuthorize`, `@PostAuthorize`; 401/403.

Readiness check: decide whether an owner and an admin can update the same Product
and identify where each rule is enforced and tested.

### P6 decision notes

- Registration and login are public. Product reads are public by requirement.
- Product creation requires an authenticated user or admin, and the owner is
  taken from the authenticated identity rather than a client-supplied `userId`.
- Product update/delete is allowed to the resource owner or an admin; another
  authenticated user receives 403.
- User listing is admin-only. A user may read/update their own record; an admin
  may manage any user. Public request DTOs cannot change roles or ownership.
- These are policy decisions, not proof of implementation. P7 will place the
  security annotations and filter rules and test anonymous, 401, 403, owner and
  admin paths.

### P7.1 study notes

- **Authentication versus authorization:** a valid JWT proves who the caller is;
  authorization decides whether that caller may perform a particular operation.
  Missing or invalid credentials produce 401. A valid user who lacks the required
  authority produces 403.
- **Role claim to authority:** the JWT contains `role=user` or `role=admin`.
  `JwtAuthenticationConverter` maps that claim to `ROLE_user` or `ROLE_admin`,
  which makes `hasRole('user')` and `hasRole('admin')` readable method rules.
- **Method security:** `@EnableMethodSecurity` activates `@PreAuthorize` checks
  before a method runs and `@PostAuthorize` checks after it returns. The P7.1
  probe uses these annotations only in test code because production User/Product
  CRUD controllers are scheduled for P8/P9.
- **Ownership:** the authenticated identity comes from the JWT subject, not from
  a client-selected role or owner field. The probe permits an owner and an admin,
  and rejects another authenticated user.

### P10.3 study notes

- **Fail closed:** a missing `JWT_SECRET` must not silently remove the security
  filter. The secretless filter chain permits only the deliberately public
  registration/login paths and Product reads; every other request is denied with
  403.
- **Conditional beans:** the JWT-enabled chain is selected when a `JwtDecoder`
  exists. When it does not, the separate deny-by-default chain is selected. This
  keeps local public smoke tests useful without exposing User CRUD.
- **Test boundary:** `SecretlessSecurityIntegrationTests` proves the protected
  User list is denied and public registration still reaches validation. JWT
  issuance and role behavior remain covered by the secret-configured tests.

### P10.4 study notes

- **Framework defaults:** Spring Security writes `X-Content-Type-Options:
  nosniff` and `X-Frame-Options: DENY` for responses from both filter chains.
  These defaults protect content interpretation and prevent framing; the API
  does not need a custom header policy for this increment.
- **HSTS boundary:** Strict-Transport-Security is meaningful only on an HTTPS
  response. Ordinary HTTP MockMvc requests must not be treated as evidence for
  HSTS; P10.1's packaged HTTPS smoke test remains the transport evidence.
- **Evidence:** JWT login and secretless denial tests assert both standard
  headers, covering the two runtime security configurations.

### P10.5 study notes

- **Input boundary:** Bean Validation rejects an operator-like email before the
  registration service can query or write MongoDB. A Product path ID reaches a
  Spring Data `findById` call as a String and a missing value becomes the normal
  404 response.
- **Derived-query safety:** Spring Data repositories bind method arguments as
  values; a string such as `{"$ne": null}` is not parsed as MongoDB operators.
  The repository test and these production-controller tests cover different
  boundaries.
- **Evidence boundary:** These tests prove the selected HTTP paths do not turn
  client text into query syntax. They do not claim that every future query or
  deployment input has been reviewed automatically.

### P10.6 study notes

- **Fail-safe error responses:** `server.error.include-message=never`,
  `server.error.include-stacktrace=never` and
  `server.error.include-exception=false` keep framework-generated unexpected
  errors from disclosing implementation details to clients. The settings are
  explicit configuration, not a claim that server-side diagnostics should be
  disabled.
- **Configuration evidence:** `ApplicationErrorConfigurationTests` resolves
  the application properties through Spring's `Environment`. This proves the
  intended defaults are loaded; a future deployed error-monitoring setup still
  needs its own operational verification.
- **Dependency review:** P10's review found only the dependencies declared in
  `pom.xml` for MongoDB, MVC/validation, Spring Security JWT support and tests.
  A dependency list is not a vulnerability scan; upgrades and CVE review remain
  operational maintenance outside this increment.

### P11.1 study notes

- **`@PermitAll`:** This method-security annotation documents that a controller
  method is intentionally callable without an authenticated principal. The
  HTTP filter chain still has to permit the request path; the annotation does
  not replace request-level security configuration.
- **Evidence:** `UserController.register` and the public Product read methods
  carry `@PermitAll`, while their production HTTP tests prove anonymous calls
  still reach the intended method and return the documented response.

### P11.2 study notes

- **Audit reconciliation:** An audit register is evidence bookkeeping, not a
  second test suite. A stale `NOT IMPLEMENTED` row must be replaced only when a
  named test and CI run already prove that exact behavior; duplicate rows should
  be removed rather than left to contradict the detailed scenario rows.
- **Remaining boundary:** AUD-01 still requires a clean-clone startup check.
  Existing CI and local builds prove the current checkout, but they do not by
  themselves prove that an auditor can reproduce the README procedure from a
  fresh clone.

### P11.3 study notes

- **Clean-clone evidence:** Building and starting a disposable clone checks the
  operator-facing path—repository contents, wrapper-compatible Maven project,
  packaged JAR, environment configuration and MongoDB startup—as one sequence.
  It is stronger than rerunning tests in the already-working directory because
  generated files or uncommitted local state cannot satisfy the check.
- **Boundary:** The clean-clone smoke call proves the documented public HTTP
  response and loopback bind. It does not turn the local self-signed HTTPS
  procedure into a trusted production certificate check.

### P11.4 study notes

- **Audit-ready versus CI-verified:** `CI VERIFIED` means an automated workflow
  passed for a pushed commit. `AUDIT READY` additionally means the auditor has
  a documented reproduction path and the required local/manual boundary has
  been exercised. A final handoff must preserve both kinds of evidence.
- **Main-branch gate:** A successful feature-branch run does not prove that the
  eventual merged `main` ref contains the same result. The merge and its
  resulting `main` workflow must be checked before declaring P11 complete.

### P11.5 study notes

- **Merged-main evidence:** The final claim is tied to the merge commit, not
  merely to a successful feature-branch run. PR #11 merged the handoff into
  `main` as `77ca051`; Gitea run 2125 then verified that exact merged ref.
- **Completion boundary:** P11 is complete for the mandatory scope. Bonus CORS
  and authentication-rate-limiting work remains intentionally outside that
  scope and must not be implied by the handoff.

## S-10 — Testing

Study: unit/integration/controller/security tests; JUnit Jupiter; assertions; Mockito;
MockMvc; Arrange–Act–Assert; positive and negative paths; test isolation; test data;
reproducible MongoDB approaches compatible with CI.

Readiness check: explain why a service unit test and an HTTP security test catch
different failures.

### P1.2 study notes

- **Plain language:** a smoke test checks one broad, essential condition without
  proving every behavior. Here, JUnit Jupiter finds the `@Test` method and
  `@SpringBootTest` asks Spring Boot to create the application context. If Spring
  cannot create required configuration or beans, context preparation fails the
  test before the empty method can complete.
- **Why now:** P1.1 proved the packaged application could start manually; P1.2
  makes context creation a repeatable build check for every later increment.
- **Repository example:** `LetsPlayApplicationTests.applicationContextLoads()`
  uses the default mock web environment. It loads a web application context but
  does not start embedded Tomcat or prove that port 8080 is listening.
- **Go comparison:** a Go smoke test might call the function that assembles the
  application and fail if construction returns an error. Spring performs that
  assembly through its application context and reports creation failures through
  the test extension.
- **Common mistakes/security:** an empty method is not evidence for endpoints,
  authorization or database behavior; using a full context test for every small
  rule makes tests slow; a passing context must never be treated as proof that
  security policy works.
- **Introduced:** JUnit Jupiter 6.0.3 as resolved by Spring Boot 4.1.0,
  `@Test`, `@SpringBootTest`, Maven Surefire reports and `clean verify`.
- **Official references:** [Spring Boot application testing](https://docs.spring.io/spring-boot/reference/testing/spring-boot-applications.html),
  [JUnit `@Test`](https://docs.junit.org/current/api/org.junit.jupiter.api/org/junit/jupiter/api/Test.html).
- **Check questions:** What is a Spring bean? Why can a test with an empty body
  fail? Does the default `@SpringBootTest` open a real server port?
- **Show me:** open the Surefire report, identify the executed test count, then
  explain which startup failure this test would catch and which HTTP behavior it
  cannot catch.

## S-11 — Git and Gitea CI/CD

Study: working tree/index/commit; short-lived branches; Conventional Commits;
pushes; PRs; CI events and jobs; runners; workflow YAML; caches; secrets; diagnosing
logs; local/CI command parity.

Readiness check: explain the sequence branch -> commit -> push -> CI -> PR -> merge.

### P2.1 study notes

- **Plain language:** a workflow is a versioned recipe for when and how to check a
  commit. A runner is the registered process that accepts a matching job and
  executes the recipe. `runs-on` selects a runner label; it does not create an
  operating system by itself.
- **Why now:** P1 was the one approved pre-CI exception. From P2 onward, each
  meaningful pushed increment needs an independent Gitea verification result.
- **Repository example:** `verify.yml` reacts to pushes and pull requests,
  requests `ubuntu-22.04`, checks out the selected commit, chooses Temurin Java 21
  and runs `./mvnw clean verify` in a disposable Docker job container. Because the
  GitHub checkout action drops this Gitea instance's `/git` URL prefix, job-scoped
  Git configuration rewrites only this repository's incorrect checkout URL to its
  real URL before Git connects.
- **Command parity:** Windows runs `.\mvnw.cmd clean verify`; Linux runs
  `./mvnw clean verify`. Both launch Maven 3.9.16 from the repository wrapper and
  execute the same `clean` and `verify` lifecycle phases.
- **Common mistakes/security:** a workflow without a matching online label waits
  for a runner; configuration is not evidence of a pass; host runners execute
  workflow commands with host access; registration tokens and `.runner` files
  must never be committed. This repository uses a repository-scoped runner and
  Docker job isolation without workflow secrets. URL rewrites must be narrow so
  an already-correct or unrelated URL is not redirected accidentally.
- **Introduced:** push and pull-request events, jobs, steps, runner labels,
  `actions/checkout`, `actions/setup-java`, Docker-backed job execution and
  local/CI command parity.
- **Official references:** [Gitea Actions quick start](https://docs.gitea.com/usage/actions/quickstart),
  [Gitea Runner](https://docs.gitea.com/runner/next/),
  [Gitea subpath checkout limitation](https://github.com/go-gitea/gitea/issues/33629),
  [Maven lifecycle](https://maven.apache.org/guides/introduction/introduction-to-the-lifecycle.html).
- **Check questions:** What does `runs-on` select? Why pin Java and Maven
  independently? What is the Linux wrapper command equivalent to the Windows one?
- **Show me:** point from `runs-on: ubuntu-22.04` to the registered runner label,
  then identify the step that fixes Java 21 and the step that runs verification.

### P2.2 study notes

- **Plain language:** a dependency cache keeps downloaded libraries between
  otherwise disposable CI jobs. It improves speed but is not build evidence and
  must never replace compilation or tests.
- **Why now:** the first fully successful `main` job spent about 68 seconds in
  Maven even though the one context test took about 1.2 seconds. Each Docker job
  began without the Maven dependencies that are already present in the local
  user cache.
- **Repository example:** `cache: maven` tells `actions/setup-java` to restore a
  Maven cache whose key includes the runner platform, package manager and a hash
  of the project's `pom.xml`. On a miss, `./mvnw clean verify` downloads normally;
  after a successful job, the action saves dependencies for a later matching run.
- **What is not cached:** generated `target/` output is still removed by `clean`.
  The workflow still compiles, executes all tests and packages the current commit.
  Maven settings and credentials are not added to the cache configuration.
- **Correctness and security:** a cache service outage or miss may make the job
  slower, but must not make the build incorrect. Hashing `pom.xml` avoids blindly
  reusing one dependency set after declared dependencies change. Cache contents
  are still external input, so the build remains responsible for resolving and
  verifying the requested artifacts.
- **Official references:** [`setup-java` dependency caching](https://github.com/actions/setup-java#caching-packages-dependencies),
  [Gitea Runner cache](https://docs.gitea.com/runner/next/).
- **Check questions:** Does a cache hit skip tests? What happens on a cache miss?
  Why should a `pom.xml` change select another cache key?
- **Show me:** identify `cache: maven`, then identify the unchanged
  `./mvnw clean verify` step that proves the cache is only an optimization.

## S-12 — HTTPS and transport security

Study: HTTP versus HTTPS; TLS; certificates and trust; private keys; Java keystores;
self-signed local certificates; profiles and environment-based secret configuration;
what HTTPS protects and what it does not.

Readiness check: run the documented local HTTPS procedure without committing a
private key or keystore password.

### P10.1 study notes

- **Profile boundary:** `application-https.properties` is opt-in; normal startup
  remains HTTP on port 8080, while `--spring.profiles.active=https` selects local
  TLS on port 8443.
- **Keystore and key:** a PKCS#12 keystore contains the private key and
  certificate. Its path and password come from `HTTPS_KEYSTORE_PATH` and
  `HTTPS_KEYSTORE_PASSWORD`; neither is stored in Git.
- **Trust:** the documented certificate is self-signed and valid only for local
  learning. `curl -k` disables certificate trust verification for that explicit
  test; it must not be copied into a production client policy.
- **Evidence boundary:** the packaged JAR returned HTTP 200 from
  `https://localhost:8443/products` with the temporary certificate. This proves
  local TLS startup and routing, not public certificate trust or production
  hardening.

### P10.2 study notes

- **Bind address:** `server.address` controls which network interfaces accept
  HTTP connections. The local default is `127.0.0.1` (loopback), so a normal
  development run is reachable from the same computer but not the LAN.
- **Explicit override:** `SERVER_ADDRESS` is an operator choice for containers
  or deployments that need another interface, such as `0.0.0.0`. An override is
  not a security boundary by itself; deployment firewall and network policy still
  matter.
- **Evidence boundary:** `ApplicationNetworkConfigurationTests` proves Spring's
  property resolution for the safe default and the explicit override. It does
  not claim that a firewall or production network is configured.
