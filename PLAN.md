# Let's Play — Connected Execution Plan

## How this plan works

This file coordinates the project; it does not repeat the full exercise or teach
every concept. Its phases link the other documents:

| Question | Source of truth |
|---|---|
| What must be built? | [`docs/PROJECT_SPEC.md`](docs/PROJECT_SPEC.md) |
| How must Codex work? | [`AGENTS.md`](AGENTS.md) |
| What should I study? | [`docs/STUDY_GUIDE.md`](docs/STUDY_GUIDE.md) |
| What did we actually do and why? | [`docs/LEARNING_LOG.md`](docs/LEARNING_LOG.md) |
| How will I prove it in the audit? | [`docs/AUDIT_PREP.md`](docs/AUDIT_PREP.md) |
| How does an auditor run the finished app? | `README.md` |

Every phase must connect four things:

```text
Requirement ID -> Study module -> Code and test -> Audit evidence
```

## Current state

- Active phase: **P9 — Product CRUD and ownership**
- Active increment: **P9.4 — Owner/admin Product deletion**
- Approved CI runner: **Repository-scoped Gitea Runner 2.0.0 using the
  `ubuntu-22.04` label and Gitea's Ubuntu 22.04 Docker job image**
- Approved architecture: **Not yet decided**
- Approved authorization matrix: **D-05 approved — public registration/login and Product reads; authenticated User/Product rules use self/owner or admin access; public JSON cannot choose roles or ownership**
- Approved token approach: **D-06 approved — short-lived HS256 JWT, `JWT_SECRET` environment source, 15-minute expiry, Bearer response, no refresh/revocation in this phase**
- Approved MongoDB test approach: **Runner-managed MongoDB service container in
  Gitea CI and the same pinned image through Docker Compose locally**
- Bonus work allowed: **No**

Update this section only after the student approves a phase transition.

## Decision gates

These decisions affect later phases and must not be invented silently.

| ID | Decision | Needed before | Status |
|---|---|---|---|
| D-01 | Java version, Spring Boot version and Maven/Gradle based on repository constraints | P1 | APPROVED — Java 21 target, Spring Boot 4.1.0, Maven Wrapper |
| D-02 | Package name, artifact name and local run environment | P1 | APPROVED — `com.mfoteino.letsplay`, `lets-play`, Windows/PowerShell with `mvnw.cmd` |
| D-03 | Reproducible MongoDB testing strategy supported locally and in Gitea CI | P3 | APPROVED — runner-managed `mongo:8.0.26` service in CI and Docker Compose locally; environment-based URI; no Docker socket mounted into jobs |
| D-04 | Endpoint contract, PUT/PATCH policy and response shapes | P4 | APPROVED — `/users`, `/products` and `/auth/login`; PUT fully replaces client-writable fields and PATCH is omitted; POST returns 201, GET/PUT 200 and DELETE 204; list responses are arrays; errors use RFC 9457 Problem Details; request DTOs exclude role/ownership and responses exclude password data |
| D-05 | Authorization and ownership matrix | P6 | APPROVED — registration and login are public; Product reads are public; Product writes require the authenticated owner or admin; User reads/updates are self or admin; User listing is admin-only; public JSON cannot choose role/ownership; initial-admin bootstrap remains separate, opt-in and disabled by default; deletion consequences remain D-08 |
| D-06 | Token format, signing strategy, expiry and secret source | P6 | APPROVED — signed HS256 JWT; 15-minute expiry; `sub`, `role`, `iat` and `exp` claims; Bearer transport; secret comes from environment `JWT_SECRET`; no refresh token or revocation in P6 |
| D-07 | Local HTTPS profile and certificate-generation procedure | P10 | APPROVED — `https` profile on port 8443, PKCS#12 keystore supplied through environment variables, self-signed certificate for local testing |
| D-08 | User deletion/product ownership behavior | P8 | APPROVED — reject deletion with 409 while owned Products exist; delete only Users with no owned Products; no cascade or orphaning |

Record an approved decision in the relevant learning-log entry and update the
corresponding audit table. Do not create a separate architecture system unless
the project becomes complex enough to need one.

## Branch model

Use:

```text
short-lived branch -> small commits -> push -> CI -> PR -> approved merge -> main CI
```

Suggested branches are listed per phase. A phase may contain several small pushes.
Do not create a new branch for every push.

## Roadmap overview

