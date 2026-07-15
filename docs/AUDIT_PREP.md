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
| AUD-01 | Clone/start application and receive a response | REQ-O01 | P1/P11 | PARTIAL | `README.md`; `pom.xml`; `LetsPlayApplication`; `LetsPlayApplicationTests` | README build/start procedure executed locally: `clean verify` passed (1 test, 0 failures/errors), packaged JAR started Tomcat on port 8080, and the process/port were cleanly released; application response not yet implemented |
| AUD-02 | Exercise all User CRUD operations | REQ-F01 | P8 | NOT IMPLEMENTED | — | — |
| AUD-03 | Exercise all Product CRUD operations | REQ-F02 | P9 | NOT IMPLEMENTED | — | — |
| AUD-04 | Authenticate with a token | REQ-A01 | P6 | NOT IMPLEMENTED | — | — |
| AUD-05 | Observe admin/user/ownership restrictions | REQ-A02/A03 | P7–P9 | NOT IMPLEMENTED | — | — |
| AUD-06 | Access Product GET anonymously | REQ-F04 | P7/P9 | NOT IMPLEMENTED | — | — |
| AUD-07 | Update/delete/read a missing resource safely | REQ-E01/E02 | P8/P9 | NOT IMPLEMENTED | — | — |
| AUD-08 | Submit invalid/malformed input and receive suitable 4XX | REQ-S02/E01 | P4 onward | PARTIAL | `ApiExceptionHandler`; validated request DTOs | Full-context MockMvc tests receive safe RFC 9457 400 responses for invalid fields and malformed JSON through a test-only controller; Gitea run 2011 passed the complete 20-test suite for `825ac2b`; production CRUD endpoints remain pending |
| AUD-09 | Confirm stored passwords are encoded | REQ-S01 | P5 | LOCALLY VERIFIED | `PasswordEncodingConfiguration`; `UserRegistrationService`; registration integration test | Real MongoDB write contains `{bcrypt}` data unequal to plaintext and `PasswordEncoder.matches` succeeds; P5.2 local suite passed and awaits Gitea CI |
| AUD-10 | Confirm password/hash is absent from responses/logs | REQ-S03 | P4/P5 | PARTIAL | `UserResponse`; `UserResponseMapper`; redacted request; registration service/log test | P4 response/log checks are CI verified; P5.2 local test proves the real registration response JSON and captured output contain neither its plaintext nor stored hash; production HTTP endpoint remains pending |
| AUD-11 | Review MongoDB query/input safety | REQ-S04 | P3/P10 | PARTIAL | `UserRepository`; `ProductRepository`; repository integration tests | Local verification and Gitea run 2005 prove derived queries bind constrained values and `{\"$ne\": null}` remains email text; later service/HTTP input paths and final P10 review remain pending |
| AUD-12 | Run and call the application over HTTPS | REQ-S05 | P10 | NOT IMPLEMENTED | — | — |
| AUD-13 | Verify required data/controller/validation annotations | REQ-Q01/Q02/Q04 | P3/P4/P8/P9 | PARTIAL | `UserDocument`; `ProductDocument`; request DTO records | Data and validation annotations are CI verified through Gitea run 2011; resource-controller annotations remain unimplemented |
| AUD-14 | Verify `@Autowired` is used correctly | REQ-Q05 | P3 onward | CI VERIFIED | Constructors in `MongoConnectionIntegrationTests` and `UserRegistrationService` | Gitea run 1997 verifies test injection; P5.2 locally verifies production constructor injection of final repository/encoder dependencies and awaits its feature run |
| AUD-15 | Verify security annotations and their behavior | REQ-Q03 | P7 | NOT IMPLEMENTED | — | — |
| AUD-16 | Confirm Gitea CI checks meaningful increments | REQ-O02 | P2 onward | CI VERIFIED | `.gitea/workflows/verify.yml`; executable `mvnw`; `README.md` CI section | P4 passed through merged-main run 2014; P5.1 feature run 2015 passed 21 tests for `b7079c9`; P5.2 is locally verified and awaits its feature run |

## Authorization matrix

Complete only after decision D-05 is approved.

| Operation | Anonymous | User | Resource owner | Admin |
|---|---:|---:|---:|---:|
| Register | TBD | TBD | N/A | TBD |
| Login | TBD | TBD | N/A | TBD |
| List/get Products | Required: allow | Required: allow | Required: allow | Required: allow |
| Create Product | Deny | TBD | TBD | TBD |
| Update/delete Product | Deny | TBD | TBD | TBD |
| List/get Users | Deny | TBD | TBD | TBD |
| Update/delete User | Deny | TBD | TBD | TBD |

## Endpoint contract

Approved through D-04. Authorization columns remain subject to D-05; only the
required anonymous Product reads are fixed here. Do not let controller code become
the accidental source of truth.

| Method | Path | Purpose | Public? | Role/owner | Success | Important failures |
|---|---|---|---|---|---|---|
| POST | `/users` | Register a User | D-05 | D-05 | 201 + `Location` + User response | 400, 409 |
| GET | `/users` | List Users | No | D-05 | 200 + response array | 401, 403 |
| GET | `/users/{id}` | Read one User | No | D-05 | 200 + User response | 400, 401, 403, 404 |
| PUT | `/users/{id}` | Fully replace writable User fields | No | D-05 | 200 + User response | 400, 401, 403, 404, 409 |
| DELETE | `/users/{id}` | Delete one User | No | D-05/D-08 | 204 | 400, 401, 403, 404 |
| POST | `/products` | Create an owned Product | No | D-05 | 201 + `Location` + Product response | 400, 401, 403 |
| GET | `/products` | List Products | Yes | None | 200 + response array | — |
| GET | `/products/{id}` | Read one Product | Yes | None | 200 + Product response | 400, 404 |
| PUT | `/products/{id}` | Fully replace writable Product fields | No | D-05 | 200 + Product response | 400, 401, 403, 404 |
| DELETE | `/products/{id}` | Delete one Product | No | D-05 | 204 | 400, 401, 403, 404 |
| POST | `/auth/login` | Exchange credentials for a token | D-05 | None | 200 + token response | 400, 401 |

