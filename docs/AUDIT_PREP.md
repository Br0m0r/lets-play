# Let's Play — Audit Preparation and Evidence

This document connects each audit action to reproducible evidence. Update it as
features are verified; do not mark planned behavior as complete.

## Status meanings

- `NOT IMPLEMENTED` — no implementation yet.
- `PARTIAL` — some behavior exists, but required evidence is incomplete.
- `LOCALLY VERIFIED` — specified local automated/manual checks passed.
- `CI VERIFIED` — relevant automated checks also passed in Gitea.
- `AUDIT READY` — reproduction instructions, code, tests and explanation are complete.

## Functional and security audit matrix

| Audit ID | Auditor action/claim | Requirement | Planned phase | Status | Code evidence | Test/manual evidence |
|---|---|---|---|---|---|---|
| AUD-01 | Clone/start application and receive a response | REQ-O01 | P1/P11 | AUDIT READY | `README.md`; `pom.xml`; `LetsPlayApplication`; `UserController`; `application.properties`; `application-https.properties` | Disposable clean clone of branch commit `4ea38b5` built with `BUILD SUCCESS` and 92 tests; packaged JAR returned HTTP 200, `Content-Type: application/json` and body `[]` from `GET /products`; local HTTPS response remains separately verified in AUD-12 |
| AUD-02 | Exercise all User CRUD operations | REQ-F01 | P8 | CI VERIFIED | `UserController`; `UserService`; `UserRegistrationService`; `UserRepository` | Production User create/list/get/update/delete operations are verified through HTTP, real MongoDB and Gitea run 2094; Product CRUD is tracked separately in AUD-03 |
| AUD-03 | Exercise all Product CRUD operations | REQ-F02 | P9 | CI VERIFIED | `ProductController`; `ProductService`; `ProductRepository` | Production Product CRUD operations are verified through HTTP, MongoDB and Gitea run 2104 |
| AUD-04 | Authenticate with a token | REQ-A01 | P6 | CI VERIFIED | `AuthController`; `JwtTokenService`; `SecurityConfiguration`; `JwtTokenConfiguration` | MockMvc integration tests prove login issuance, generic invalid-credential 401, missing/malformed/expired-token rejection, anonymous registration and valid bearer access; secretless startup denies protected routes; Gitea run 2055 passed for exact commit `58b6923` |
| AUD-05 | Observe admin/user/ownership restrictions | REQ-A02/A03 | P7–P9 | CI VERIFIED | `SecurityConfiguration`; `AuthorizationIntegrationTests`; `ProductController`; `ProductAuthorizationService` | Gitea run 2104 proves Product owner/admin deletion, non-owner 403 and no mutation; Product create/update are covered by runs 2099/2102 |
| AUD-06 | Access Product GET anonymously | REQ-F04 | P7/P9 | CI VERIFIED | `SecurityConfiguration`; `ProductController`; `ProductService` | Gitea run 2097 proves anonymous list/single reads and safe missing-Product 404s through the production controller |
| AUD-07 | Update/delete/read a missing resource safely | REQ-E01/E02 | P8/P9 | CI VERIFIED | `UserService`; `ProductService`; `ApiExceptionHandler` | Missing User paths and Product read/update/delete 404 behavior are verified in Gitea runs 2097, 2102 and 2104 |
| AUD-08 | Submit invalid/malformed input and receive suitable 4XX | REQ-S02/E01 | P4 onward | CI VERIFIED | `UserController`; `ApiExceptionHandler`; validated request DTOs; `application.properties` | Production-controller tests receive safe RFC 9457 400 responses for invalid fields and malformed JSON and a fixed 409 for duplicate normalized email; explicit fail-safe unexpected-error settings are covered by `ApplicationErrorConfigurationTests`; Gitea run 2031 passed for exact commit `d8fe9f1` |
| AUD-09 | Confirm stored passwords are encoded | REQ-S01 | P5 | CI VERIFIED | `PasswordEncodingConfiguration`; `UserRegistrationService`; `UserRegistrationControllerIntegrationTests` | Real HTTP-to-MongoDB integration stores `{bcrypt}` data unequal to plaintext and `PasswordEncoder.matches` succeeds; Gitea run 2031 passed for exact commit `d8fe9f1` |
| AUD-10 | Confirm password/hash is absent from responses/logs | REQ-S03 | P4/P5 | CI VERIFIED | `UserResponse`; `UserResponseMapper`; redacted request; production controller integration test | Production HTTP integration and packaged-network checks prove registration responses/logs contain neither plaintext nor stored hash; Gitea run 2031 passed for exact commit `d8fe9f1` |
| AUD-11 | Review MongoDB query/input safety | REQ-S04 | P3/P10 | CI VERIFIED | `UserRepository`; `ProductRepository`; User/Product production controllers; repository integration tests | Repository and production-controller tests prove derived arguments and operator-like HTTP email/ID values remain data; Gitea run 2005 covers the repository boundary and P10.5 covers HTTP paths |
| AUD-12 | Run and call the application over HTTPS | REQ-S05 | P10 | AUDIT READY | `application-https.properties`; `README.md` | Temporary PKCS#12 certificate and packaged JAR returned HTTP 200 from `https://localhost:8443/products`; the documented self-signed procedure is reproducible locally; public trust and production certificate issuance remain out of scope |
| AUD-13 | Verify required data/controller/validation annotations | REQ-Q01/Q02/Q04 | P3/P4/P8/P9 | CI VERIFIED | `UserDocument`; `ProductDocument`; request DTO records; `UserController`; `ProductController` | Product create/update/delete mappings are CI verified in runs 2099, 2102 and 2104 |
| AUD-14 | Verify `@Autowired` is used correctly | REQ-Q05 | P3 onward | CI VERIFIED | Constructors in `MongoConnectionIntegrationTests`, `UserRegistrationService` and `UserController` | Gitea run 2031 verifies constructor injection through the production registration controller and service |
| AUD-15 | Verify security annotations and their behavior | REQ-Q03 | P7 | CI VERIFIED | `SecurityConfiguration`; `AuthorizationIntegrationTests`; `SecretlessSecurityIntegrationTests`; secured User/Product controllers | Gitea runs 2058, 2060, 2099, 2102 and 2104 exercise method security and production role/ownership annotations; P10.3 proves the secretless deny-by-default chain and P10.4 verifies standard headers |
| AUD-16 | Confirm Gitea CI checks meaningful increments | REQ-O02 | P2 onward | CI VERIFIED | `.gitea/workflows/verify.yml`; executable `mvnw`; `README.md` CI section | P5.1 run 2015 passed for `b7079c9`; P5.2 run 2028 passed for `3f1b3fd`; P5.3 run 2031 passed for `d8fe9f1`; P6.0 run 2049 passed for `eb3eeb5`; P6.1 run 2050 passed for `f422c4a`, merged-main run 2052 passed; P6.2 run 2053 passed for `752d787`; P6.3 run 2055 passed for `58b6923`; P7.1 run 2058 passed for `c74ec96`; P9.1 run 2097 passed for `14d3f77`; P9.2 run 2099 passed for `74fb877`; P10.1 run 2106 passed for `2441690`; P10.2 run 2108 passed for `68890e1`; P10.3 run 2110 passed for `e1728b8`; P10.4 run 2112 passed for `d546012`; P10.5 run 2114 passed for `937ec83`; P10.6 run 2116 passed for `622589b`; P11.1 run 2118 passed for `36b0c6d`; P11.1 documentation run 2119 passed for `7227da8`; P11.2 run 2121 passed for `4ea38b5`; P11.3 run 2122 passed for `e426dd3`; and merged-main run 2125 passed for `77ca051` |