| Phase | Outcome | Depends on | Primary requirements | Study modules |
|---|---|---|---|---|
| P0 | Repository facts and approved design decisions | None | All (analysis only) | S-01, S-02, S-03, S-11 |
| P1 | Minimal Spring Boot project builds and starts | P0, D-01, D-02 | REQ-O01 | S-01, S-03, S-10 |
| P2 | Gitea CI runs the same verification as local development | P1 | REQ-O02 | S-01, S-10, S-11 |
| P3 | MongoDB documents and repositories are tested reproducibly | P2, D-03 | REQ-F01, REQ-F02, REQ-Q01 | S-05, S-10 |
| P4 | API contracts, DTOs, validation and error envelope exist | P3, D-04 | REQ-F03, REQ-S02, REQ-E01 | S-02, S-04, S-06, S-07 |
| P5 | User creation stores only encoded passwords | P4 | REQ-S01, REQ-S03, REQ-S04 | S-06, S-08, S-10 |
| P6 | Login and token authentication work | P5, D-05, D-06 | REQ-A01, REQ-A02, REQ-A03 | S-08, S-09 |
| P7 | Security policy, roles and public product reads are enforced | P6 | REQ-A02, REQ-A03, REQ-F04, REQ-Q03 | S-09, S-10 |
| P8 | Secured User CRUD is complete | P7, D-08 | REQ-F01, REQ-E01 | S-04, S-07, S-09 |
| P9 | Product CRUD and ownership rules are complete | P8 | REQ-F02, REQ-F04, REQ-E01 | S-04, S-05, S-09 |
| P10 | HTTPS and security hardening are reproducible | P9, D-07 | REQ-S02–S05 | S-12 |
| P11 | Full audit suite and handoff documentation are verified | P10 | All mandatory | All relevant |
| B1 | CORS policy | P11 | BONUS-01 | S-09 |
| B2 | Authentication rate limiting | P11 | BONUS-02 | S-08, S-09 |

## Requirement traceability

This table prevents a requirement from disappearing between the exercise, a
phase, the curriculum and the audit. “Primary phase” is where the requirement is
completed; earlier phases may prepare supporting code.

| Requirement | Primary phase | Study modules | Audit evidence |
|---|---|---|---|
| REQ-F01 User CRUD | P8 | S-02, S-04, S-06, S-07, S-09 | AUD-02, AUD-07, AUD-08 |
| REQ-F02 Product CRUD | P9 | S-02, S-04, S-05, S-06, S-07, S-09 | AUD-03, AUD-07, AUD-08 |
| REQ-F03 REST conventions | P4, then P8/P9 | S-02, S-04 | AUD-02, AUD-03 |
| REQ-F04 Public Product GET | P7/P9 | S-02, S-09, S-10 | AUD-06 |
| REQ-A01 Token authentication | P6 | S-08, S-10 | AUD-04 |
| REQ-A02 Roles | P6/P7 | S-09, S-10 | AUD-05 |
| REQ-A03 Protected access | P7–P9 | S-09, S-10 | AUD-05 |
| REQ-E01 Expected error handling | P4, then P8/P9 | S-07, S-10 | AUD-07, AUD-08 |
| REQ-E02 No unhandled expected failures | P11 | S-07, S-10 | AUD-07, AUD-08 |
| REQ-O01 Auditor can run app | P11 | S-01, S-03, S-12 | AUD-01, AUD-12 |
| REQ-O02 CI per meaningful increment | P2 onward | S-10, S-11 | AUD-16 |
| REQ-S01 Password encoding | P5 | S-08, S-10 | AUD-09 |
| REQ-S02 Input validation | P4, then P8/P9 | S-06, S-07, S-10 | AUD-08 |
| REQ-S03 Sensitive-data protection | P4/P5, final P11 | S-06, S-08, S-10 | AUD-10 |
| REQ-S04 MongoDB injection prevention | P3, final P10 | S-05, S-06, S-10 | AUD-11 |
| REQ-S05 HTTPS | P10 | S-12 | AUD-12 |
| REQ-Q01 Data annotations | P3 | S-05 | AUD-13 |
| REQ-Q02 Controller annotations | P8/P9 | S-04 | AUD-13 |
| REQ-Q03 Security annotations | P7 | S-09 | AUD-15 |
| REQ-Q04 Validation annotations | P4 | S-06 | AUD-13 |
| REQ-Q05 `@Autowired` evidence | First appropriate injected constructor, final P11 | S-03 | AUD-14 |
| BONUS-01 CORS | B1 | S-09 | Bonus audit entry added only if implemented |
| BONUS-02 Rate limiting | B2 | S-08, S-09 | Bonus audit entry added only if implemented |