List endpoints return JSON arrays without a pagination envelope. Error bodies use
RFC 9457 Problem Details, with safe field-error details added for validation
failures. D-06 will define the token response rather than inventing it during P4.

## Annotation evidence

| Annotation | Intended meaningful use | Source file | Verification | Status |
|---|---|---|---|---|
| `@Document` | Explicit `users` and `products` collection mapping | `UserDocument`; `ProductDocument` | Local and Gitea run 2001 mapping tests resolve both collection names | CI VERIFIED |
| `@Id` | Map Java IDs to MongoDB `_id` | `UserDocument.id`; `ProductDocument.id` | Local and Gitea run 2001 mapping tests assert both `_id` keys | CI VERIFIED |
| `@Field` | Preserve required storage keys where clearer Java names differ | `UserDocument.passwordHash`; `ProductDocument.ownerId` | Local and Gitea run 2001 assert `password`/`userId` and reject Java-only key names | CI VERIFIED |
| `@Indexed` | Enforce exact stored-email uniqueness | `UserDocument.email` | Local and Gitea run 2005 verify named unique index and duplicate rejection | CI VERIFIED |
| `@RestControllerAdvice` | Apply safe Problem Details handling across REST controllers | `ApiExceptionHandler` | Full-context MockMvc invalid/malformed-body tests | LOCALLY VERIFIED |
| `@RestController` | REST controller | TBD | HTTP test | NOT IMPLEMENTED |
| `@RequestMapping` | Resource base path | TBD | HTTP test | NOT IMPLEMENTED |
| `@GetMapping` | Read operation | TBD | HTTP test | NOT IMPLEMENTED |
| `@PostMapping` | Create/login operation | TBD | HTTP test | NOT IMPLEMENTED |
| `@PutMapping` | Approved update semantics | TBD | HTTP test | NOT IMPLEMENTED |
| `@DeleteMapping` | Delete operation | TBD | HTTP test | NOT IMPLEMENTED |
| `@Autowired` | Explicit constructor injection evidence | `MongoConnectionIntegrationTests`; `UserRegistrationService` constructors | Test injection passed in Gitea run 1997; production registration-service injection passed locally and awaits P5.2 CI | CI VERIFIED |
| `@EnableWebSecurity` | Web security configuration | TBD | Security test | NOT IMPLEMENTED |
| `@EnableMethodSecurity` | Method rules enabled | TBD | Security test | NOT IMPLEMENTED |
| `@PermitAll` | Meaningful anonymous method | TBD | Anonymous test | NOT IMPLEMENTED |
| `@PreAuthorize` | Rule checked before method execution | TBD | Role/owner test | NOT IMPLEMENTED |
| `@PostAuthorize` | Safe single-result rule checked before return | TBD | Owner/non-owner test | NOT IMPLEMENTED |
| Validation annotations | DTO constraints | User/Product create and update request records | Gitea run 2009 verifies blank, malformed, missing and non-positive values are rejected | CI VERIFIED |
| `@Valid` | Trigger request DTO validation at the MVC boundary | Test-only validation controller pending production controllers | Full-context MockMvc invalid-body test | LOCALLY VERIFIED |

## Manual scenario register

For each scenario eventually record prerequisites, exact curl/Postman request,
expected status/body, actual result and date verified.

| Scenario | Expected category | Planned phase | Status |
|---|---|---|---|
| Successful registration | 2XX | P5/P6 | NOT IMPLEMENTED |
| Duplicate registration | 409 or approved alternative | P5 | NOT IMPLEMENTED |
| Invalid registration | 400 | P4/P5 | NOT IMPLEMENTED |
| Successful login | 200 + token response | P6 | NOT IMPLEMENTED |
| Incorrect password | 401 | P6 | NOT IMPLEMENTED |
| Missing token on protected route | 401 | P6/P7 | NOT IMPLEMENTED |
| Malformed/invalid token | 401 | P6 | NOT IMPLEMENTED |
| Expired token | 401 | P6 | NOT IMPLEMENTED |
| User attempts admin-only action | 403 | P7/P8 | NOT IMPLEMENTED |
| Anonymous Product GET | 200 | P7/P9 | NOT IMPLEMENTED |
| Create Product | 201 | P9 | NOT IMPLEMENTED |
| Owner updates Product | 200 | P9 | NOT IMPLEMENTED |
| Non-owner updates Product | 403 or approved concealment policy | P9 | NOT IMPLEMENTED |
| Read/update/delete missing resource | 404 | P8/P9 | NOT IMPLEMENTED |
| Password fields absent in responses | no password/hash field | P4/P5/P8 | NOT IMPLEMENTED |
| HTTPS request | successful trusted/explicit local TLS call | P10 | NOT IMPLEMENTED |

## Audit explanation template

For each verified item, be prepared to answer:

1. What requirement does this satisfy?
2. Where does the request enter the application?
3. Which controller, service, repository or security component handles it?
4. Why was this design chosen?
5. What happens on invalid input, missing authentication and insufficient access?
6. Which automated test proves it?
7. What security mistake would occur if this layer or DTO were removed?