## Authorization matrix

D-05 is approved for the operations below. D-08 is also approved: deleting a
User with owned Products returns 409 and leaves both collections unchanged.

| Operation | Anonymous | User | Resource owner | Admin |
|---|---:|---:|---:|---:|
| Register | Allow | Allow | N/A | Allow |
| Login | Allow | Allow | N/A | Allow |
| List/get Products | Required: allow | Required: allow | Required: allow | Required: allow |
| Create Product | Deny | Allow | N/A | Allow |
| Update/delete Product | Deny | Deny | Allow | Allow |
| List Users | Deny | Deny | N/A | Allow |
| Get User | Deny | Self only | N/A | Allow |
| Update User | Deny | Self only | N/A | Allow |
| Delete User | Deny | Self only; D-08 applies | N/A | Allow; D-08 applies |

## Endpoint contract

The HTTP contract is approved through D-04 and the authorization columns below
through D-05. Deletion consequences remain subject to D-08. Do not let controller
code become the accidental source of truth.

| Method | Path | Purpose | Public? | Role/owner | Success | Important failures |
|---|---|---|---|---|---|---|
| POST | `/users` | Register a User | Yes | Creates `user` only | 201 + `Location` + User response | 400, 409 |
| GET | `/users` | List Users | No | Admin | 200 + response array | 401, 403 |
| GET | `/users/{id}` | Read one User | No | Self/admin | 200 + User response | 400, 401, 403, 404 |
| PUT | `/users/{id}` | Fully replace writable User fields | No | Self/admin | 200 + User response | 400, 401, 403, 404, 409 |
| PUT | `/products/{id}` | Fully replace writable Product fields | No | Owner/admin; owner preserved | 200 + Product response | 400, 401, 403, 404 |
| DELETE | `/users/{id}` | Delete one User | No | Self/admin; D-08 | 204 | 401, 403, 404, 409 |
| DELETE | `/products/{id}` | Delete one Product | No | Owner/admin | 204 | 401, 403, 404 |
| POST | `/products` | Create an owned Product | No | Authenticated user/admin; owner from token | 201 + `Location` + Product response | 400, 401, 403 |
| GET | `/products` | List Products | Yes | None | 200 + response array | — |
| GET | `/products/{id}` | Read one Product | Yes | None | 200 + Product response | 400, 404 |
| PUT | `/products/{id}` | Fully replace writable Product fields | No | Owner/admin | 200 + Product response | 400, 401, 403, 404 |
| DELETE | `/products/{id}` | Delete one Product | No | Owner/admin | 204 | 400, 401, 403, 404 |
| POST | `/auth/login` | Exchange credentials for a token | Yes | None | 200 + token response | 400, 401 |