## Phase details

### P0 — Discovery and decisions

- Branch: none; read-only.
- Goal: replace assumptions with repository and environment facts.
- Inspect: files, `AGENTS.md`, Git status/history/remotes, Java, build tool,
  existing Spring configuration, workflows, Docker availability and test support.
- Produce: architecture proposal, endpoint proposal, authorization proposal,
  test strategy, CI strategy, refined increments and decision recommendations.
- Do not edit files, commit or push.
- Exit gate: student approves P1 scope and D-01/D-02; unresolved later decisions
  remain visibly OPEN.

### P1 — Project bootstrap

- Suggested branch: `chore/project-bootstrap`.
- This is the sole pre-CI bootstrap exception: each increment still requires
  passing local checks, an approved push and remote-ref verification, but remains
  `LOCALLY VERIFIED`. Do not claim a CI result before P2 creates the workflow.
- Suggested increments:
  - P1.1 minimal generated/build structure and wrapper;
  - P1.2 application-context smoke test;
  - P1.3 baseline operational README and documentation update.
- Local gate: clean build, tests pass, application starts under documented local
  assumptions.
- Exit gate: reviewed small commits merged; no secrets or machine-specific paths.

### P2 — Gitea CI foundation

- Suggested branch: `ci/gitea-actions`.
- Goal: run the wrapper-based verification command on pushes and pull requests.
- Confirm an available runner and supported Java environment before writing YAML.
- Keep CI independent of a manually installed developer MongoDB.
- From this phase onward, the normal increment definition of done requires a
  passing Gitea CI result.
- Exit gate: workflow passes on the feature branch, PR and `main`; the equivalent
  local command is documented.

### P3 — MongoDB persistence foundation

- Suggested branch: `feature/persistence-foundation`.
- Suggested increments:
  - P3.1 environment-based MongoDB configuration;
  - P3.2 User and Product documents with meaningful `@Document`, `@Id`, `@Field`;
  - P3.3 repositories, uniqueness behavior and reproducible repository tests.
- Do not expose documents through HTTP yet.
- Exit gate: persistence tests pass locally and in CI; no credentials are committed.

### P4 — HTTP contracts, DTOs and errors

- Suggested branch: `feature/api-contracts`.
- Goal: define request/response DTOs, validation, mapping and a consistent error
  response before public CRUD controllers grow.
- Decide endpoint paths, update semantics and status codes through D-04.
- P4.1 commit `650e6b3` passed feature-branch Gitea run 2009; P4.2 commit
  `825ac2b` passed feature-branch Gitea run 2011 with all 20 tests.
- Not-found behavior is deferred to the P8/P9 CRUD slices, where real resource
  lookups exist. Duplicate-registration conflict behavior is deferred to P5,
  where user creation and duplicate detection are introduced.
- Exit gate: malformed and invalid input has tested 4XX behavior; response models
  cannot serialize password fields.
- Exit-gate status: complete. PR #8 merged as `4333041`; merged-`main` Gitea run
  2014 passed.

### P5 — Safe user creation

- Suggested branch: `feature/secure-registration`.
- Goal: normalize email, reject duplicates, prevent client-selected privileged
  roles and encode passwords with `PasswordEncoder` before persistence.
- P5.1 adds only the encoder dependency, Spring bean and behavior test. It does
  not add a registration service, database write or HTTP endpoint.
- P5.1 commit `b7079c9` passed feature-branch Gitea run 2015 with all 21 tests.
- P5.2 lowercases valid emails with `Locale.ROOT` without trimming, assigns the
  fixed `user` role, encodes before document construction and translates both an
  early duplicate check and the final unique-index race into one safe exception.
- P5.2 commit `3f1b3fd` passed feature-branch Gitea run 2028 with all 25 tests.
- P5.3 exposes public `POST /users`, returns 201 with a safe response and
  `Location: /users/{id}`, and maps duplicate normalized email to a fixed RFC
  9457 409 response. Invalid or malformed bodies remain fixed 400 responses.
- P5.3 commit `d8fe9f1` passed feature-branch Gitea run 2031 for the exact
  pushed SHA.