List endpoints return JSON arrays without a pagination envelope. Error bodies use
RFC 9457 Problem Details, with safe field-error details added for validation
failures. D-06 defines a 200 response with `accessToken`, `tokenType: Bearer` and
`expiresIn`; the token is an HS256 JWT carrying `sub`, `role`, `iat` and `exp`.
Its signing secret comes only from `JWT_SECRET`; P6 adds no refresh token or
revocation store.

## Annotation evidence

| Annotation | Intended meaningful use | Source file | Verification | Status |
|---|---|---|---|---|
| `@Document` | Explicit `users` and `products` collection mapping | `UserDocument`; `ProductDocument` | Local and Gitea run 2001 mapping tests resolve both collection names | CI VERIFIED |
| `@Id` | Map Java IDs to MongoDB `_id` | `UserDocument.id`; `ProductDocument.id` | Local and Gitea run 2001 mapping tests assert both `_id` keys | CI VERIFIED |
| `@Field` | Preserve required storage keys where clearer Java names differ | `UserDocument.passwordHash`; `ProductDocument.ownerId` | Local and Gitea run 2001 assert `password`/`userId` and reject Java-only key names | CI VERIFIED |
| `@Indexed` | Enforce exact stored-email uniqueness | `UserDocument.email` | Local and Gitea run 2005 verify named unique index and duplicate rejection | CI VERIFIED |
| `@RestControllerAdvice` | Apply safe Problem Details handling across REST controllers | `ApiExceptionHandler` | Production-controller MockMvc invalid, malformed and duplicate-body tests | LOCALLY VERIFIED |
| `@RestController` | Serialize REST results from a production resource controller | `UserController` | MockMvc and packaged-JAR HTTP tests | LOCALLY VERIFIED |
| `@RequestMapping` | Set the User resource base path | `UserController` | Tests call `POST /users` | LOCALLY VERIFIED |
| `@GetMapping` | Read operation | `UserController.list`; `UserController.get`; `ProductController.list/get` | Gitea run 2060 covers User reads; run 2097 covers Product reads | CI VERIFIED |
| `@PostMapping` | Create User or Product through POST | `UserController.register`; `ProductController.create` | User HTTP tests; Gitea run 2099 Product creation tests | CI VERIFIED |
| `@PutMapping` | Approved full-replacement User or Product update | `UserController.update`; `ProductController.update` | Gitea run 2062 covers User update; run 2102 covers Product owner/admin, validation and missing Product | CI VERIFIED |
| `@DeleteMapping` | Approved User or Product deletion | `UserController.delete`; `ProductController.delete` | Gitea run 2094 covers User; run 2104 covers Product 204, 403, 404 and no cascade | CI VERIFIED |
| `@Autowired` | Explicit constructor injection evidence | `MongoConnectionIntegrationTests`; `UserRegistrationService`; `UserController` constructors | Test injection passed in run 1997; service injection passed in run 2028; controller injection passed locally | CI VERIFIED |
| `@EnableWebSecurity` | Web security configuration | `SecurityConfiguration` | Security integration tests | CI VERIFIED |
| `@EnableMethodSecurity` | Method rules enabled | `SecurityConfiguration` | Authorization probe tests | CI VERIFIED |
| `@PermitAll` | Mark deliberately public controller methods as anonymous | `UserController.register`; `ProductController.list/get` | Production HTTP tests cover anonymous registration and Product list/read; request matchers remain the outer filter boundary; Gitea run 2118 passed | CI VERIFIED |
| `@PreAuthorize` | Rule checked before method execution | `AuthorizationIntegrationTests` probe; `UserController.list/get`; `ProductController.create/update/delete` | Gitea run 2058 proves the annotation mechanism; runs 2099/2102/2104 prove Product create/update/delete roles | CI VERIFIED |
| `@PostAuthorize` | Safe single-result rule checked before return | `AuthorizationIntegrationTests` probe | Owner/admin 200, other user 403; Gitea run 2058 | CI VERIFIED |
| Validation annotations | DTO constraints | User/Product create and update request records | Gitea run 2009 verifies blank, malformed, missing and non-positive values are rejected | CI VERIFIED |
| `@Valid` | Trigger request DTO validation at the MVC boundary | `UserController.register` | Production-controller MockMvc invalid-body test | LOCALLY VERIFIED |