- PR #9 merged the P5 branch into `main` as `4ac221e`; merged-main Gitea run
  2048 passed.
- Public registration always creates `user`; it cannot bootstrap an admin. The
  approved initial-admin design is a later, separate, opt-in environment-based
  bootstrap that is disabled by default, uses the same encoder, exposes no
  committed/logged secret and refuses to silently promote an existing user.
- D-05 and D-08 are approved. When web security is introduced, registration and
  login must remain explicitly public and covered by anonymous-access tests.
- Do not create an endpoint that can store a plaintext password, even temporarily.
- Exit gate: tests prove stored passwords are encoded and responses/logs never
  contain plaintext or encoded passwords.
- Feature-branch exit-gate status: satisfied. The documentation evidence update,
  pull-request workflow and merged-`main` workflow are complete; P5 is closed.

### P6 — Token authentication

- Suggested branch: `feature/token-authentication`.
- D-05 and D-06 are approved before implementation.
- P6.1: login DTO contract, credential verification and one safe
  invalid-credentials failure; HTTP 401 mapping is added with the endpoint later.
- P6.1 commit `f422c4a` passed feature-branch run 2050; PR #10 merged it into
  `main` as `0dd4f443`, and merged-main run 2052 passed.
- P6.2 adds only the conditional HS256 token encoder/service, 15-minute claims
  and signature/expiry tests. `/auth/login`, HTTP 401 mapping and filters remain
  P6.3 work.
- P6.2 commit `752d787` passed feature-branch Gitea run 2053.
- P6.3 adds the public `/auth/login` exchange, generic HTTP 401 mapping,
  stateless bearer-token verification and protected-request tests. Role and
  ownership authorization remain P7 work.
- P6.3 commit `58b6923` passed feature-branch Gitea run 2055.
- Exit gate: valid tokens authenticate; missing, malformed, invalid and expired
  tokens behave as documented without leaking secrets.

### P7 — Authorization policy

- Suggested branch: `feature/authorization`.
- Goal: implement the approved role/ownership matrix at request and method level.
- `GET /products` (and any approved single-product GET) must be anonymous.
- Registration and login must also be reachable anonymously if the approved design
  exposes them; this is an explicit exception to “authenticated APIs only.”
- Use `@EnableWebSecurity`, `@EnableMethodSecurity`, `@PermitAll`, `@PreAuthorize`
  and `@PostAuthorize` only in meaningful, tested locations.
- P7.1 adds the role-claim-to-authority converter, enables method security and
  verifies the approved 401/403, role and ownership behavior with a test-only
  probe. Real User/Product controller annotations remain P8/P9 work.
- P7.1 commit `c74ec96` passed Gitea feature-branch run 2058.
- Exit gate: 401/403/public-access tests pass and annotation evidence is recorded.

### P8 — User CRUD vertical slice

- Suggested branch: `feature/user-crud`.
- Implement controller -> service -> repository behavior with approved self/admin
  rules, DTOs and error handling.
- P8.1 adds `GET /users` for admins and `GET /users/{id}` for the subject or an
  admin, including safe 404 handling. User update/delete remain later P8 work.
- P8.1 commit `9fdf53e` passed Gitea feature-branch run 2060.
- P8.2 adds full-replacement `PUT /users/{id}` for the subject or an admin,
  preserving role/password data and translating duplicate emails to 409.
- P8.2 commit `6347cd3` passed Gitea feature-branch run 2062.
- P8.3 implements `DELETE /users/{id}` for the subject or an admin. It returns
  409 when the User owns Products and 204 only when no owned Products exist.
- P8.3 commit `7ec851c` passed Gitea feature-branch run 2094.
- D-08 keeps deletion explicit and non-cascading: owned Products block the User
  delete rather than being silently removed or orphaned.
- Exit gate: create/read/update/delete success and failure scenarios pass; password
  data is absent from every response.

### P9 — Product CRUD and ownership

- Suggested branch: `feature/product-crud`.
- Implement public reads and protected writes using authenticated ownership rather
  than trusting a client-provided `userId`.
- P9.1 adds anonymous `GET /products` and `GET /products/{id}` with safe 404
  handling. Product writes remain later P9 work.
- P9.1 commit `14d3f77` passed Gitea feature-branch run 2097.
- P9.2 adds authenticated `POST /products`; the owner comes from the JWT
  subject, never from request JSON. User and admin roles may create Products;
  anonymous callers receive 401 and invalid bodies receive 400.
- P9.2 commit `74fb877` passed Gitea feature-branch run 2099.
- P9.3 adds full-replacement `PUT /products/{id}` for the owner or an admin;
  ownership is checked before mutation and remains unchanged.
- P9.3 commit `23e0c4a` passed Gitea feature-branch run 2102.
- P9.4 adds owner/admin `DELETE /products/{id}` with 204 success, protected
  missing-resource handling and no cascading deletion.
- P9.4 commit `6a0ee99` passed Gitea feature-branch run 2104.
- Exit gate: CRUD, not-found, validation, owner/non-owner/admin and anonymous-read
  scenarios pass.

### P10 — HTTPS and hardening

- Suggested branch: `security/transport-hardening`.
- P10.1 added the local `https` profile, environment-supplied PKCS#12 keystore
  settings and reproducible certificate instructions.
- P10.1 commit `2441690` passed Gitea feature-branch run 2106; HTTPS behavior
  remains supported by the documented local manual smoke test.
- P10.2 completed the loopback-by-default bind, explicit `SERVER_ADDRESS`
  override and configuration evidence.
- P10.2 commit `68890e1` passed Gitea feature-branch run 2108.
- P10.3 keeps public routes available without `JWT_SECRET` while denying all
  protected routes instead of disabling security.
- P10.3 commit `e1728b8` passed Gitea feature-branch run 2110.
- P10.4 verifies the standard security response headers on both JWT-enabled and
  secretless filter chains without adding custom policy.
- P10.4 commit `d546012` passed Gitea feature-branch run 2112.
- P10.5 adds production-controller evidence that operator-like MongoDB input
  remains data and cannot become an operator.
- P10.5 commit `937ec83` passed Gitea feature-branch run 2114.
- P10.6 makes fail-safe unexpected-error response settings explicit and records
  the final P10 review of logs, error payloads, configuration and dependencies.
- P10.6 commit `622589b` passed Gitea feature-branch run 2116.
- Provide a local HTTPS profile and certificate-generation instructions without
  committing a private key or secret password.
- Review MongoDB input paths, logs, error payloads, configuration, dependency
  exposure and security headers.
- Exit gate: HTTPS is manually reproducible and documented; mandatory security
  requirements have test or manual evidence.

### P11 — Audit verification and handoff

- Suggested branch: `docs/audit-handoff` unless fixes require feature branches.
- P11.1 adds meaningful `@PermitAll` annotations to public registration and
  Product read methods without changing the approved request-level policy.
- P11.1 commit `36b0c6d` passed Gitea feature-branch run 2118.
- P11.2 reconciles stale audit rows with existing User, token and Product CI
  evidence; AUD-01 remains pending the clean-clone verification.
- P11.3 verifies the README startup procedure from a disposable clean clone;
  the packaged JAR returned HTTP 200 from `GET /products`.
- P11.4 finalizes the audit-handoff evidence for the feature branch. The only
  remaining gate is manual merge to `main` followed by successful `main` CI.
- P11.5 records PR #11 merged as `77ca051`; merged-main Gitea run 2125 passed.
- Run the complete automated suite and every manual scenario in
  `docs/AUDIT_PREP.md`.
- Finish README setup, environment, HTTPS, endpoint and Postman/curl instructions.
- Exit gate: satisfied. Every mandatory audit item is verified or audit-ready,
  PR #11 is merged to `main` as `77ca051`, merged-main CI run 2125 passed, and
  no unverified claim remains.

### B1/B2 — Bonus work

Begin only after P11. Treat CORS and rate limiting as separate branches, threat
models, tests and PRs. Bonus work must not destabilize mandatory behavior.

## Per-increment connection checklist

Before editing, write a short scope brief:

```text
Increment:
Requirement IDs:
Study modules:
Audit items:
Files expected to change:
Tests required:
Explicit non-goals:
```

After implementation, the matching learning-log entry must use the same IDs.
The audit-prep table then points to the real code and test evidence.

## Initial prompt for Codex in VS Code

```text
Read AGENTS.md and PLAN.md, then follow their linked documents. Start only with
P0.1, the read-only repository inspection. Do not edit files. Report repository
facts, unresolved decisions and the smallest proposed P1 increment, then wait for
my approval.
```