## Manual scenario register

For each scenario eventually record prerequisites, exact curl/Postman request,
expected status/body, actual result and date verified.

| Scenario | Expected category | Planned phase | Status |
|---|---|---|---|
| Successful registration | 201 + `Location` + safe response | P5/P6 | CI VERIFIED |
| Duplicate registration | 409 Problem Detail | P5 | CI VERIFIED |
| Invalid registration | 400 Problem Detail | P4/P5 | CI VERIFIED |
| Successful login | 200 + token response | P6 | CI VERIFIED |
| Incorrect password | 401 | P6 | CI VERIFIED |
| Missing token on protected route | 401 | P6/P7 | CI VERIFIED |
| Malformed/invalid token | 401 | P6 | CI VERIFIED |
| Expired token | 401 | P6 | CI VERIFIED |
| User attempts admin-only action | 403 | P7/P8 | LOCALLY VERIFIED |
| Anonymous Product GET | 200 | P7/P9 | CI VERIFIED |
| Anonymous Product list | 200 + Product response array | P9 | CI VERIFIED |
| Anonymous Product read | 200 + Product response | P9 | CI VERIFIED |
| Read missing Product | 404 Problem Detail | P9 | CI VERIFIED |
| Authenticated User creates Product | 201 + JWT-derived `userId` | P9.2 | CI VERIFIED |
| Authenticated Admin creates Product | 201 + JWT-derived `userId` | P9.2 | CI VERIFIED |
| Anonymous Product create | 401 | P9.2 | CI VERIFIED |
| Invalid Product create | 400 Problem Detail | P9.2 | CI VERIFIED |
| Product owner updates Product | 200 + preserved `userId` | P9.3 | CI VERIFIED |
| Product admin updates another owner’s Product | 200 + preserved `userId` | P9.3 | CI VERIFIED |
| Product non-owner update | 403 and no mutation | P9.3 | CI VERIFIED |
| Product update missing resource (admin) | 404 Problem Detail | P9.3 | CI VERIFIED |
| Product owner deletes Product | 204 and other Products remain | P9.4 | CI VERIFIED |
| Product admin deletes another owner’s Product | 204 | P9.4 | CI VERIFIED |
| Product non-owner delete | 403 and no mutation | P9.4 | CI VERIFIED |
| Product delete missing resource (admin) | 404 Problem Detail | P9.4 | CI VERIFIED |
| Admin lists Users | 200 + User response array | P8 | CI VERIFIED |
| User reads self | 200 + User response | P8 | CI VERIFIED |
| User reads another User | 403 | P8 | CI VERIFIED |
| Admin reads any User | 200 + User response | P8 | CI VERIFIED |
| Read missing User | 404 Problem Detail | P8 | CI VERIFIED |
| User updates self | 200 + safe User response | P8 | CI VERIFIED |
| Admin updates any User | 200 + safe User response | P8 | CI VERIFIED |
| User updates another User | 403 | P8 | CI VERIFIED |
| Duplicate update email | 409 Problem Detail | P8 | CI VERIFIED |
| Invalid User update | 400 Problem Detail | P8 | CI VERIFIED |
| Update missing User | 404 Problem Detail | P8 | CI VERIFIED |
| Delete User without Products | 204 | P8 | CI VERIFIED |
| Delete User with owned Products | 409; no deletion | P8 | CI VERIFIED |
| Delete another User | 403 | P8 | CI VERIFIED |
| Delete missing User | 404 Problem Detail | P8 | CI VERIFIED |
| Password fields absent in responses | no password/hash field | P4/P5/P8 | CI VERIFIED |
| HTTPS request | successful trusted/explicit local TLS call | P10 | LOCALLY VERIFIED |
| Local bind address | `127.0.0.1` by default; explicit `SERVER_ADDRESS` override | P10.2 | LOCALLY VERIFIED |
| Missing JWT secret | Protected routes denied; public registration remains reachable | P10.3 | LOCALLY VERIFIED |
| Security response headers | `nosniff` and `DENY` headers on JWT and secretless responses | P10.4 | LOCALLY VERIFIED |
| Mongo operator-like email | 400 validation response; no User persisted | P10.5 | LOCALLY VERIFIED |
| Mongo operator-like Product ID | 404 Product Problem Detail | P10.5 | LOCALLY VERIFIED |

## Audit explanation template

For each verified item, be prepared to answer:

1. What requirement does this satisfy?
2. Where does the request enter the application?
3. Which controller, service, repository or security component handles it?
4. Why was this design chosen?
5. What happens on invalid input, missing authentication and insufficient access?
6. Which automated test proves it?
7. What security mistake would occur if this layer or DTO were removed?
