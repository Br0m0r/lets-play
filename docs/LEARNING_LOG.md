# Let's Play — Learning Log

This is an append-only chronological record of work actually completed. Planned
work belongs in `../PLAN.md`; general theory belongs in `STUDY_GUIDE.md`.

## Rules

- Add one entry per coherent implementation increment, not per conversational turn.
- Use the same phase, requirement, study and audit IDs as the other documents.
- Record commands and results truthfully; do not invent successful output.
- Explain decisions in relation to the actual diff.
- Update the entry in the same commit as the implementation when practical.
- Do not try to record a commit's own hash inside that commit; Git already does so.
- Do not make a follow-up commit solely to record the preceding CI result. Record
  CI in the PR summary or next meaningful entry.
- Never paste secrets, tokens, passwords or sensitive logs.

## Entry template

Copy this section for each completed increment.

```markdown
## YYYY-MM-DD — P?.? — Short title

- Branch:
- Proposed/approved commit message:
- Requirement IDs:
- Study modules:
- Audit items:
- Status: IN PROGRESS | LOCALLY VERIFIED | CI VERIFIED | MERGED

### Goal and non-goals

What small outcome was targeted? What was deliberately left for later?

### Before implementation

- Repository state inspected:
- Concepts studied:
- Student understanding questions and answers:
- Design approved:

### Files changed

| File | Change | Why |
|---|---|---|

### Implementation and execution flow

Explain what the code does and trace the relevant call flow.

### Design reasoning

- Why this approach:
- Alternatives considered:
- Trade-offs:
- Go comparison, if genuinely useful:

### Java, Spring and annotations

Describe only concepts and annotations introduced or materially practised here.

### Verification

| Command/test | Expected | Actual result |
|---|---|---|

Include positive and negative cases. Link or name relevant test classes.

### Security review

Input trust boundaries, sensitive data, authentication/authorization impact,
query safety, logging and configuration concerns.

### Problems and diagnosis

What failed, how it was investigated and why the final correction works.

### Audit explanation practice

- Question:
- Student's explanation:
- Correction or missing detail:

### Remaining work

List only work intentionally deferred to named future phases.
```

## Entries

## 2026-07-14 — P1.1 — Minimal Spring Boot project bootstrap

- Branch: `chore/project-bootstrap`
- Proposed/approved commit message: `chore: bootstrap Spring Boot project`
- Requirement IDs: REQ-O01
- Study modules: S-01, S-03
- Audit items: AUD-01
- Status: LOCALLY VERIFIED

### Goal and non-goals

Create the smallest wrapper-based Spring Boot application that builds, packages
and starts. Controllers, tests, persistence, security, DTOs, CI and operational
README instructions remain outside P1.1.

### Before implementation

- Repository state inspected: clean `chore/project-bootstrap` at the approved
  initial documentation baseline.
- Concepts studied: Maven Wrapper versus global Maven; Maven coordinates versus
  Java packages; `@SpringBootApplication` versus the `SpringApplication.run` call.
- Student understanding questions and answers: the wrapper command and application
  startup role were identified, then corrected to `.\mvnw.cmd` and the distinction
  between configuration/auto-configuration and the call that starts the app.
- Design approved: Java 21 target, Spring Boot 4.1.0, Maven Wrapper,
  `com.mfoteino.letsplay`, artifact `lets-play` and a minimal web application.

### Files changed

| File | Change | Why |
|---|---|---|
| `pom.xml` | Adds approved coordinates, Java target, Web MVC/test starters and Boot plugin | Define a reproducible executable build |
| `mvnw`, `mvnw.cmd`, `.mvn/wrapper/maven-wrapper.properties` | Adds the Initializr-generated Maven Wrapper using Maven 3.9.16 | Build without global Maven |
| `.gitattributes` | Pins wrapper script line endings | Keep wrapper scripts usable across Windows and Unix |
| `src/main/java/com/mfoteino/letsplay/LetsPlayApplication.java` | Adds the configuration root and `main` entry point | Start the Spring application context |
| `docs/STUDY_GUIDE.md` | Expands S-01/S-03 and marks them introduced | Record concepts used in this increment |
| `docs/LEARNING_LOG.md` | Records P1.1 scope and actual evidence | Preserve the audit explanation trail |
| `docs/AUDIT_PREP.md` | Marks startup evidence partial | Avoid claiming an HTTP response before one exists |

### Implementation and execution flow

On Windows, `mvnw.cmd` obtains the pinned Maven distribution. Maven reads
`pom.xml`, compiles `LetsPlayApplication` for Java 21 and the Boot plugin repackages
the JAR with its runtime dependencies. Running the JAR enters `main`, which calls
`SpringApplication.run`; Boot creates the application context and auto-configures
Spring MVC and embedded Tomcat because the Web MVC starter is present.

### Design reasoning

- Why this approach: it is the smallest executable foundation for the required
  REST API and works without a global Maven installation.
- Alternatives considered: Gradle was unnecessary because the curriculum and
  approved D-01 select Maven; targeting installed Java 26 would reduce auditor and
  CI portability compared with the approved Java 21 target.
- Trade-offs: the Web MVC test starter is declared now for P1.2, but P1.1
  intentionally contains no test source.
- Go comparison: Maven coordinates/dependencies overlap with `go.mod`, while the
  plugin lifecycle and wrapper add build-tool behavior normally handled separately
  in a Go repository.

### Java, Spring and annotations

`@SpringBootApplication` identifies the configuration root, enables component
scanning below `com.mfoteino.letsplay` and enables Boot auto-configuration.
`SpringApplication.run` actually starts and returns the application context.

### Verification

| Command/test | Expected | Actual result |
|---|---|---|
| First `.\mvnw.cmd clean verify` | Resolve dependencies and build | Maven logged `BUILD SUCCESS` in 1:47, but the surrounding command timed out with exit 124 after 121 seconds |
| Second `.\mvnw.cmd clean verify` | Cached build exits successfully | Exit 0; `BUILD SUCCESS`; one Java source compiled with `release 21`; no tests existed |
| Controlled `java -jar target/lets-play-0.0.1-SNAPSHOT.jar` startup | Application context and web server start | Exit-check script observed Tomcat on HTTP port 8080 and `Started LetsPlayApplication` in 0.879 seconds using Java 26.0.1, then stopped the launched PID |
| Post-start process/port check | No verification process remains | Launched PID absent and no listener on port 8080 |

### Security review

No request input, credentials, tokens, database configuration or sensitive
response model exists. Only the two dependencies needed for the imminent MVC
application and its tests were introduced. Generated build output remains ignored.

### Problems and diagnosis

The first build downloaded the Maven/Spring dependency graph and exceeded the
outer command timeout even though Maven reached `BUILD SUCCESS`. Re-running with
the populated cache produced an unambiguous exit code 0. No build defect was
hidden or treated as verified solely from the timed-out command.

### Audit explanation practice

- Question: What starts the application, and what does the annotation do?
- Student's explanation: `@SpringBootApplication` starts the app.
- Correction or missing detail: `main` calls `SpringApplication.run` to start it;
  the annotation supplies the configuration root, scanning and auto-configuration.

### Remaining work

- P1.2 adds and verifies the application-context smoke test.
- P1.3 documents the baseline build/run procedure.
- P2 adds Gitea CI; no workflow exists yet.

## 2026-07-14 — P1.2 — Application-context smoke test

- Branch: `chore/project-bootstrap`
- Proposed/approved commit message: `test: add application context smoke test`
- Requirement IDs: REQ-O01
- Study modules: S-03, S-10
- Audit items: AUD-01
- Status: LOCALLY VERIFIED

### Goal and non-goals

Add one repeatable test proving that Spring Boot can create the current application
context. This increment does not start a real server, call an endpoint, use mocks,
connect to MongoDB or test business/security behavior.

### Before implementation

- Repository state inspected: clean and synchronized
  `chore/project-bootstrap` after the remotely verified P1.1 commits.
- Concepts studied: Spring beans, JUnit Jupiter test discovery,
  `@SpringBootTest`, context failures and mock versus real web environments.
- Student understanding questions and answers: asked what a bean is and correctly
  identified that the default smoke test does not prove port 8080 is listening.
  A bean was explained as a Java object created and managed by Spring.
- Design approved: one default `@SpringBootTest` with an empty `@Test` method,
  using the existing test starter and no additional dependency.

### Files changed

| File | Change | Why |
|---|---|---|
| `src/test/java/com/mfoteino/letsplay/LetsPlayApplicationTests.java` | Adds the context smoke test | Fail the build when the application context cannot be created |
| `PLAN.md` | Advances the active increment to P1.2 | Keep execution state accurate |
| `docs/STUDY_GUIDE.md` | Introduces S-10 and corrects JUnit 5 to the resolved JUnit Jupiter stack | Teach the technology actually used by Boot 4.1.0 |
| `docs/LEARNING_LOG.md` | Records P1.2 scope, reasoning and results | Preserve chronological evidence |
| `docs/AUDIT_PREP.md` | Adds the passing smoke-test evidence to AUD-01 | Connect startup configuration to a repeatable check |

### Implementation and execution flow

Maven Surefire discovers the package-private method through JUnit Jupiter's
`@Test`. Before the method runs, `@SpringBootTest` locates
`LetsPlayApplication`, creates a mock web application context through Spring Boot
and initializes its beans. An exception during that preparation fails the test.
The empty method adds no second behavior assertion.

### Design reasoning

- Why this approach: it is the smallest automated regression check for the P1.1
  application configuration.
- Alternatives considered: `RANDOM_PORT` would start a real server but duplicates
  P1.1 startup evidence without an endpoint to call; Mockito is unnecessary
  because no collaborator is isolated.
- Trade-offs: a full context is broader and slower than a unit test, but at this
  stage there is no smaller application component with behavior to unit-test.
- Go comparison: the closest equivalent is testing that application assembly
  completes without returning an error; it does not replace handler unit tests.

### Java, Spring and annotations

JUnit Jupiter 6.0.3 is supplied transitively by Spring Boot 4.1.0's test starter.
`@Test` marks the method for discovery. `@SpringBootTest` integrates JUnit with
Spring Boot and uses `WebEnvironment.MOCK` by default, so no real web server port
is opened.

### Verification

| Command/test | Expected | Actual result |
|---|---|---|
| `.\mvnw.cmd dependency:tree "-Dincludes=org.junit.jupiter:*"` | Identify the project-resolved JUnit version | Exit 0; resolved `org.junit.jupiter:junit-jupiter:6.0.3` through the Boot test starter |
| `.\mvnw.cmd clean verify` | Compile, run one smoke test and package | Exit 0; `BUILD SUCCESS`; tests run: 1, failures: 0, errors: 0, skipped: 0 |
| Surefire report review | Persist the same test totals | `LetsPlayApplicationTests`: 1 test in 1.077 seconds with no failures/errors/skips |
| Port check after the test | Default mock environment leaves no HTTP listener | No listener on port 8080 |

### Security review

The test contains no credentials, request data, response data or logs of sensitive
values. It proves only context creation and makes no security or authorization
claim. No production dependency was added.

### Problems and diagnosis

The successful test emitted a Mockito dynamic-agent warning on Java 26 even though
no mock is used; Mockito is present through the approved test starter. This is not
a test failure. Adding agent configuration would expand P1.2 without testing its
goal, so the warning is recorded for later test-infrastructure review rather than
silenced.

### Audit explanation practice

- Question: What is a bean, and does this test prove the server is listening?
- Student's explanation: asked for the bean concept and said the port is not proven.
- Correction or missing detail: a bean is a Java object whose creation/lifecycle
  Spring manages; missing required beans fail context preparation. The default
  mock environment does not start the embedded server.

### Remaining work

- P1.3 documents the baseline build/run procedure.
- AUD-01 remains partial until an application response is implemented and the
  auditor-facing procedure is executed.
- P2 adds the first Gitea CI workflow and investigates runner availability.

## 2026-07-14 — P1.3 — Baseline operational README

- Branch: `chore/project-bootstrap`
- Proposed/approved commit message: `docs: add baseline run instructions`
- Requirement IDs: REQ-O01
- Study modules: S-01, S-03, S-10
- Audit items: AUD-01
- Status: LOCALLY VERIFIED

### Goal and non-goals

Give an auditor an accurate Windows/PowerShell procedure to inspect Java, build,
test and start the P1 application. This increment does not invent an endpoint or
document future MongoDB, authentication, HTTPS or CI behavior as available.

### Before implementation

- Repository state inspected: clean and synchronized
  `chore/project-bootstrap` after the remotely verified P1.2 commit; no README
  existed.
- Concepts studied: operational documentation as a reproducible contract,
  prerequisites versus wrapper-owned tooling and application responses versus
  framework-generated responses.
- Student understanding questions and answers: correctly explained that global
  Maven is unnecessary and that `/` cannot prove an application endpoint exists
  while there is no application controller.
- Design approved: document the Java/Maven Wrapper build, packaged-JAR startup,
  current limitations/configuration and links to the owning project documents.

### Files changed

| File | Change | Why |
|---|---|---|
| `README.md` | Adds prerequisites, clone/build/test/run commands, expected evidence, limitations and document links | Provide the P1 auditor workflow without overstating functionality |
| `PLAN.md` | Advances the active increment to P1.3 | Keep phase execution state accurate |
| `docs/LEARNING_LOG.md` | Records P1.3 decisions and actual command results | Preserve reproducible implementation evidence |
| `docs/AUDIT_PREP.md` | Points AUD-01 to the README and executed P1 procedure | Keep the remaining endpoint gap visible |

### Implementation and execution flow

The auditor checks Java, uses the repository's `mvnw.cmd` to clean, compile, run
the context smoke test and package the executable JAR, then launches that JAR with
`java -jar`. The Boot plugin's repackaged archive contains the runtime dependencies;
`main` creates the context and embedded Tomcat listens on port 8080 until the
operator stops the process.

### Design reasoning

- Why this approach: it documents only the Windows/PowerShell environment selected
  by D-02 and the commands exercised in this phase.
- Alternatives considered: documenting a global Maven installation would defeat
  the wrapper; curl/Postman examples would imply an endpoint that does not exist.
- Trade-offs: the baseline README explicitly defers most final README sections;
  later phases must extend the owning sections as real behavior is verified.
- Go comparison: the wrapper command fills the role of a reproducible project
  build entry point, while the executable Boot JAR is the runnable artifact.

### Java, Spring and annotations

No annotation or production Java behavior changed. The README distinguishes the
Java 21 compilation target from the Java 26.0.1 runtime used for local verification
and explains that `mvnw.cmd` removes the global Maven prerequisite.

### Verification

| Command/test | Expected | Actual result |
|---|---|---|
| `.\mvnw.cmd clean verify` | Execute the documented clean build and smoke test | Exit 0; `BUILD SUCCESS`; 1 test, 0 failures, 0 errors, 0 skipped |
| Controlled launch equivalent to `java -jar .\target\lets-play-0.0.1-SNAPSHOT.jar` | Observe the two README readiness messages | Exit 0; Tomcat reported port 8080 and `Started LetsPlayApplication` in 0.819 seconds |
| Post-launch PID/port check | Verification process is fully stopped | Exit 0; launched PID absent and port 8080 had no listener |

### Security review

The README includes no credentials, tokens, connection strings or machine-specific
absolute paths. It states that P1 has no required environment variables and warns
against adding secrets. It makes no authentication, HTTPS or production-readiness
claim.

### Problems and diagnosis

Two auxiliary startup scripts produced inconclusive cleanup assertions: an
instantaneous `Get-NetTCPConnection` query missed the newly started listener, and
a custom TCP poll briefly reported reachability after shutdown even though a
follow-up OS check found no process/listener. A third optional local HTTP probe
could not load `System.Net.Http.HttpClient` in this PowerShell environment. These
probes were removed from the acceptance command rather than hidden. The final
controlled start returned exit 0 from the documented readiness checks, followed
by a separate exit-0 PID/listener cleanup check.

The existing non-failing Mockito dynamic-agent warning on Java 26 also appeared
during `clean verify`; its status and deferral remain documented in P1.2.

### Audit explanation practice

- Question: Does the auditor need Maven, and does `/` prove an endpoint exists?
- Student's explanation: no global Maven is needed; no application controller
  exists, so a framework response does not prove an application endpoint.
- Correction or missing detail: none for these two distinctions.

### Remaining work

- AUD-01 remains partial until an application endpoint can be called and the final
  clean-setup procedure is executed in P11.
- P2 adds and verifies Gitea CI and documents its local-equivalent command.
- Later phases add environment, MongoDB, HTTPS, authentication, endpoint and manual
  request instructions to the README only after those behaviors exist.

## 2026-07-14 — P2.1 — Gitea verification workflow

- Branch: `ci/gitea-actions`
- Proposed/approved commit message: `ci: add Gitea verification workflow`
  (proposed; commit not yet approved)
- Requirement IDs: REQ-O02
- Study modules: S-01, S-10, S-11
- Audit items: AUD-16
- Status: LOCALLY VERIFIED

### Goal and non-goals

Configure the smallest Gitea Actions job that runs the repository's Maven
verification on pushes and pull requests with Java 21. MongoDB, application
behavior, dependencies, workflow secrets, runner services and cache optimization
remain outside P2.1.

### Before implementation

- Repository state inspected: clean and synchronized `main` at merge commit
  `2c948a2`; no `.gitea/workflows` directory existed; Unix `mvnw` was recorded as
  non-executable mode `100644`.
- Runner capability inspected: Docker reported Linux mode; `hello-world`, Alpine
  3.22 and `gitea/runner-images:ubuntu-22.04` executed successfully through WSL 2.
  Repository runner `lets-play-docker` registered as Gitea Runner 2.0.0 and showed
  `Idle` with label `ubuntu-22.04`.
- Concepts studied: workflow versus runner, label matching, Docker job isolation,
  Java/Maven version pinning and local/CI command parity.
- Student understanding questions and answers: correctly identified that
  `runs-on` selects a runner label and that Java 21 is selected for consistency;
  learned that the Linux equivalent of `.\mvnw.cmd clean verify` is
  `./mvnw clean verify`.
- Design approved: one push/pull-request workflow using the verified Docker runner,
  Temurin Java 21 and the existing Maven Wrapper.

### Files changed

| File | Change | Why |
|---|---|---|
| `.gitea/workflows/verify.yml` | Adds checkout, Java 21 setup and Maven verification for push/PR events | Make the local verification lifecycle reproducible in Gitea |
| `mvnw` | Records Unix executable mode | Allow the Linux job container to invoke the wrapper directly |
| `PLAN.md` | Advances current state to P2.1 and records the verified runner capability | Keep sequencing and infrastructure facts accurate |
| `README.md` | Documents the CI command and its Windows equivalent | Give developers and auditors one reproducible verification contract |
| `docs/STUDY_GUIDE.md` | Introduces S-11 with repository-specific CI notes | Connect runner/workflow concepts to the implementation |
| `docs/LEARNING_LOG.md` | Records approved scope and local evidence | Preserve the chronological explanation trail |
| `docs/AUDIT_PREP.md` | Marks AUD-16 partial with remaining remote evidence explicit | Avoid claiming CI before a workflow has run |

### Implementation and execution flow

A push or pull-request event creates the `verify` job. Gitea matches
`runs-on: ubuntu-22.04` to the repository runner. That runner starts the mapped
Ubuntu 22.04 Docker job image. Checkout places the selected commit in the job
workspace, setup-java selects Temurin 21, and the executable Unix wrapper launches
Maven 3.9.16 to clean, compile, test and package the application.

### Design reasoning

- Why this approach: it uses the already verified repository-scoped runner and
  runs the same Maven lifecycle locally and remotely with an explicit Java target.
- Alternatives considered: Windows host mode would expose the host account and
  use its Java 26 installation; running the runner itself inside Docker would add
  Docker-socket and configuration complexity without improving this first job.
- Trade-offs: checkout and setup-java depend on action/JDK downloads, which only
  the first real Gitea run can verify. Docker isolation is safer than host mode but
  is not a complete security boundary.
- Go comparison: the workflow plays the same orchestration role as CI running
  `go test ./...`; the project wrapper additionally pins Maven itself.

### Java, Spring and annotations

No Java source, Spring behavior, annotation or dependency changed. Java 21 is
selected independently in CI while Maven continues to compile with `release 21`.

### Verification

| Command/test | Expected | Actual result |
|---|---|---|
| `docker info --format '{{.OSType}}'` | Confirm Linux-container engine | Reported `linux` |
| `docker run --rm docker.io/gitea/runner-images:ubuntu-22.04 uname -a` | Confirm selected job image executes | Exit 0; reported x86-64 Linux on WSL 2 |
| Gitea repository runner page | Confirm exact runner match | `lets-play-docker`, v2.0.0, Repository, `Idle`, label `ubuntu-22.04` |
| `.\mvnw.cmd clean verify` | Run the local CI-equivalent lifecycle | Exit 0; `BUILD SUCCESS`; 1 test, 0 failures, 0 errors, 0 skipped |
| Feature-branch workflow run 1976 | Prove remote push event, label matching, checkout and verification | `failure`; the repository runner and Docker job started, but checkout omitted the Gitea `/git` URL prefix and received repository not found |
| Feature-branch workflow run 1977 | Test checkout's `github-server-url` input | `failure`; checkout ignored the input and again fetched the URL without `/git` |
| Job-equivalent `GIT_CONFIG_*` URL rewrite plus `git ls-remote` | Prove the incorrect checkout URL resolves through `/git` without changing credentials | Exit 0; returned remote branch hash `db07c717492b1048a0d72624589bf17d8a41c3f9` |
| URL-rewrite feature-branch/PR/`main` workflows | Prove the complete remote job behavior | Not run yet; the job-scoped Git URL rewrite requires review, commit and push approval |

### Security review

The runner is scoped to this repository and jobs run in disposable Docker
containers. The workflow defines no secrets and does not mount the Docker socket
or personal directories into job containers. The registration token and `.runner`
credential remain outside the repository. Untrusted workflow changes still require
review because a runner executes repository-controlled commands.

### Problems and diagnosis

The first sandboxed local wrapper invocation failed before Maven because the
restricted process could not use the Maven cache outside the workspace. Re-running
the unchanged command with access to the existing user cache reached Maven and
completed successfully. No build or test failure was hidden.

The first Gitea push created run 1976 and correctly matched
`lets-play-docker`, proving the event, workflow discovery, label and Docker image.
Checkout constructed `https://platform.zone01.gr/mfoteino/lets-play`, which does
not include this instance's `/git` deployment prefix, and failed after three fetch
attempts. Run 1977 showed that checkout ignored its `github-server-url` input in
this subpath-hosted Gitea environment and repeated the same fetch failure.

The next correction uses Git's job-scoped `url.<base>.insteadOf` configuration to
rewrite exactly `https://platform.zone01.gr/mfoteino/lets-play` to the real
`https://platform.zone01.gr/git/mfoteino/lets-play` location. This preserves the
checkout action's automatic masked token handling and does not add a workflow
secret. A new run is required to verify the workaround.

### Audit explanation practice

- Question: What does `runs-on` select, why pin Java 21, and what command does the
  Linux job run?
- Student's explanation: it selects a runner label; Java is pinned for consistency;
  the Linux command was initially unknown.
- Correction or missing detail: the label is mapped by the runner to a Docker job
  image; setup-java makes the runtime reproducible; Linux uses
  `./mvnw clean verify`.

### Remaining work

- Review the diff and approve the proposed commit.
- Push only after separate approval and verify the feature-branch Gitea run.
- Open a PR only after approval, verify its workflow, merge only after approval and
  verify the resulting `main` workflow before closing P2.

## 2026-07-14 — P2.2 — Maven dependency caching

- Branch: `ci/maven-cache`
- Proposed/approved commit message: `ci: cache Maven dependencies in Gitea Actions`
- Requirement IDs: REQ-O02
- Study modules: S-01, S-10, S-11
- Audit items: AUD-16
- Status: LOCALLY VERIFIED

### Goal and non-goals

Use `actions/setup-java`'s Maven dependency cache to reduce repeated downloads in
the disposable Docker jobs while keeping the complete `clean verify` lifecycle.
Application behavior, Java dependencies, build outputs, tests, runner credentials
and custom cache infrastructure remain outside P2.2.

### Before implementation

- `main` was clean at merge commit `0b666c2`, which contains the verified P2.1
  workflow and its narrow Gitea subpath checkout correction.
- Corrected feature run 1980, pull-request run 1981 and merged-`main` run 1982 all
  passed. Run 1982 selected Temurin Java 21.0.11, reported `BUILD SUCCESS` and ran
  1 test with no failures or errors.
- Run 1982 spent about 68 seconds in Maven while the context test itself took
  about 1.2 seconds. Local verification took about 3 seconds because the local
  Maven repository was already populated.
- The runner's generated default configuration reported its cache server enabled,
  with automatic host detection, a random free port and the default cache data
  directory. Remote execution is still required to prove that the Docker job can
  restore and save through that service.
- Student understanding questions and answers: correctly explained that caching
  does not skip tests and that a changed `pom.xml` should not blindly reuse the
  same cache key; learned that a miss downloads dependencies normally, runs the
  complete build and saves dependencies only after success.
- Approved design: add only `cache: maven` to the existing setup-java step, retain
  `./mvnw clean verify`, and document the cache boundary and pending evidence.

### Files changed

| File | Change | Why |
|---|---|---|
| `.gitea/workflows/verify.yml` | Enables setup-java's Maven dependency cache | Reuse downloaded dependencies between disposable CI jobs |
| `PLAN.md` | Sets P2.2 as the active increment | Keep the current scope visible |
| `README.md` | Explains hit, miss, key and build behavior | Prevent the cache from being mistaken for skipped verification |
| `docs/STUDY_GUIDE.md` | Adds repository-specific cache notes | Connect the optimization to CI correctness and security |
| `docs/LEARNING_LOG.md` | Records scope, reasoning and actual evidence | Preserve an append-only implementation history |
| `docs/AUDIT_PREP.md` | Records the completed P2.1 CI chain and pending P2.2 proof | Separate proven CI behavior from the new unverified cache behavior |

### Implementation and execution flow

Checkout still selects the commit and setup-java still selects Temurin Java 21.
The setup-java action now attempts to restore Maven dependencies using a key based
on the platform, package manager and `pom.xml` hash. Maven always runs
`./mvnw clean verify`. A miss therefore downloads dependencies and continues; a
successful job then saves dependencies for a later matching key. A hit restores
dependencies before the same full Maven lifecycle.

### Design reasoning

- Why this approach: setup-java already owns JDK setup and provides Maven-aware
  caching with one explicit input, so no second cache action or hand-written path
  and key policy is required.
- Alternative considered: manually configure `actions/cache`; rejected for this
  increment because it adds configuration without a current behavior need.
- Trade-offs: the first matching run is still a miss, changed `pom.xml` content
  selects another key, and the runner cache service must be reachable. Cache loss
  affects duration, not the correctness contract.
- The cache does not include `target/`, skip Maven phases, skip tests or change the
  packaged application. `clean` still deletes generated build output each time.

### Java, Spring and annotations

No Java source, Spring behavior, annotation, dependency or compilation target
changed. The existing context smoke test remains the only test in this increment.

### Verification

| Command/test | Expected | Actual result |
|---|---|---|
| P2.1 feature workflow run 1980 | Verify corrected push workflow | Passed with Java 21 and 1 successful test |
| P2.1 pull-request workflow run 1981 | Verify PR event | Passed |
| P2.1 merged-`main` workflow run 1982 | Verify merge result on `main` | Passed; Maven took about 68 seconds and the test about 1.2 seconds |
| `gitea-runner.exe generate-config` | Inspect runner cache capability without changing it | Reported cache enabled by default with automatic host/port selection |
| `.\mvnw.cmd clean verify` | Verify the unchanged local lifecycle after the YAML edit | Exit 0; `BUILD SUCCESS`; 1 test, 0 failures, 0 errors, 0 skipped; Maven time 3.356 seconds |
| P2.2 feature/PR/`main` workflows | Prove cache miss/save/restore and unchanged verification remotely | Not run; requires approved commit, push, PR and merge workflow sequence |

### Security review

No credential, token, connection string or workflow secret was added. The cache
input targets Maven dependencies; it does not configure `settings.xml`, runner
credentials or build output for caching. The `pom.xml` hash changes the primary
key when declared dependencies change. Remote logs must still be reviewed to
confirm exactly what the Gitea runner saved and restored.

### Problems and diagnosis

No implementation or local build failure occurred. The optimization follows a
measured CI bottleneck: the test is fast, while a fresh Docker job repeatedly
downloads the same Maven artifacts because its local repository starts empty.

### Audit explanation practice

- Question: Does dependency caching skip tests, what happens on a miss, and why
  does `pom.xml` influence the key?
- Student's explanation: caching does not skip tests and changed dependencies
  should not reuse the same key blindly; cache-miss behavior was initially
  unknown.
- Correction or missing detail: on a miss, Maven downloads normally, the full
  build runs, and the successful job saves dependencies for a later matching run.

### Remaining work

- Review this diff and approve the proposed commit.
- Push only after separate approval and inspect the feature run for a cache miss
  followed by a successful save.
- Open a PR only after approval and inspect its run for a cache restore.
- Merge only after approval, verify the resulting `main` run, then close P2 or
  correct any failure before proceeding.

## 2026-07-15 — P3.1 — Environment-based MongoDB configuration

- Branch: `feature/persistence-foundation`
- Proposed commit message: `feat(persistence): add MongoDB connection foundation`
- Requirement IDs: REQ-F01, REQ-F02, REQ-S04, REQ-O02
- Study modules: S-05, S-10, S-11
- Audit items: AUD-11, AUD-14, AUD-16
- Status: CI VERIFIED

### Goal and non-goals

Make one pinned MongoDB version reproducible through Docker Compose locally and a
runner-managed Gitea service container in CI. Configure Spring through an
environment-based URI and prove a real connection with a literal ping command.
User/Product documents, repositories, indexes, CRUD, controllers, credentials,
persistent volumes, Testcontainers and Docker-socket access remain outside P3.1.

### Before implementation and approved decision

- `main` was clean at merge commit `75ed1f8`. P2.2 feature run 1983 saved a roughly
  52 MB Maven dependency cache after a miss; PR run 1984 and merged-`main` run 1985
  restored it and passed, with Maven taking about 3 seconds on the restore runs.
- D-03 was approved as the same pinned `mongo:8.0.26` image under local Compose and
  a runner-managed Gitea service container. `MONGODB_URI` supplies the environment
  difference: `localhost` locally and `mongodb` on the CI job network.
- A Testcontainers design was considered but not selected because the current
  Docker job deliberately has no Docker socket. The service-container design lets
  the job connect to MongoDB without granting workflow code control of the
  runner's Docker engine.
- Student understanding: correctly identified that the Mongo image is test/local
  infrastructure rather than JAR content, and that ping proves a live connection
  rather than CRUD. The Docker socket was clarified as an engine-administration
  interface that can create privileged containers and mount host paths.

### Files changed

| File | Change | Why |
|---|---|---|
| `pom.xml` | Adds Boot-managed Spring Data MongoDB starter | Supply MongoDB auto-configuration, driver and Spring Data API |
| `src/main/resources/application.properties` | Reads `MONGODB_URI` with a localhost fallback | Keep one artifact configurable across local and CI environments |
| `compose.yaml` | Defines pinned, loopback-only, disposable MongoDB with a health check | Make local setup repeatable without a manual database install |
| `.gitea/workflows/verify.yml` | Defines the same Mongo image as a service and supplies its internal URI | Give CI a runner-managed real database without a Docker-socket mount |
| `MongoConnectionIntegrationTests` | Constructor-injects `MongoTemplate` and asserts MongoDB ping returns `ok: 1.0` | Prove Spring, driver, configuration and real connectivity together |
| `PLAN.md` | Activates P3.1 and records approved D-03 | Keep the current scope and decision visible |
| `README.md` | Documents local Mongo start/test/stop and configuration | Make the verified setup reproducible by a student or auditor |
| `docs/STUDY_GUIDE.md` | Adds P3.1 MongoDB, integration-test and socket-safety notes | Connect concepts to the repository's actual implementation |
| `docs/LEARNING_LOG.md` | Records approved scope, reasoning and observed checks | Preserve the chronological learning trail |
| `docs/AUDIT_PREP.md` | Records partial Mongo safety and local/CI injection evidence | Separate proven connectivity from still-pending CRUD/query safety |

### Implementation and execution flow

Spring Boot reads `spring.mongodb.uri`. The property delegates to `MONGODB_URI`
when present and otherwise uses the local development database. Compose publishes
MongoDB only on `127.0.0.1:27017`; CI instead resolves the service key `mongodb`
inside the job network. `MongoConnectionIntegrationTests` loads the Spring context,
receives its final `MongoTemplate` dependency through an `@Autowired` constructor,
sends `{ ping: 1 }` and asserts the returned `ok` value.

### Security and evidence boundary

No credential, secret, production URI, persistent data volume or Docker socket was
added. The unauthenticated local service is bound to loopback and the CI service is
internal to the job network; neither configuration is a production design. The
test uses a fixed command and accepts no client input. This proves connectivity
only: repository-derived queries, indexes, CRUD and injection resistance remain
for later P3 increments.

### Verification

| Command/test | Expected | Actual result |
|---|---|---|
| `docker compose config` | Validate Compose and loopback port mapping | Exit 0; resolved `127.0.0.1:27017`, pinned image and health check |
| `docker compose up --detach --wait` | Start MongoDB and wait for readiness | Exit 0; `lets-play-mongodb-1` reported `Healthy` |
| `MONGODB_URI=... .\mvnw.cmd clean verify` | Build and run context plus real connection tests | Exit 0; `BUILD SUCCESS`; 2 tests, 0 failures, 0 errors, 0 skipped; Maven time 11.036 seconds |
| `MongoConnectionIntegrationTests` | Receive MongoDB ping success through injected `MongoTemplate` | Passed; returned numeric `ok` equal to `1.0` |
| `docker compose down` | Remove temporary container and network | Exit 0; container and `lets-play_default` network removed |
| P3.1 feature workflow run 1997 | Prove service support, hostname resolution and ping in Gitea | Passed on runner `lets-play-docker`; created `mongo:8.0.26` on the job network; 2 tests passed; `BUILD SUCCESS`; Maven time 1:50 |
| P3.1 Maven dependency cache | Handle the expected new key after `pom.xml` changed | Cache miss; successful run saved a new roughly 58 MB cache |

### Problems and diagnosis

The first combined Compose start exceeded its two-minute command limit while the
Mongo image was still downloading. Inspection showed that no container or complete
image existed. A separate `docker compose pull mongodb` completed in 73.8 seconds;
the following start reached healthy state immediately. This was initial image
download time, not a Maven or integration-test failure.

### Remaining work

- Review, commit and push this remote-evidence update only after approval.
- Open a pull request only after separate approval, verify its workflow, merge
  only after approval and verify the resulting `main` workflow before P3.2.

## 2026-07-15 — P3.2 — User and Product MongoDB documents

- Branch: `feature/persistence-foundation`
- Proposed commit message: `feat(persistence): add MongoDB domain documents`
- Requirement IDs: REQ-F01, REQ-F02, REQ-Q01, REQ-O02
- Study modules: S-05, S-10
- Audit items: AUD-11, AUD-13, AUD-16
- Status: CI VERIFIED

### Goal and non-goals

Define the exercise's User and Product persistence shapes with meaningful Spring
Data MongoDB annotations and verify the resolved BSON mapping. Repositories,
database CRUD, indexes, uniqueness, DTOs, controllers, validation, password
encoding, role authorization and ownership enforcement remain outside P3.2.

### Before implementation and approved design

- P3.1 PR #5 passed pull-request run 1999 and merged as `387be06`; merged-`main`
  run 2000 restored the Maven cache, passed 2 tests and reported `BUILD SUCCESS`.
- The existing `feature/persistence-foundation` branch was preserved, then
  fast-forwarded to verified `main` for the next coherent P3 increment.
- The approved design uses `UserDocument` and `ProductDocument` as explicit
  persistence types, keeps the exercise's `String` role and `Double` price types,
  and adds no Lombok or other dependency.
- `@Field` is used only where Java names clarify intent while stored keys retain
  the exercise contract: `passwordHash` maps to `password`, and `ownerId` maps to
  `userId`.
- During review, the student correctly explained that `@Document` does not insert
  data and that naming a field `passwordHash` does not encode it. Clarification
  was needed that `@Document` supplies class/collection mapping metadata and that
  `@Field("password")` stores Java's `passwordHash` under the MongoDB key
  `password`.

### Files changed

| File | Change | Why |
|---|---|---|
| `UserDocument.java` | Defines User fields and `users`/`_id`/`password` mappings | Establish the User persistence shape without exposing it through HTTP |
| `ProductDocument.java` | Defines Product fields and `products`/`_id`/`userId` mappings | Establish the Product persistence shape and explicit ownership field |
| `MongoDocumentMappingTests.java` | Converts both types to BSON and checks collection/field names | Verify annotation behavior without advancing into repository CRUD |
| `PLAN.md` | Sets P3.2 as the active increment | Keep approved current scope visible |
| `docs/STUDY_GUIDE.md` | Adds document and mapping concepts | Connect annotations to concrete repository evidence |
| `docs/LEARNING_LOG.md` | Records scope, design and observed checks | Preserve the chronological learning trail |
| `docs/AUDIT_PREP.md` | Adds partial REQ-Q01 annotation evidence | Separate locally proven data mapping from later controller/validation evidence |

### Implementation and evidence boundary

`@Document` selects the `users` and `products` collections. `@Id` maps each Java
ID to `_id`. `@Field` maps the clearer Java names `passwordHash` and `ownerId` to
the required stored keys `password` and `userId`. The mapping test calls the real
Spring Data converter and inspects the resulting BSON `Document`; it does not
save, query or delete database records. The existing integration test still sends
a real MongoDB ping during the same build.

Naming a property `passwordHash` does not encode it. No application path can save
these documents yet, and P5 remains responsible for enforcing password encoding.
The persistence documents must never be returned directly from future controllers;
P4 will introduce separate response DTOs that cannot serialize password data.

### Verification

| Command/test | Expected | Actual result |
|---|---|---|
| `docker compose up --detach --wait` | Start the pinned MongoDB service | Exit 0; container reported `Healthy` |
| `MONGODB_URI=... .\mvnw.cmd clean verify` | Compile documents and run all existing/new tests | Exit 0; `BUILD SUCCESS`; 4 tests, 0 failures, 0 errors, 0 skipped; Maven time 3.953 seconds |
| User mapping test | Resolve `users`, `_id`, `password`, and exclude `passwordHash` | Passed |
| Product mapping test | Resolve `products`, `_id`, `userId`, and exclude `ownerId` | Passed |
| `docker compose down` | Remove temporary container and network | Exit 0; container and network removed |
| P3.2 feature workflow run 2001 | Verify mapping plus real MongoDB connection in Gitea | Passed on `lets-play-docker`; cache restored; 4 tests passed; `BUILD SUCCESS`; Maven time 3.952 seconds |

### Problems and diagnosis

No implementation, Compose, compilation or test failure occurred. The Docker
command reported a pull check, then reused the pinned image and reached healthy
state before Maven ran.

### Remaining work

- Review, commit and push this remote-evidence update only after approval.
- Open a pull request only after separate approval, then verify its workflow,
  approved merge and resulting `main` workflow before P3.3.

## 2026-07-15 — P3.3 — Repositories, uniqueness and persistence tests

- Branch: `feature/persistence-foundation`
- Proposed commit message: `feat(persistence): add MongoDB repositories`
- Requirement IDs: REQ-F01, REQ-F02, REQ-S04, REQ-O02
- Study modules: S-05, S-10
- Audit items: AUD-11, AUD-13, AUD-16
- Status: CI VERIFIED

### Goal and non-goals

Add Spring Data repositories for both documents, enforce exact stored-email
uniqueness with a real MongoDB index and verify CRUD, derived queries, duplicate
rejection and operator-like input against the disposable database. Services,
controllers, DTOs, HTTP behavior, validation, normalization, password encoding,
authentication and authorization remain outside P3.3.

### Before implementation and approved design

- P3.2 PR #6 passed pull-request run 2003, was manually merged as `0fd5b0b` and
  passed merged-`main` run 2004 with 4 tests and `BUILD SUCCESS`.
- The preserved phase branch was fast-forwarded to verified `main` before P3.3.
- Spring Data MongoDB 5.1 documents that automatic index creation must be enabled
  explicitly. Spring Boot 4.1 exposes
  `spring.data.mongodb.auto-index-creation`, which was selected as the smallest
  way to activate the document's named `@Indexed` definition for this project.
- Repositories use inherited CRUD plus derived methods: User email lookup/existence
  and Product owner lookup. No raw `Document`, JSON query or client-built operator
  path was approved.
- The email index enforces exact stored-string uniqueness. Case normalization is
  intentionally deferred to P5, where the service can normalize before both check
  and save.
- The student identified the database index as the final constraint, rejected raw
  string query construction and correctly expected case variants to remain
  distinct. The race between `existsByEmail` and `save`, plus value binding in a
  derived query, was explained before approval.

### Files changed

| File | Change | Why |
|---|---|---|
| `UserDocument.java` | Adds named unique index metadata to email | State the final exact uniqueness constraint with the persisted field |
| `UserRepository.java` | Adds MongoRepository CRUD and email-derived methods | Support future registration/login without raw query construction |
| `ProductRepository.java` | Adds MongoRepository CRUD and owner-derived lookup | Support future ownership behavior through a constrained property query |
| `application.properties` | Explicitly enables annotated MongoDB index creation | Make the unique index exist in local, CI and application environments |
| `MongoRepositoryIntegrationTests.java` | Tests real CRUD, derived queries, index, duplicates and operator-like text | Prove repository and database behavior rather than interface shape alone |
| `PLAN.md` | Sets P3.3 as the active increment | Keep approved scope visible |
| `docs/STUDY_GUIDE.md` | Adds repository, index, race and binding notes | Connect framework behavior to verified project evidence |
| `docs/LEARNING_LOG.md` | Records approved scope and actual local results | Preserve the chronological learning trail |
| `docs/AUDIT_PREP.md` | Adds repository/query and local index evidence | Advance AUD-11 without claiming future input paths are complete |

### Implementation and security boundary

Spring generates repository proxy implementations at application-context startup.
Inherited CRUD operates on the document and ID types declared by each interface.
Derived method names constrain query shape to known document properties; input is
bound as a value. The operator-like string test demonstrates that `$ne` text does
not become an operator.

`@Indexed(name = "uk_users_email", unique = true)` plus explicit auto-index
creation makes MongoDB reject an identical second stored email. A preliminary
`existsByEmail` call remains useful later for a friendly conflict response but is
not the final guarantee because check and save are separate operations. No
plaintext password behavior, client role selection or ownership authorization was
introduced. Test values labelled encoded are placeholders, not proof of encoding.

### Verification

| Command/test | Expected | Actual result |
|---|---|---|
| `docker compose up --detach --wait` | Start a clean pinned MongoDB service | Exit 0; container reported `Healthy` |
| `MONGODB_URI=... .\mvnw.cmd clean verify` | Run all mapping, connection and repository checks | Exit 0; `BUILD SUCCESS`; 8 tests, 0 failures, 0 errors, 0 skipped; Maven time 4.593 seconds |
| User repository test | Generated ID, CRUD, `findByEmail`, `existsByEmail` | Passed |
| Product repository test | CRUD and `findAllByOwnerId` | Passed |
| Unique index/duplicate test | Named index exists and second exact email fails | Passed with expected `DuplicateKeyException` |
| Operator-like email test | `$ne`-looking text remains a literal unmatched value | Passed; repository count remained 1 |
| `docker compose down` | Remove test records with the container/network | Exit 0; container and network removed |
| P3.3 feature workflow run 2005 | Repeat all 8 tests through the Gitea MongoDB service | Passed on `lets-play-docker`; cache restored; all 8 tests passed; `BUILD SUCCESS`; Maven time 4.311 seconds |

### Problems and diagnosis

No implementation, index creation, repository query, cleanup or build failure
occurred. Spring reported two discovered MongoDB repository interfaces, and each
test's before/after cleanup completed against the disposable database.

### Remaining work

- Review, commit and push this remote-evidence update only after approval.
- Open a pull request only after separate approval, then verify its workflow,
  approved merge and resulting `main` workflow before closing P3 or starting P4.

## 2026-07-15 — P4.1 — API DTO and validation contracts

- Branch: `feature/api-contracts`
- Proposed commit message: `feat(api): add validated request and response DTOs`
- Requirement IDs: REQ-F03, REQ-S02, REQ-S03, REQ-Q04
- Study modules: S-02, S-04, S-06
- Audit items: AUD-08, AUD-10, AUD-13
- Status: CI VERIFIED

### Goal and non-goals

Approve D-04 and create immutable request/response DTOs for User and Product with
Bean Validation and JSON safety tests. Controllers, HTTP error handling, mapping,
normalization, password encoding, persistence writes, authentication and
authorization remain outside P4.1.

### Before implementation and approved design

- P3.3 was manually merged as `6924a1c`; merged-main Gitea run 2008 passed all 8
  persistence tests, so the P3 exit gate was satisfied before P4 began.
- The approved resources are `/users`, `/products` and later `/auth/login`.
  POST uses 201, GET/PUT 200 and DELETE 204. PUT fully replaces client-writable
  fields, PATCH is omitted, lists are arrays and errors will use RFC 9457 Problem
  Details.
- User responses structurally exclude password data. Public User creation excludes
  role, and Product write requests exclude ownership because clients cannot grant
  themselves authority.
- The student approved the recommendation after the DTO, trust-boundary and PUT
  behavior were explained. D-05 still owns access and ownership policy.

### Files changed

| File | Change | Why |
|---|---|---|
| `pom.xml` | Adds the validation starter | Supply Jakarta Validation and its implementation |
| `user/api/*Request.java` | Adds validated create/update records | Define writable User input without role selection |
| `UserResponse.java` | Adds the public User response record | Make password/hash serialization structurally impossible |
| `product/api/*Request.java` | Adds validated create/update records | Define Product input without client ownership |
| `ProductResponse.java` | Adds the public Product response record | Expose the exercise field name `userId` |
| `ApiDtoValidationTests.java` | Exercises valid and invalid request records | Verify the annotations with the real validation provider |
| `ApiResponseSerializationTests.java` | Serializes both response records | Prove response field names and password absence |
| Plan/study/log/audit documents | Records D-04, concepts and local evidence | Keep requirements, learning and audit traceability synchronized |

### Implementation and security boundary

Java records keep the DTOs immutable and limited to declared components. Bean
Validation rejects blank names/descriptions, malformed or oversized email, short
passwords and missing/non-positive prices. It does not sanitize or transform
values. No code maps the incoming plaintext password to `UserDocument`, so P5
remains the first phase allowed to introduce that path together with encoding.

### Verification

| Command/test | Expected | Actual result |
|---|---|---|
| Focused Maven test | Compile DTOs and run validation/serialization tests | Exit 0; `BUILD SUCCESS`; 8 tests, 0 failures/errors/skips; Maven time 4.397 seconds |
| `docker compose up --detach --wait` | Start the pinned MongoDB service for the complete suite | Exit 0; container reported `Healthy` |
| Complete Maven `clean verify` | Run new DTO checks and all existing application/persistence checks | Exit 0; `BUILD SUCCESS`; 16 tests, 0 failures/errors/skips; Maven time 4.557 seconds |
| User validation tests | Accept valid create/update and reject invalid/incomplete values | Passed |
| Product validation tests | Accept valid create/update and reject blank/missing/non-positive values | Passed |
| User serialization test | Serialize only id, name, email and role | Passed; JSON contained no case-insensitive `password` text |
| Product serialization test | Use public `userId`, not persistence name `ownerId` | Passed |
| `docker compose down` | Remove temporary container and network | Exit 0; container and network removed |
| P4.1 feature workflow run 2009 | Repeat the complete suite on the pushed commit | Passed for `650e6b3`; all 16 tests passed |

The generated `mvnw.cmd` stopped before Maven because its PowerShell symlink check
indexed a null `Target` value. The focused tests therefore invoked the already
cached Maven 3.9.16 distribution selected by the wrapper. The wrapper file was not
changed because that unrelated repair was not part of the approved increment.

### Remaining work

- P4.2 adds response mapping and the approved Problem Details error behavior.
- No production registration endpoint may persist a password before P5 encoding.

## 2026-07-15 — P4.2 — Response mapping and safe Problem Details

- Branch: `feature/api-contracts`
- Proposed commit message: `feat(api): map responses and handle invalid requests`
- Commit: `825ac2b`
- Requirement IDs: REQ-F03, REQ-E01, REQ-S02, REQ-S03
- Study modules: S-04, S-06, S-07, S-10
- Audit items: AUD-08, AUD-10, AUD-16
- Status: CI VERIFIED

### Goal and non-goals

Add explicit document-to-response mapping and a global RFC 9457 response for
invalid fields and malformed JSON. No production CRUD controller,
request-to-document mapping, password persistence, authentication, authorization,
not-found behavior or duplicate-email behavior is introduced.

### Before implementation and approved design

- P4.1 commit `650e6b3` passed Gitea feature run 2009 with all 16 tests.
- Stateless mappers were selected instead of Spring beans because they have no
  collaborators or mutable state.
- User mapping is response-only so `passwordHash` has no destination. Product
  mapping explicitly translates persistence `ownerId` to API `userId`.
- `ApiExceptionHandler` extends Spring's MVC exception base class and customizes
  expected invalid/unreadable-body failures without adding a catch-all handler.
- A nested test-only controller was approved to exercise the real MVC boundary and
  production advice without exposing an unsafe application endpoint before P5.

### Files changed

| File | Change | Why |
|---|---|---|
| `UserResponseMapper.java` | Maps safe User fields to `UserResponse` | Make password-hash exclusion explicit in the application flow |
| `ProductResponseMapper.java` | Maps Product fields and owner ID | Translate the internal ownership name to the approved API name |
| `ApiExceptionHandler.java` | Handles validation and malformed-body MVC exceptions | Return consistent safe RFC 9457 responses |
| `UserCreateRequest.java` | Replaces record-generated text with a redacted marker | Prevent framework DEBUG logs from rendering the plaintext password |
| `application.properties` | Keeps resolved-exception logging at INFO | Prevent rejected password values in verbose validation exception output |
| `ApiResponseMapperTests.java` | Tests both mapping paths with a hash sentinel | Prove copied fields, renaming and sensitive-field exclusion |
| `ApiErrorHandlingTests.java` | Sends invalid/malformed JSON through full-context MockMvc | Prove 400 response shape, content type, field errors and log redaction |
| Plan/study/log/audit documents | Records scope, concepts and evidence | Keep execution and audit claims accurate |

### Implementation and execution flow

The mapper receives a persistence document and constructs the corresponding
immutable response record from approved fields. `ApiExceptionHandler` is found by
component scanning. When Jackson cannot read JSON or `@Valid` rejects a request,
Spring routes the exception to the handler, which returns a fixed safe Problem
Detail. Invalid fields add a sorted `errors` map; malformed JSON does not echo the
parser exception.

### Security review and diagnosis

The first focused run passed but DEBUG output showed two possible password leaks:
the generated request-record `toString()` and the resolved validation exception's
rejected value. The DTO now renders only `UserCreateRequest[redacted]`, and the
resolver logger is held at INFO. The revised test deliberately enables MVC DEBUG,
sends a password sentinel and asserts the captured output does not contain it.
No password value is copied into a document or response.

After the complete suite passed, a stricter assertion required an explicit
`type: about:blank`. That focused run failed because Spring's semantic default was
omitted from the JSON. The failure diagnostics then printed the mock request body,
including its test password sentinel. The handler now sets the type explicitly,
and MockMvc request/response printing is disabled so a future assertion failure
cannot publish a submitted password in CI output.

### Verification

| Command/test | Expected | Actual result |
|---|---|---|
| Revised focused Maven test | Run mapper and MVC error tests with log capture | Exit 0; `BUILD SUCCESS`; 4 tests passed; Maven time 3.890 seconds |
| Invalid-body MockMvc test | 400 Problem Details with deterministic field errors | Passed; `application/problem+json`, safe detail and request instance |
| Malformed-JSON MockMvc test | 400 Problem Details without parser text | Passed; fixed safe detail and no field-error map |
| Password log-capture assertion | Password sentinel absent under MVC DEBUG | Passed; request rendered as `UserCreateRequest[redacted]` |
| Response mapper tests | Map safe fields and owner ID without password hash | Passed |
| Strict Problem Detail type check | Require explicit `type: about:blank` | Failed as intended diagnostic evidence: 2 assertions found the type omitted; handler corrected |
| Final focused MVC test | Verify explicit type, safe body/log output and disabled failure printing | Exit 0; `BUILD SUCCESS`; 2 tests passed; Maven time 4.081 seconds |
| Final complete Maven `clean verify` | Run every application, DTO, MVC and MongoDB test | Exit 0; `BUILD SUCCESS`; 20 tests, 0 failures/errors/skips; Maven time 5.198 seconds |
| `docker compose down` | Remove temporary MongoDB container and network | Exit 0; container and network removed |
| P4.2 feature workflow run 2011 | Repeat the complete suite on the pushed commit | Passed for exact commit `825ac2b`; all 20 tests passed; Maven time 4.986 seconds |

### Remaining work

- The approved closeout decision defers missing-resource 404 behavior to P8/P9,
  because those CRUD slices introduce real lookups. Duplicate-registration 409
  behavior is deferred to P5, which introduces user creation and duplicate
  detection.
- P4's feature-branch exit gate is satisfied. Review and merge the branch only
  after approval, then verify the pull-request and merged-`main` workflows before
  starting P5.

## 2026-07-15 — P5.1 — Password-encoder foundation

- Branch: `feature/secure-registration`
- Proposed commit message: `feat(security): add password encoding foundation`
- Requirement IDs: REQ-S01, REQ-S03, REQ-O02
- Study modules: S-03, S-08, S-10, S-11
- Audit items: AUD-09, AUD-10, AUD-16
- Status: CI VERIFIED

### Goal and non-goals

Add the smallest reusable password-encoding component and prove its one-way,
salted matching behavior. Registration services, email normalization, duplicate
handling, database writes, HTTP endpoints, roles, authentication and authorization
remain outside P5.1.

### Before implementation and approved design

- P4 PR #8 merged as `4333041`; merged-`main` Gitea run 2014 passed before the
  P5 branch was created.
- The student correctly explained that login will not decrypt a stored password,
  salt makes equal plaintext passwords produce different encodings and an encoder
  bean does not expose a registration endpoint.
- The approved design uses Spring Security's crypto module without the full
  security starter. This supplies `PasswordEncoder` without prematurely adding a
  web security policy or generated login behavior.
- Spring's delegating encoder was selected because it currently writes bcrypt
  with an algorithm identifier and supports future format migration.

### Files changed

| File | Change | Why |
|---|---|---|
| `pom.xml` | Adds `spring-security-crypto` | Supply Spring's password-storage API without enabling servlet security |
| `PasswordEncodingConfiguration.java` | Exposes the delegating `PasswordEncoder` as a Spring bean | Give later services one injectable encoding/matching component |
| `PasswordEncoderTests.java` | Exercises the bean through the application context | Prove bcrypt format, salt variation and correct/incorrect matching |
| Plan/study/log/audit documents | Records P5 scope, concepts and evidence boundaries | Keep phase and audit claims accurate |

### Behavior and security boundary

The bean delegates new encodings to bcrypt and stores the `{bcrypt}` identifier
with the encoded value. Each `encode` call generates its own salt, so equality of
encoded strings is not a valid password check; `matches` performs verification.
The test never prints plaintext or encoded values. Its fixed plaintext is test
data, not a credential. No application path accepts, saves or returns a password
in this increment, so stored-password audit evidence remains partial.

### Verification

| Command/test | Expected | Actual result |
|---|---|---|
| First focused invocation | Run the new test | Did not start Maven because the previously recorded wrapper-cache directory name was stale; no test result was claimed |
| Corrected focused Maven test | Load the real bean and verify encoding behavior | Exit 0; `BUILD SUCCESS`; 1 test passed; Maven time 5.366 seconds |
| Encoder assertions | Prove bcrypt ID, no plaintext equality/content, random salt and `matches` behavior | Passed for two encodings, correct plaintext and an incorrect password |
| Complete Maven `clean verify` | Run all application, API, persistence and encoder tests | Exit 0; `BUILD SUCCESS`; 21 tests, 0 failures/errors/skips; Maven time 5.284 seconds |
| Spring Security dependency tree | Confirm the narrow dependency boundary | Exit 0; only `spring-security-crypto:7.1.0` resolved; no servlet security module |
| `docker compose down` | Remove the disposable MongoDB container and network | Exit 0; container and network removed |

The existing non-failing Mockito dynamic-agent warning on host Java 26 remained
unchanged. The project still targets Java 21, and CI will verify that target in
its pinned container after an approved push.

### Remaining work

- P5.2 must decide exact email normalization, duplicate conflict behavior, fixed
  public role and the safe service write flow before any write path exists.
- Public registration exposure and initial-admin bootstrap must be approved before
  a production registration endpoint is added.

## 2026-07-15 — P5.2 — Safe registration service

- Branch: `feature/secure-registration`
- Proposed commit message: `feat(user): add safe registration service`
- Requirement IDs: REQ-F01, REQ-E01, REQ-S01, REQ-S03
- Study modules: S-03, S-05, S-06, S-07, S-08, S-10
- Audit items: AUD-09, AUD-10, AUD-14, AUD-16
- Status: CI VERIFIED

### Goal and non-goals

Create the first application write path for a normal user while making it
impossible for that path to construct a persistence document with plaintext or a
client-selected role. HTTP controllers, public exposure, 409 response mapping,
authentication, admin bootstrap and authorization remain outside P5.2.

### Before implementation and approved design

- P5.1 commit `b7079c9` passed Gitea feature run 2015 with all 21 tests.
- The student approved the recommended service scope after the reasons for the
  unique index, fixed `user` role and case-insensitive canonical account key were
  explained.
- Valid emails are lowercased with `Locale.ROOT`; surrounding whitespace is not
  trimmed and remains invalid at the DTO boundary.
- `existsByEmail` provides an early duplicate failure, while the existing unique
  index remains the final concurrency constraint. Both paths become one safe
  `DuplicateEmailException` without retaining database details.
- The approved service returns only `UserResponse` and uses an explicit
  `@Autowired` constructor with final repository and encoder dependencies.

### Files changed

| File | Change | Why |
|---|---|---|
| `DuplicateEmailException.java` | Defines one fixed duplicate-account failure | Keep email and MongoDB exception details out of the application error |
| `UserRegistrationService.java` | Normalizes, checks, encodes, fixes role, saves and maps | Centralize the only safe User creation sequence |
| `UserRegistrationServiceTests.java` | Simulates a save-time unique-index race | Prove database duplicate details are translated and discarded |
| `UserRegistrationServiceIntegrationTests.java` | Writes through the service to real MongoDB | Prove canonical email, fixed role, encoded storage and safe response/logs |
| `ApiDtoValidationTests.java` | Rejects surrounding email whitespace | Prove the approved reject-rather-than-trim boundary |
| Plan/study/log/audit documents | Records policy, concepts and observed evidence | Keep phase and audit claims accurate |

### Execution and security boundary

`register` lowercases the email before both the early lookup and save. Only after
the early check passes does it call `PasswordEncoder.encode`; the resulting hash,
not the raw request password, is passed to `UserDocument`. The role is a private
service constant set to `user`. A successful save is mapped to `UserResponse`,
which has no password component.

If MongoDB rejects the save because another request won the race, the service
throws a new fixed `DuplicateEmailException`. It deliberately does not attach the
database exception, whose text can include stored values. No production logging
was added. The integration test captures existing output and proves it contains
neither the test plaintext nor the generated hash.

### Verification

| Command/test | Expected | Actual result |
|---|---|---|
| Focused service tests | Run service unit and real-Mongo integration behavior | Exit 0; `BUILD SUCCESS`; 3 tests passed; Maven time 4.059 seconds |
| Real registration write | Store canonical identity and encoded credential | Passed; email became `ada@example.com`, role was `user`, hash used `{bcrypt}`, differed from plaintext and matched through the encoder |
| Response/log boundary | Exclude both credential forms | Passed; serialized `UserResponse` and captured output contained neither plaintext nor stored hash |
| Normalized duplicate | Treat email case variants as one account | Passed; second registration raised the fixed exception and repository count remained 1 |
| Save-time duplicate race | Translate the database constraint failure | Passed; fixed message, no cause retained, and the document contained only normalized email, encoded value and `user` role |
| Deprecation diagnostic compile | Identify the focused-run warning | Found only a deprecated AssertJ exception-capture helper in the new unit test; replaced with JUnit `assertThrows` |
| Interim complete Maven `clean verify` with deprecation details | Run every application, API, persistence and service test without the new warning | Exit 0; `BUILD SUCCESS`; 24 tests, 0 failures/errors/skips; Maven time 5.193 seconds; no P5.2 deprecation warning |
| Focused DTO validation test | Prove surrounding email whitespace is rejected | Exit 0; `BUILD SUCCESS`; 7 tests passed; Maven time 2.017 seconds |
| Final complete Maven `clean verify` with deprecation details | Re-run the complete suite including the whitespace policy | Exit 0; `BUILD SUCCESS`; 25 tests, 0 failures/errors/skips; Maven time 5.320 seconds; no P5.2 deprecation warning |
| Gitea feature workflow run 2028 | Repeat the suite for exact pushed commit `3f1b3fd` | Passed; all 25 tests passed; Maven time 5.602 seconds |
| `docker compose down` | Remove the disposable MongoDB container and network | Exit 0; container and network removed |

The unchanged host-Java Mockito dynamic-agent warning remains documented. Gitea
verified the Java 21 target and MongoDB service for exact commit `3f1b3fd`.

### Follow-up decision

After P5.2, the student approved public registration that always creates `user`.
Initial admin creation will be a separate later opt-in environment-based bootstrap
that is disabled by default, uses the same encoder, commits/logs no secret and
refuses silent promotion. The remaining authorization matrix is still open.

## 2026-07-15 — P5.3 — Public registration HTTP endpoint

- Branch: `feature/secure-registration`
- Proposed commit message: `feat(user): expose safe registration endpoint`
- Requirement IDs: REQ-F01, REQ-F03, REQ-E01, REQ-O01, REQ-O02, REQ-S01,
  REQ-S02, REQ-S03, REQ-Q02, REQ-Q04, REQ-Q05
- Study modules: S-02, S-03, S-04, S-06, S-07, S-08, S-10, S-11
- Audit items: AUD-01, AUD-02, AUD-08, AUD-09, AUD-10, AUD-13, AUD-14,
  AUD-16
- Status: CI VERIFIED

### Goal and non-goals

Expose the already-safe registration service through the smallest production
HTTP boundary. Success must return 201, a password-free response and a Location
header; invalid, malformed and duplicate input must produce safe 4XX responses.
Login, tokens, other User CRUD, Product CRUD, Spring Security rules, the approved
initial-admin bootstrap and HTTPS remain outside P5.3.

### Approved design

- `POST /users` is public registration and always creates role `user`. The
  request DTO contains no role component, and the service remains the final role
  boundary even if a client sends an extra JSON property.
- Successful creation returns `201 Created`, `Location: /users/{id}` and the
  existing safe `UserResponse`.
- `DuplicateEmailException` maps to a fixed RFC 9457 `409 Conflict` with title
  `Registration conflict` and detail `Email is already registered`; it exposes
  neither the submitted email nor MongoDB details.
- The controller delegates business behavior to the service and uses explicit
  constructor injection. It does not encode, query or construct persistence
  documents itself.
- Registration is reachable now because the project intentionally has no web
  security module yet. P7 must preserve the approved public behavior explicitly
  when security filters are added and prove it with an anonymous request test.

### Files changed

| File | Change | Why |
|---|---|---|
| `UserController.java` | Adds production `POST /users` mapping and 201 response | Expose only the approved registration service contract |
| `ApiExceptionHandler.java` | Maps duplicate registration to fixed 409 Problem Detail | Give an expected conflict a safe client status and body |
| `UserRegistrationControllerIntegrationTests.java` | Exercises production MVC through real MongoDB | Prove HTTP, validation, persistence, fixed role and credential boundaries together |
| `README.md` | Documents current endpoint and a PowerShell/curl call | Let an auditor start and call implemented behavior without implying unfinished CRUD or HTTPS |
| Plan/study/log/audit documents | Records decisions, concepts and observed evidence | Keep scope, learning and audit claims synchronized |

### Verified request behavior

The five focused production-controller tests prove successful creation, ignored
client `admin` input, invalid fields, malformed JSON and case-insensitive duplicate
conflict. The successful test reads the stored MongoDB document to prove the
normalized email, fixed role and bcrypt value, then verifies the encoder matches
the submitted password. Response JSON and captured DEBUG output contain neither
the raw password nor stored hash.

MockMvc does not open a network socket, so the packaged JAR was also started as a
controlled local process. A .NET HTTP client called `127.0.0.1:8080/users` and
verified 201, a matching relative Location, normalized email, role `user`, no
password field and no credential match in logs. Windows PowerShell's
`Invoke-WebRequest` threw a `NullReferenceException` while handling an otherwise
completed 201 response, so it was not used as evidence; the successful HttpClient
result was used instead. Leftover verification JAR processes were identified by
their exact command lines before being stopped, and port 8080 was finally verified
free.

### Verification

| Command/test | Expected | Actual result |
|---|---|---|
| Focused `UserRegistrationControllerIntegrationTests` | Run the production HTTP-to-MongoDB slice | Exit 0; `BUILD SUCCESS`; 5 tests passed; Maven time 4.313 seconds |
| Successful registration assertions | Prove 201, Location, normalized identity, fixed role and safe body/storage | Passed through production controller/service/repository with a real MongoDB document and matching bcrypt encoding |
| Invalid/malformed/duplicate assertions | Return safe 400/409 responses without extra writes or leaked input | Passed; duplicate count remained one and fixed Problem Details were returned |
| Complete Maven `clean verify` with deprecation details | Run the full current suite | Exit 0; `BUILD SUCCESS`; 30 tests, 0 failures/errors/skips; Maven time 6.017 seconds; no new deprecation warning |
| Packaged-JAR real-network check | Prove a listener and actual 201 HTTP contract | Passed on port 8080; Location matched the new ID, email was normalized, attempted `admin` became `user`, and response/log checks found no credential data |
| Process and Compose cleanup | Leave no verification service running | Packaged JAR processes stopped, port 8080 verified free, and MongoDB container/network removed |
| Gitea feature workflow run 2031 | Repeat verification for exact pushed commit `d8fe9f1` | Completed successfully for SHA `d8fe9f121b127585afbb64d9e6298a433b826266` |

The existing non-failing Mockito dynamic-agent warning on host Java 26 remains
unchanged. Gitea run 2031 verified the exact P5.3 code and test commit under the
pinned CI environment.

### Remaining work

- PR #9 merged this branch into `main` as `4ac221e`; merged-main Gitea run 2048
  passed. P5 is closed.
- P6 requires the approved D-05/D-06 decisions below before implementation.

## 2026-07-16 — P6.0 — Authentication and authorization decisions

- Branch: `feature/token-authentication`
- Proposed commit message: `docs(auth): record P6 security decisions`
- Requirement IDs: REQ-A01, REQ-A02, REQ-A03, REQ-O02, REQ-Q03
- Study modules: S-08, S-09, S-10, S-11
- Audit items: AUD-04, AUD-05, AUD-06, AUD-15, AUD-16
- Status: CI VERIFIED

### Starting point

The P5 branch was created from merged `main` commit `4ac221e`. PR #9 is closed as
merged, and merged-main Gitea run 2048 passed. The working tree was clean before
the new branch was created.

### Approved D-05 authorization matrix

- Registration and login are public. Registration always creates `user`.
- Product list/get is public as required.
- Product creation requires an authenticated user or admin; ownership comes from
  the authenticated identity, never request JSON.
- Product update/delete is restricted to the owner or admin; another user gets
  403.
- User listing is admin-only. A user may read/update their own record; an admin
  may manage any user. Deletion consequences remain the separate D-08 decision.

### Approved D-06 token contract

- Login returns a short-lived HS256 JWT in a Bearer-token response with
  `accessToken`, `tokenType` and `expiresIn`.
- The JWT carries `sub`, `role`, `iat` and `exp`; expiry is 15 minutes.
- `JWT_SECRET` is the environment-only signing-secret source. No secret or
  production connection string is committed or logged.
- P6 does not add refresh tokens or server-side revocation. Client logout means
  discarding the token, documented as a stateless limitation.

### Smallest next increment: P6.1

P6.1 will add only the login request contract, credential lookup and
`PasswordEncoder.matches` verification with a safe generic failure. Token
signing, HTTP 401 mapping, filters and protected-route authorization remain
P6.2/P6.3.

### Remaining work

- P6.0 commit `eb3eeb5` passed feature-branch Gitea run 2049.
- P6.1 commit `f422c4a` passed feature-branch Gitea run 2050. PR #10 merged it
  into `main` as `0dd4f443`, and merged-main run 2052 passed.
- P6.2 is the next token-service increment; its design and tests are recorded
  below.

## 2026-07-16 — P6.1 — Credential verification foundation

- Branch: `feature/token-authentication`
- Proposed commit message: `feat(auth): verify login credentials`
- Requirement IDs: REQ-A01, REQ-S01, REQ-S03, REQ-O02
- Study modules: S-06, S-08, S-10
- Audit items: AUD-04, AUD-10, AUD-16
- Status: CI VERIFIED

### Goal and boundary

Add the smallest authentication foundation: validate a login request, normalize
its email, look up the stored user, verify the candidate password with the shared
`PasswordEncoder`, and return only non-sensitive identity data. Unknown email and
wrong password use one fixed `InvalidCredentialsException`.

This increment does not expose `/auth/login`, issue JWTs, map HTTP 401, add a
security filter or protect routes. Token issuance and HTTP security remain P6.2
and P6.3 work.

### Files changed

| File | Change | Why |
|---|---|---|
| `LoginRequest.java` | Adds validated, redacted authentication input DTO | Keep credential input separate from persistence and logs |
| `AuthenticatedUser.java` | Defines non-sensitive identity result | Give later token code only ID and role, not the document/hash |
| `InvalidCredentialsException.java` | Defines one fixed credential failure | Prevent account-existence and database-detail disclosure |
| `UserAuthenticationService.java` | Normalizes, looks up and matches credentials | Centralize the credential-verification boundary |
| `UserAuthenticationServiceTests.java` | Tests normalization, identity result and safe failures | Prove service behavior without a database |
| `UserAuthenticationServiceIntegrationTests.java` | Verifies registered credentials through real MongoDB | Prove the shared registration and authentication path together |

### Verification

| Command/test | Expected | Actual result |
|---|---|---|
| Focused authentication tests | Run unit and real-Mongo P6.1 tests | Exit 0; `BUILD SUCCESS`; 4 tests passed; Maven time 5.602 seconds |
| Login DTO validation/redaction | Reject malformed credentials and keep the password out of `toString()` | Passed in `ApiDtoValidationTests`; the full suite reported 8 validation tests |
| Final complete Maven `clean verify -Dmaven.compiler.showDeprecation=true` | Run the full current suite after the DTO assertions | Exit 0; `BUILD SUCCESS`; 35 tests, 0 failures/errors/skips; Maven time 6.883 seconds; no new deprecation warning |
| `docker compose down` | Remove disposable test infrastructure | Exit 0; MongoDB container and network removed |

The existing non-failing Mockito dynamic-agent warning on host Java 26 remains
unchanged. No HTTP authentication or token audit item is claimed complete yet.

### Remaining work

- P6.1 commit `f422c4a` passed run 2050 and merged-main run 2052; P6.1 is closed.
- P6.2 adds the conditional JWT token service and claims tests below.

## 2026-07-16 — P6.2 — JWT token service

- Branch: `feature/jwt-token-service`
- Commit: `752d787 feat(auth): add JWT token service`
- Requirement IDs: REQ-A01, REQ-O02, REQ-S03
- Study modules: S-08, S-10, S-11
- Audit items: AUD-04, AUD-10, AUD-16
- Status: CI VERIFIED

### Goal and boundary

Add the approved HS256 JWT encoder and service. A token contains only the
authenticated user's ID and role plus issued-at and expiry claims. The signing
secret is read from `jwt.secret`/`JWT_SECRET`, must contain at least 32 UTF-8
bytes and has no committed fallback. Existing startup remains usable without a
secret because the token beans are conditional until the login feature activates
them.

This increment does not expose `/auth/login`, map invalid credentials to HTTP 401,
install a bearer filter or protect routes. Those are P6.3 responsibilities.

### Files changed

| File | Change | Why |
|---|---|---|
| `pom.xml` | Adds Spring Security JOSE support | Use maintained JWT signing primitives instead of custom cryptography |
| `JwtTokenConfiguration.java` | Builds an HS256 encoder when a valid secret is configured | Enforce the environment-only secret boundary and minimum key length |
| `JwtTokenService.java` | Issues 15-minute Bearer token responses | Centralize claims, lifetime and token shape |
| `TokenResponse.java` | Defines the token response fields | Keep the future HTTP response separate from persistence/authentication internals |
| `JwtTokenServiceTests.java` | Decodes and verifies an issued token | Prove signature, subject, role, issue time and expiry |
| `JwtTokenConfigurationTests.java` | Rejects short secrets | Prove the minimum secret policy |
| `JwtTokenConfigurationIntegrationTests.java` | Loads the conditional Spring bean with a test secret | Prove application-context wiring without exposing an HTTP endpoint |

### Verification

| Command/test | Expected | Actual result |
|---|---|---|
| Focused JWT tests | Compile the JOSE dependency and verify issuance/configuration | Exit 0; `BUILD SUCCESS`; 3 tests passed; Maven time 3.754 seconds |
| Complete Maven `clean verify -Dmaven.compiler.showDeprecation=true` | Run the full current suite with conditional token beans | Exit 0; `BUILD SUCCESS`; 38 tests, 0 failures/errors/skips; Maven time 6.632 seconds; no new deprecation warning |
| `docker compose down` | Remove disposable MongoDB test infrastructure | Exit 0; MongoDB container and network removed |
| Gitea feature workflow run 2053 | Repeat verification for exact pushed commit `752d787` | Passed; exact SHA verified; CI reported `success` |

The existing non-failing Mockito dynamic-agent warning on host Java 26 remains
unchanged. No HTTP token or protected-route audit item is claimed complete yet.

### Remaining work

- P6.3 adds `/auth/login`, generic HTTP 401 mapping, bearer authentication
  filters and protected-route tests.

## 2026-07-16 — P6.3 — HTTP token authentication

- Branch: `feature/http-token-auth`
- Proposed commit message: `feat(auth): add HTTP token authentication`
- Requirement IDs: REQ-A01, REQ-E01, REQ-E02, REQ-S03, REQ-O02
- Study modules: S-08, S-09, S-10, S-11
- Audit items: AUD-04, AUD-08, AUD-16
- Status: CI VERIFIED

### Goal and boundary

Expose the approved public login exchange and authenticate Bearer requests with
the existing HS256 token service. Registration and login remain anonymous;
other requests require a valid token. P6.3 does not decide roles, ownership or
403 authorization behavior; those policies remain P7 work.

The login controller and security filter activate only when `jwt.secret` is
configured. This preserves secretless application startup while preventing a
fallback signing key. `TokenResponse.toString()` redacts the access token so
debug logging cannot print it.

### Files changed

| File | Change | Why |
|---|---|---|
| `pom.xml` | Adds Spring Security web, config and resource-server modules | Supply the stateless JWT request filter and security configuration |
| `JwtTokenConfiguration.java` | Adds a matching HS256 decoder | Verify signatures and expiry using the same environment secret |
| `SecurityConfiguration.java` | Defines the conditional stateless filter chain | Permit registration/login and require authentication elsewhere |
| `AuthController.java` | Adds `POST /auth/login` | Exchange validated credentials for the approved Bearer response |
| `ApiExceptionHandler.java` | Maps invalid credentials to generic 401 Problem Details | Avoid account-enumeration details and successful error responses |
| `TokenResponse.java` | Redacts the access token in `toString()` | Prevent token leakage through MVC/debug logging |
| `AuthControllerSecurityIntegrationTests.java` | Tests login, 401s, bearer acceptance/rejection and log redaction | Prove HTTP behavior without adding a production-only probe route |
| `README.md`, `PLAN.md`, study/audit docs | Document the endpoint, secret boundary and evidence | Keep auditor instructions and traceability current |

### Verification

| Command/test | Expected | Actual result |
|---|---|---|
| Focused JWT and `AuthControllerSecurityIntegrationTests` | Exercise deterministic token claims, login and bearer filter behavior through MockMvc and MongoDB | Exit 0; `BUILD SUCCESS`; 7 tests passed; Maven time 4.754 seconds |
| Complete Maven `clean verify -Dmaven.compiler.showDeprecation=true` | Run the full current suite with security enabled only for the secret-configured context | Exit 0; `BUILD SUCCESS`; 44 tests, 0 failures/errors/skips; Maven time 9.224 seconds; no new deprecation warning |
| `docker compose down` | Remove disposable MongoDB test infrastructure | Exit 0; MongoDB container and network removed |
| Gitea feature workflow run 2055 | Repeat verification for exact pushed commit `58b6923` | Passed; exact SHA verified; CI reported `success` |

The first complete run exposed a startup regression: `@ConditionalOnBean` on the
controller was evaluated before the conditional token service. Replacing it with
the explicit `jwt.secret` property condition restored secretless startup. A
later run also exposed that the existing fixed-time JWT unit test used a clock
that had become past; its decoder now uses the same fixed clock. The complete
suite then passed. The existing non-failing Mockito dynamic-agent warning on
host Java 26 remains unchanged.

### Remaining work

- P7 adds role and ownership authorization with the approved 403 behavior.

## 2026-07-16 — P7.1 — Role and method authorization foundation

- Branch: `feature/authorization`
- Proposed commit message: `feat(security): add role-based authorization foundation`
- Requirement IDs: REQ-A02, REQ-A03, REQ-F04, REQ-Q03, REQ-O02
- Study modules: S-09, S-10
- Audit items: AUD-05, AUD-06, AUD-15, AUD-16
- Status: CI VERIFIED

### Goal and boundary

Map the JWT `role` claim to Spring Security authorities, enable method security,
and prove the approved public-read, role and ownership decisions. The test-only
authorization probe deliberately avoids inventing production CRUD endpoints;
P8/P9 will put the rules on the real User/Product controllers.

### Files changed

| File | Change | Why |
|---|---|---|
| `SecurityConfiguration.java` | Enables method security and maps `role` to `ROLE_<role>` authorities | Make the approved role claims usable by request/method authorization |
| `AuthorizationIntegrationTests.java` | Adds five MockMvc tests and a test-only probe controller | Prove 401, 403, anonymous product reads, role checks and ownership without a fake production API |
| `PLAN.md`, `docs/STUDY_GUIDE.md`, `docs/AUDIT_PREP.md` | Record P7.1 scope, concepts and partial audit evidence | Keep phase status and audit claims aligned with the implemented boundary |

### Verification

| Command/test | Expected | Actual result |
|---|---|---|
| Focused `AuthorizationIntegrationTests` | Exercise anonymous read, missing token, role and ownership decisions | Exit 0; `BUILD SUCCESS`; 5 tests passed; Maven time 6.217 seconds |
| Complete Maven `clean verify -Dmaven.compiler.showDeprecation=true` | Run the full suite with the P7.1 security configuration | Exit 0; `BUILD SUCCESS`; 49 tests, 0 failures/errors/skips; Maven time 9.483 seconds; no new deprecation warning |
| `docker compose down` | Remove disposable MongoDB test infrastructure before handoff | Exit 0; MongoDB container and network removed |
| Gitea feature workflow run 2058 | Repeat verification for exact pushed commit `c74ec96` | Passed; exact SHA verified; CI reported `success` |

P7.1 is CI verified for the authorization foundation. It does not claim that
production User/Product authorization is complete.

### Remaining work

- P8 applies self/admin rules to the production User CRUD vertical slice.
- P9 applies public Product reads and owner/admin write rules to production CRUD.

## 2026-07-16 — P8.1 — Secured User reads

- Branch: `feature/user-crud`
- Proposed commit message: `feat(user): add secured User read endpoints`
- Requirement IDs: REQ-F01, REQ-A02, REQ-A03, REQ-E01, REQ-Q03, REQ-O02
- Study modules: S-04, S-07, S-09, S-10
- Audit items: AUD-02, AUD-05, AUD-07, AUD-08, AUD-13, AUD-15, AUD-16
- Status: CI VERIFIED

### Goal and boundary

Add the first production User CRUD slice: admin-only listing and self/admin
single-user reads. Authorization is enforced before the service lookup, response
DTOs exclude password data, and missing IDs return a safe 404 Problem Detail.
User updates and deletion remain later P8 work; D-08 remains open.

### Files changed

| File | Change | Why |
|---|---|---|
| `UserService.java` | Adds repository-backed list and ID lookup methods | Keep User read business logic out of the controller |
| `UserController.java` | Adds secured `GET /users` and `GET /users/{id}` mappings | Expose the approved self/admin read contract |
| `UserNotFoundException.java`; `ApiExceptionHandler.java` | Maps missing Users to 404 Problem Details | Model expected missing-resource failures as 4XX |
| `UserReadAuthorizationIntegrationTests.java` | Tests 401, 403, 200 and 404 behavior through MockMvc and MongoDB | Prove production route and method authorization without password leakage |
| `README.md`, `PLAN.md`, study/audit docs | Document endpoints, concepts and evidence boundary | Keep auditor instructions and traceability current |

### Verification

| Command/test | Expected | Actual result |
|---|---|---|
| Focused `UserReadAuthorizationIntegrationTests` | Exercise anonymous, role, ownership and missing-user paths | Exit 0; `BUILD SUCCESS`; 4 tests passed; Maven time 5.245 seconds |
| Complete Maven `clean verify -Dmaven.compiler.showDeprecation=true` | Run the full suite with production User read mappings | Exit 0; `BUILD SUCCESS`; 53 tests, 0 failures/errors/skips; Maven time 9.387 seconds; no new deprecation warning |
| `docker compose down` | Remove disposable MongoDB test infrastructure | Exit 0; MongoDB container and network removed |
| Gitea feature workflow run 2060 | Repeat verification for exact pushed commit `9fdf53e` | Passed; exact SHA verified; CI reported `success` |

P8.1 is CI verified. User update/delete and Product CRUD remain outside this
increment.

## 2026-07-16 — P8.2 — Secured User updates

- Branch: `feature/user-crud`
- Proposed commit message: `feat(user): add secured User update endpoint`
- Requirement IDs: REQ-F01, REQ-A02, REQ-A03, REQ-E01, REQ-S02, REQ-S03, REQ-Q03, REQ-O02
- Study modules: S-04, S-07, S-09, S-10
- Audit items: AUD-02, AUD-05, AUD-07, AUD-08, AUD-10, AUD-13, AUD-15, AUD-16
- Status: CI VERIFIED

### Goal and boundary

Add full-replacement `PUT /users/{id}` for the authenticated subject or an
admin. The request can change only name and normalized email; role and password
hash are preserved. Duplicate emails, invalid bodies and missing IDs produce
safe expected 4XX responses. User deletion and D-08 remain outside this increment.

### Files changed

| File | Change | Why |
|---|---|---|
| `UserService.java` | Adds normalized, duplicate-safe update logic | Keep mutation and uniqueness behavior out of the controller |
| `UserController.java` | Adds secured `PUT /users/{id}` | Expose the approved self/admin full-replacement contract |
| `UserUpdateAuthorizationIntegrationTests.java` | Tests 401, 403, 200, 400, 404, 409 and role/password preservation | Prove production behavior through MockMvc and MongoDB |
| `README.md`, `PLAN.md`, study/audit docs | Document the update endpoint, concepts and evidence boundary | Keep auditor instructions and traceability current |

### Verification

| Command/test | Expected | Actual result |
|---|---|---|
| Focused `UserUpdateAuthorizationIntegrationTests` | Exercise authorization, validation, duplicate and missing-user paths | Exit 0; `BUILD SUCCESS`; 7 tests passed; Maven time 4.872 seconds |
| Complete Maven `clean verify -Dmaven.compiler.showDeprecation=true` | Run the full suite with User updates | Exit 0; `BUILD SUCCESS`; 60 tests, 0 failures/errors/skips; Maven time 9.494 seconds; no new deprecation warning |
| `docker compose down` | Remove disposable MongoDB test infrastructure | Exit 0; MongoDB container and network removed |
| Gitea feature workflow run 2062 | Repeat verification for exact pushed commit `6347cd3` | Passed; exact SHA verified; CI reported `success` |

P8.2 is CI verified. User deletion and Product CRUD remain outside this increment.

## 2026-07-17 — P8.3 — Secured User deletion

- Branch: `feature/user-crud`
- Proposed commit message: `feat(user): add secured User deletion`
- Requirement IDs: REQ-F01, REQ-A02, REQ-A03, REQ-E01, REQ-Q03, REQ-O02
- Study modules: S-04, S-05, S-07, S-09, S-10
- Audit items: AUD-02, AUD-05, AUD-07, AUD-13, AUD-15, AUD-16
- Status: CI VERIFIED

### D-08 decision

Deletion is non-cascading: a User with one or more owned Products receives
409 `User deletion conflict`, and both the User and Products remain. A User with
no owned Products may be deleted with 204. This avoids silent data loss and
orphaned ownership references.

### Goal and boundary

Add secured `DELETE /users/{id}` for the authenticated subject or an admin.
The service checks existence, checks the derived Product ownership query, and
deletes only when no Product refers to the User. Product CRUD remains P9 work.

### Files changed

| File | Change | Why |
|---|---|---|
| `ProductRepository.java` | Adds `existsByOwnerId` | Check ownership without loading or deleting Products |
| `UserService.java` | Adds deletion policy and repository coordination | Keep D-08 business behavior out of the controller |
| `UserController.java` | Adds secured `DELETE /users/{id}` | Expose the approved self/admin delete contract |
| `UserDeletionConflictException.java`; `ApiExceptionHandler.java` | Maps owned-Product deletion to 409 Problem Details | Model the approved expected conflict safely |
| `UserDeletionAuthorizationIntegrationTests.java` | Tests 401, 403, 204, 404 and 409/no-mutation behavior | Prove authorization and D-08 through MockMvc and MongoDB |
| `PLAN.md`, study/audit docs, `README.md` | Record D-08, endpoint behavior and evidence boundary | Keep the decision and auditor instructions traceable |

### Verification

| Command/test | Expected | Actual result |
|---|---|---|
| Focused `UserDeletionAuthorizationIntegrationTests` | Exercise authorization, no-product deletion, missing User and ownership conflict | Exit 0; `BUILD SUCCESS`; 6 tests passed; Maven time 6.734 seconds |
| Complete Maven `clean verify -Dmaven.compiler.showDeprecation=true` | Run the full suite with secured User deletion | Exit 0; `BUILD SUCCESS`; 66 tests, 0 failures/errors/skips; Maven time 11.137 seconds; no new deprecation warning |
| `docker compose down` | Remove disposable MongoDB test infrastructure | Exit 0; MongoDB container and network removed |
| Gitea feature workflow run 2094 | Repeat verification for exact pushed commit `7ec851c` | Passed; exact SHA verified; CI reported `success` |

P8.3 is CI verified. Product CRUD remains outside this increment.

## 2026-07-17 — P9.1 — Public Product reads

- Branch: `feature/product-crud`
- Proposed commit message: `feat(product): add public Product reads`
- Requirement IDs: REQ-F02, REQ-F04, REQ-E01, REQ-O02
- Study modules: S-04, S-05, S-07, S-09, S-10
- Audit items: AUD-03, AUD-06, AUD-07, AUD-13, AUD-16
- Status: CI VERIFIED

### Goal and boundary

Add production `GET /products` and `GET /products/{id}` endpoints. Both are
anonymous by the approved D-05 policy; responses are mapped DTOs and missing
Products return a safe 404. Product writes and ownership enforcement remain
later P9 increments.

### Files changed

| File | Change | Why |
|---|---|---|
| `ProductService.java` | Adds repository-backed list and ID lookup methods | Keep Product read logic out of the controller |
| `ProductController.java` | Adds public list/single GET mappings | Expose the approved Product read contract |
| `ProductNotFoundException.java`; `ApiExceptionHandler.java` | Maps missing Products to 404 Problem Details | Model expected missing-resource failures as 4XX |
| `ProductReadIntegrationTests.java` | Tests anonymous list/read, response mapping and 404 | Prove production Product reads through MockMvc and MongoDB |
| `AuthorizationIntegrationTests.java` | Removes the obsolete test-only Product probe | Keep one unambiguous production `/products` mapping |
| `PLAN.md`, `README.md`, study/audit docs | Document endpoints, concepts and evidence boundary | Keep auditor instructions and traceability current |

### Verification

| Command/test | Expected | Actual result |
|---|---|---|
| Focused `ProductReadIntegrationTests` | Exercise anonymous Product list/read and missing-resource paths | Exit 0; `BUILD SUCCESS`; 3 tests passed; Maven time 4.758 seconds |
| Focused `AuthorizationIntegrationTests` | Confirm the P7 authorization suite still passes with the production Product controller | Exit 0; `BUILD SUCCESS`; 5 tests passed; Maven time 5.025 seconds |
| Complete Maven `clean verify -Dmaven.compiler.showDeprecation=true` | Run the full suite with public Product reads | Exit 0; `BUILD SUCCESS`; 69 tests, 0 failures/errors/skips; Maven time 9.943 seconds; no new deprecation warning |
| `docker compose down` | Remove disposable MongoDB test infrastructure | Exit 0; MongoDB container and network removed |
| Gitea feature workflow run 2097 | Repeat verification for exact pushed commit `14d3f77` | Passed; exact SHA verified; CI reported `success` |

P9.1 is CI verified. Product writes remain outside this increment.

## 2026-07-17 â€” P9.2 â€” Authenticated Product creation

- Branch: `feature/product-crud`
- Proposed commit message: `feat(product): add authenticated Product creation`
- Requirement IDs: REQ-F02, REQ-A02, REQ-A03, REQ-S02, REQ-O02
- Study modules: S-04, S-06, S-07, S-09, S-10
- Audit items: AUD-03, AUD-05, AUD-08, AUD-13, AUD-16
- Status: CI VERIFIED

### Goal and boundary

Add `POST /products` for authenticated `user` and `admin` roles. The controller
passes the JWT subject to the service as the owner; the request DTO has no owner
field and a spoofed JSON `userId` cannot override it. Successful creation returns
201 with a `Location` header. Anonymous requests return 401 and invalid fields
return 400. Product update/delete remain later P9 increments.

### Files changed

| File | Change | Why |
|---|---|---|
| `ProductService.java` | Adds repository-backed create method | Construct the Product with trusted ownership in the service layer |
| `ProductController.java` | Adds secured `POST /products` | Expose the authenticated creation contract and generated Location |
| `ProductCreateIntegrationTests.java` | Tests user/admin success, spoofed-owner rejection, anonymous 401 and invalid 400 | Prove authorization, validation and persistence behavior through MockMvc and MongoDB |
| `PLAN.md`, `README.md`, study/audit docs | Record P9.2 scope, concepts, endpoint usage and local evidence | Keep requirements and auditor instructions traceable |

### Verification

| Command/test | Expected | Actual result |
|---|---|---|
| Focused `ProductCreateIntegrationTests` | Exercise Product create success and failure paths | Exit 0; `BUILD SUCCESS`; 4 tests passed; Maven time 5.915 seconds after Mongo startup |
| Focused Product create/read/authorization suite | Confirm P9.2 behavior and P9.1/P7 regressions | Exit 0; `BUILD SUCCESS`; 12 tests, 0 failures/errors/skips; Maven time 7.003 seconds |
| Complete Maven `clean verify "-Dmaven.compiler.showDeprecation=true"` | Run the full suite with authenticated Product creation | Exit 0; `BUILD SUCCESS`; 73 tests, 0 failures/errors/skips; Maven time 11.798 seconds; no new deprecation warning |
| `docker compose down` | Remove disposable MongoDB test infrastructure | Exit 0; MongoDB container and network removed |
| Gitea feature workflow run 2099 | Repeat verification for exact pushed commit `74fb877` | Passed; exact SHA verified; CI reported `success` |

P9.2 is CI verified. Product update/delete remain outside this increment.

## 2026-07-17 â€” P9.3 â€” Owner/admin Product update

- Branch: `feature/product-crud`
- Proposed commit message: `feat(product): add owner-admin Product update`
- Requirement IDs: REQ-F02, REQ-A02, REQ-A03, REQ-E01, REQ-S02, REQ-O02
- Study modules: S-04, S-06, S-07, S-09, S-10
- Audit items: AUD-03, AUD-05, AUD-07, AUD-08, AUD-13, AUD-16
- Status: CI VERIFIED

### Goal and boundary

Add full-replacement `PUT /products/{id}` for the stored owner or an admin.
`ProductAuthorizationService` checks ownership before the service mutates the
document. The update DTO cannot change ownership. Owner/admin success, anonymous
401, non-owner 403 with no mutation, invalid 400 and admin missing-Product 404
are covered. Product deletion remains P9.4.

### Files changed

| File | Change | Why |
|---|---|---|
| `ProductAuthorizationService.java` | Adds a repository-backed owner check for method security | Reject non-owners before update mutation |
| `ProductService.java` | Adds full-replacement update logic | Keep persistence mutation and owner preservation out of the controller |
| `ProductController.java` | Adds secured `PUT /products/{id}` | Expose the owner/admin update contract |
| `ProductUpdateAuthorizationIntegrationTests.java` | Tests owner/admin success, spoofed-owner resistance, 401, 403/no mutation, 400 and 404 | Prove authorization, validation and persistence behavior through MockMvc and MongoDB |
| `PLAN.md`, `README.md`, study/audit docs | Record P9.3 scope, concepts, endpoint usage and local evidence | Keep requirements and auditor instructions traceable |

### Verification

| Command/test | Expected | Actual result |
|---|---|---|
| Focused `ProductUpdateAuthorizationIntegrationTests` | Exercise Product update authorization and failure paths | Exit 0; `BUILD SUCCESS`; 6 tests passed; Maven time 4.627 seconds |
| Focused Product create/read/update/authorization suite | Confirm P9.3 behavior and P9.1/P9.2/P7 regressions | Exit 0; `BUILD SUCCESS`; 18 tests, 0 failures/errors/skips; Maven time 5.186 seconds |
| Complete Maven `clean verify "-Dmaven.compiler.showDeprecation=true"` | Run the full suite with owner/admin Product update | Exit 0; `BUILD SUCCESS`; 79 tests, 0 failures/errors/skips; Maven time 9.280 seconds; no new deprecation warning |
| `docker compose down` | Remove disposable MongoDB test infrastructure | Exit 0; MongoDB container and network removed |
| Gitea feature workflow run 2102 | Repeat verification for exact pushed commit `23e0c4a` | Passed; exact SHA verified; CI reported `success` |

P9.3 is CI verified. Product deletion remains outside this increment.

## 2026-07-17 â€” P9.4 â€” Owner/admin Product deletion

- Branch: `feature/product-crud`
- Proposed commit message: `feat(product): add owner-admin Product deletion`
- Requirement IDs: REQ-F02, REQ-A02, REQ-A03, REQ-E01, REQ-O02
- Study modules: S-04, S-07, S-09, S-10
- Audit items: AUD-03, AUD-05, AUD-07, AUD-13, AUD-16
- Status: CI VERIFIED

### Goal and boundary

Add owner/admin `DELETE /products/{id}` with `204 No Content`. Ownership is
checked before deletion; non-owners receive 403 without mutation. Admin missing
Products return 404, owner missing IDs return 403, and deleting one Product does
not delete any other Product or User. HTTPS remains P10 work.

### Files changed

| File | Change | Why |
|---|---|---|
| `ProductService.java` | Adds existence-checked Product deletion | Keep deletion narrow and map missing resources safely |
| `ProductController.java` | Adds secured `DELETE /products/{id}` | Expose the owner/admin 204 contract |
| `ProductDeletionAuthorizationIntegrationTests.java` | Tests owner/admin success, no cascade, 401, 403/no mutation and missing-resource behavior | Prove authorization and deletion boundaries through MockMvc and MongoDB |
| `PLAN.md`, `README.md`, study/audit docs | Record P9.4 scope, endpoint usage, concepts and local evidence | Keep requirements and auditor instructions traceable |

### Verification

| Command/test | Expected | Actual result |
|---|---|---|
| Focused `ProductDeletionAuthorizationIntegrationTests` | Exercise Product delete authorization and missing-resource paths | Exit 0; `BUILD SUCCESS`; 6 tests passed; Maven time 4.994 seconds |
| Focused Product CRUD/authorization suite | Confirm P9.4 behavior and P9.1–P9.3 regressions | Exit 0; `BUILD SUCCESS`; 24 tests, 0 failures/errors/skips; Maven time 5.394 seconds |
| Complete Maven `clean verify "-Dmaven.compiler.showDeprecation=true"` | Run the full suite with Product deletion | Exit 0; `BUILD SUCCESS`; 85 tests, 0 failures/errors/skips; Maven time 9.731 seconds; no new deprecation warning |
| `docker compose down` | Remove disposable MongoDB test infrastructure | Exit 0; MongoDB container and network removed |
| Gitea feature workflow run 2104 | Repeat verification for exact pushed commit `6a0ee99` | Passed; exact SHA verified; CI reported `success` |

P9.4 is CI verified. Product CRUD is complete; HTTPS and hardening remain P10.

## 2026-07-17 â€” P10.1 â€” Local HTTPS profile

- Branch: `security/transport-hardening`
- Proposed commit message: `security(transport): add local HTTPS profile`
- Requirement IDs: REQ-S05, REQ-O01
- Study modules: S-12, S-10
- Audit items: AUD-01, AUD-12, AUD-16
- Status: CI VERIFIED (manual HTTPS behavior separately verified)

### Goal and boundary

Add an opt-in `https` Spring profile on port 8443. The profile reads a PKCS#12
keystore path and password from environment variables, so private key material
and passwords remain outside Git. Document disposable self-signed certificate
generation and an explicit local `curl -k` call. Production trust, certificate
issuance and broader hardening remain outside P10.1.

### Files changed

| File | Change | Why |
|---|---|---|
| `src/main/resources/application-https.properties` | Configures opt-in TLS on 8443 with environment-supplied PKCS#12 settings | Keep normal HTTP startup unchanged while making local HTTPS reproducible |
| `README.md` | Documents keytool generation, environment variables, startup and curl call | Give an auditor a safe repeatable local procedure |
| `docs/STUDY_GUIDE.md` | Explains profiles, keystores, self-signed trust and `curl -k` limits | Connect the configuration to the TLS concepts |
| `docs/AUDIT_PREP.md`, `PLAN.md` | Records D-07 and local HTTPS evidence boundary | Keep the transport decision and audit status traceable |

### Verification

| Command/test | Expected | Actual result |
|---|---|---|
| `keytool -genkeypair` with temporary PKCS#12 path under `$env:TEMP` | Generate disposable self-signed local certificate | Exit 0; temporary keystore created outside the repository and removed after the test |
| Packaged JAR with `--spring.profiles.active=https` | Bind TLS on port 8443 | Startup log selected `https`; local HTTPS listener responded |
| `curl.exe -k -i https://localhost:8443/products` | Receive a real HTTPS API response | HTTP 200; `Content-Type: application/json`; body `[]` |
| Complete Maven `clean verify "-Dmaven.compiler.showDeprecation=true"` | Preserve all application behavior with the new resource | Exit 0; `BUILD SUCCESS`; 85 tests, 0 failures/errors/skips; Maven time 9.240 seconds |
| `docker compose down` | Remove disposable MongoDB test infrastructure | Exit 0; MongoDB container and network removed |
| Gitea feature workflow run 2106 | Build and test exact pushed commit `2441690` | Passed; exact SHA verified; CI reported `success` |

P10.1 is CI build-verified and manually HTTPS-verified. The manual certificate
and TLS response evidence remains local by design.

## 2026-07-17 — P10.2 — Local bind-address hardening

- Branch: `security/transport-hardening`
- Proposed commit message: `security(config): bind local server to loopback by default`
- Requirement IDs: REQ-S02, REQ-S05, REQ-O01
- Study modules: S-10, S-12
- Audit items: AUD-01, AUD-12
- Status: CI VERIFIED

### Goal and boundary

Make an ordinary local run listen on loopback by default, reducing accidental
LAN exposure. `SERVER_ADDRESS` remains an explicit override for container or
deployment environments. This increment does not claim firewall protection,
change authorization, or alter the HTTPS certificate procedure.

### Files changed

| File | Change | Why |
|---|---|---|
| `src/main/resources/application.properties` | Sets `server.address=${SERVER_ADDRESS:127.0.0.1}` | Make the safe local bind explicit while preserving an operator override |
| `ApplicationNetworkConfigurationTests.java` | Verifies the default and override property resolution | Prevent accidental removal or inversion of the configuration boundary |
| `README.md` | Documents loopback default, override and corrected HTTPS status | Keep operator instructions and security claims accurate |
| `PLAN.md`, `docs/STUDY_GUIDE.md`, `docs/AUDIT_PREP.md` | Records the decision, concepts and evidence boundary | Keep P10 traceability synchronized |

### Verification

| Command/test | Expected | Actual result |
|---|---|---|
| `ApplicationNetworkConfigurationTests`, `ApplicationNetworkOverrideConfigurationTests` | Resolve loopback default and explicit `SERVER_ADDRESS` override | Exit 0; 2 tests passed; Maven time 4.024 seconds |
| Complete Maven `clean verify "-Dmaven.compiler.showDeprecation=true"` | Preserve the full application suite | Exit 0; `BUILD SUCCESS`; 87 tests, 0 failures/errors/skips; Maven time 11.005 seconds; no new compiler deprecation warning |
| Gitea feature workflow run 2108 | Repeat verification for exact pushed commit `68890e1` | Passed; exact SHA verified; CI reported `success` |

P10.2 is CI verified. The loopback default remains a local exposure boundary;
an explicit `SERVER_ADDRESS` override still requires deployment network policy.

## 2026-07-17 — P10.3 — Fail-closed secretless security

- Branch: `security/transport-hardening`
- Proposed commit message: `security(auth): deny protected routes without JWT secret`
- Requirement IDs: REQ-A01, REQ-A02, REQ-S03, REQ-O01
- Study modules: S-09, S-10
- Audit items: AUD-04, AUD-05, AUD-15
- Status: CI VERIFIED

### Goal and boundary

Keep public registration and Product reads usable when `JWT_SECRET` is absent,
but never let that absence disable the web security filter. A deny-by-default
filter chain returns 403 for protected routes. JWT-enabled behavior and role
authorization remain unchanged when the decoder is configured.

### Files changed

| File | Change | Why |
|---|---|---|
| `SecurityConfiguration.java` | Select a JWT chain when `JwtDecoder` exists and a deny-by-default chain otherwise | Fail closed without inventing or logging a signing secret |
| `SecretlessSecurityIntegrationTests.java` | Tests protected-route denial and public registration validation without `JWT_SECRET` | Prove the security boundary through MockMvc |
| `ApiErrorHandlingTests.java` | Disables filters for its test-only MVC controller | Keep error-handler tests focused on MVC validation rather than production authorization |
| `README.md`, `PLAN.md`, study/audit docs | Explain secretless behavior and evidence | Keep the operational and audit contracts accurate |

### Verification

| Command/test | Expected | Actual result |
|---|---|---|
| `SecretlessSecurityIntegrationTests` | Deny protected User list and preserve public registration validation | Exit 0; 2 tests passed; Maven time 4.787 seconds |
| `ApiErrorHandlingTests`, `SecretlessSecurityIntegrationTests` | Preserve error handling and new security behavior | Exit 0; 4 tests passed; Maven time 4.952 seconds |
| Complete Maven `clean verify "-Dmaven.compiler.showDeprecation=true"` | Preserve the full application suite | Exit 0; `BUILD SUCCESS`; 89 tests, 0 failures/errors/skips; Maven time 10.611 seconds; no new compiler deprecation warning |
| Gitea feature workflow run 2110 | Repeat verification for exact pushed commit `e1728b8` | Passed; exact SHA verified; CI reported `success` |

P10.3 is CI verified. Missing JWT configuration no longer disables the web
security filter for protected routes.

## 2026-07-17 — P10.4 — Security response-header evidence

- Branch: `security/transport-hardening`
- Proposed commit message: `test(security): verify standard response headers`
- Requirement IDs: REQ-S02, REQ-S05, REQ-O01
- Study modules: S-09, S-10, S-12
- Audit items: AUD-12, AUD-15
- Status: CI VERIFIED

### Goal and boundary

Verify Spring Security's existing `X-Content-Type-Options: nosniff` and
`X-Frame-Options: DENY` defaults on both the JWT-enabled and secretless filter
chains. Do not add redundant custom headers. HSTS remains an HTTPS-only manual
concern and is not asserted on HTTP MockMvc responses.

### Files changed

| File | Change | Why |
|---|---|---|
| `AuthControllerSecurityIntegrationTests.java` | Asserts standard headers on a JWT-enabled login response | Prove headers are present on the authenticated configuration |
| `SecretlessSecurityIntegrationTests.java` | Asserts standard headers on a secretless denied response | Prove fail-closed configuration retains the same baseline headers |
| `PLAN.md`, study/audit docs | Record header policy and evidence boundary | Keep the hardening review traceable |

### Verification

| Command/test | Expected | Actual result |
|---|---|---|
| Focused JWT and secretless security tests | Verify both headers on both chains | Exit 0; 8 tests passed; Maven time 5.555 seconds |
| Complete Maven `clean verify "-Dmaven.compiler.showDeprecation=true"` | Preserve the full application suite | Exit 0; `BUILD SUCCESS`; 89 tests, 0 failures/errors/skips; Maven time 10.205 seconds; no new compiler deprecation warning |
| Gitea feature workflow run 2112 | Repeat verification for exact pushed commit `d546012` | Passed; exact SHA verified; CI reported `success` |

P10.4 is CI verified. Standard response-header defaults are now covered on both
security filter chains; HSTS remains an HTTPS-only evidence item.

## 2026-07-17 — P10.5 — HTTP MongoDB input-safety evidence

- Branch: `security/transport-hardening`
- Proposed commit message: `test(mongodb): verify HTTP input remains query data`
- Requirement IDs: REQ-S02, REQ-S04, REQ-O01
- Study modules: S-05, S-06, S-10
- Audit items: AUD-08, AUD-11
- Status: CI VERIFIED

### Goal and boundary

Complete the HTTP side of the MongoDB injection review without changing
production query code. An operator-like email is rejected by DTO validation
before persistence, and an operator-like Product path ID is passed through the
derived `findById` path and returns the ordinary 404 response.

### Files changed

| File | Change | Why |
|---|---|---|
| `UserRegistrationControllerIntegrationTests.java` | Tests operator-like email text receives 400 and writes nothing | Prove validation blocks unsafe input before repository access |
| `ProductReadIntegrationTests.java` | Tests operator-like Product ID receives 404 | Prove path input remains a bound ID value |
| `README.md`, `PLAN.md`, study/audit docs | Record the final P10 input-safety evidence | Keep the MongoDB review and operator guidance traceable |

### Verification

| Command/test | Expected | Actual result |
|---|---|---|
| Focused User registration/Product read tests | Exercise both HTTP input boundaries | Exit 0; 10 tests passed; Maven time 5.086 seconds |
| Complete Maven `clean verify "-Dmaven.compiler.showDeprecation=true"` | Preserve the full application suite | Exit 0; `BUILD SUCCESS`; 91 tests, 0 failures/errors/skips; Maven time 9.423 seconds; no new compiler deprecation warning |
| Gitea feature workflow run 2114 | Repeat verification for exact pushed commit `937ec83` | Passed; exact SHA verified; CI reported `success` |

P10.5 is CI verified. AUD-11 now has repository and production-controller
evidence for the reviewed MongoDB input paths.

## 2026-07-17 — P10.6 — Final error/configuration hardening review

- Branch: `security/transport-hardening`
- Proposed commit message: `security(config): make error responses fail safe`
- Requirement IDs: REQ-E01, REQ-E02, REQ-S03, REQ-O01
- Study modules: S-07, S-10, S-12
- Audit items: AUD-08, AUD-10, AUD-16
- Status: CI VERIFIED

### Goal and boundary

Make Spring Boot's safe defaults for framework-generated unexpected error
responses explicit. The settings suppress messages, stack traces and exception
class names in client responses; they do not suppress server-side diagnostics.
The increment also records the final P10 review of logs, error payloads,
configuration, dependency declarations and security headers. It does not claim
to be a dependency vulnerability scan or a production monitoring review.

### Files changed

| File | Change | Why |
|---|---|---|
| `src/main/resources/application.properties` | Declares fail-safe error response settings | Prevent accidental disclosure if framework defaults change or are overridden |
| `ApplicationErrorConfigurationTests.java` | Verifies the three resolved defaults | Keep the security configuration review executable |
| `README.md` | Corrects the 92-test count and explains the error settings | Keep operator instructions and claims accurate |
| `PLAN.md`, `docs/STUDY_GUIDE.md`, `docs/AUDIT_PREP.md` | Records P10.6 scope and evidence boundary | Keep the hardening review traceable |

### Verification

| Command/test | Expected | Actual result |
|---|---|---|
| `ApplicationErrorConfigurationTests` | Resolve all three fail-safe error defaults | Exit 0; 1 test passed; Maven time 4.424 seconds |
| Complete Maven `clean verify "-Dmaven.compiler.showDeprecation=true"` | Preserve the full application suite | Exit 0; `BUILD SUCCESS`; 92 tests, 0 failures/errors/skips; Maven time 10.856 seconds; no new compiler deprecation warning |
| Docker Compose MongoDB service | Supply disposable persistence for Spring integration tests | Container became healthy before verification and was stopped and removed afterward |
| Gitea feature workflow run 2116 | Repeat verification for exact pushed commit `622589b` | Passed; exact SHA verified; CI reported `success` |

P10.6 is CI verified. The final P10 review found no additional production code
gap beyond the explicit fail-safe error configuration recorded above.

## 2026-07-17 — P11.1 — Explicit anonymous controller methods

- Branch: `security/transport-hardening`
- Proposed commit message: `security(auth): annotate public controller methods`
- Requirement IDs: REQ-Q03, REQ-A01, REQ-F04
- Study modules: S-09, S-10
- Audit items: AUD-04, AUD-06, AUD-15
- Status: CI VERIFIED

### Goal and boundary

Close the explicit `@PermitAll` audit requirement by marking public User
registration and Product read methods as intentionally anonymous. The existing
request-level filter-chain matchers remain in place, so this increment documents
the method boundary without broadening any endpoint access.

### Files changed

| File | Change | Why |
|---|---|---|
| `UserController.java` | Adds `@PermitAll` to registration | Make public registration intent explicit at the method boundary |
| `ProductController.java` | Adds `@PermitAll` to list and single-read methods | Make anonymous Product reads explicit and auditable |
| `docs/AUDIT_PREP.md`, `PLAN.md`, `docs/STUDY_GUIDE.md` | Records annotation evidence and concept boundary | Keep the mandatory annotation traceable |

### Verification

| Command/test | Expected | Actual result |
|---|---|---|
| `UserRegistrationControllerIntegrationTests`, `ProductReadIntegrationTests` | Exercise anonymous registration and Product list/read methods | Exit 0; 10 tests passed; Maven time 5.631 seconds |
| Complete Maven `clean verify "-Dmaven.compiler.showDeprecation=true"` | Preserve the full application suite | Exit 0; `BUILD SUCCESS`; 92 tests, 0 failures/errors/skips; Maven time 10.697 seconds; no new compiler deprecation warning |
| Docker Compose MongoDB service | Supply disposable persistence for Spring integration tests | Container became healthy before verification and was stopped and removed afterward |
| Gitea feature workflow run 2118 | Repeat verification for exact pushed commit `36b0c6d` | Passed; exact SHA verified; CI reported `success` |

P11.1 is CI verified. The required `@PermitAll` evidence is now complete.

## 2026-07-17 — P11.2 — Audit scenario reconciliation

- Branch: `security/transport-hardening`
- Proposed commit message: `docs(audit): reconcile verified scenarios`
- Requirement IDs: REQ-F01, REQ-A01, REQ-F02, REQ-O01
- Study modules: S-09, S-10, S-11
- Audit items: AUD-01, AUD-02, AUD-04, AUD-05, AUD-07, AUD-16
- Status: LOCALLY VERIFIED (documentation review; pending approved push and Gitea run)

### Goal and boundary

Bring the manual scenario register into agreement with the evidence already
recorded for User CRUD, token failures and Product CRUD. Four duplicate stale
`NOT IMPLEMENTED` rows are removed; the detailed rows with CI evidence remain.
AUD-01 is deliberately left `PARTIAL` until a fresh-clone startup procedure is
actually executed.

### Files changed

| File | Change | Why |
|---|---|---|
| `docs/AUDIT_PREP.md` | Promotes AUD-02 and token-failure rows; removes duplicate stale Product rows | Prevent the audit register from contradicting verified evidence |
| `PLAN.md`, `docs/STUDY_GUIDE.md` | Records P11.2 scope and the clean-clone boundary | Keep the handoff sequence explicit |

### Verification

| Check | Expected | Actual result |
|---|---|---|
| `git diff --check` | No whitespace errors in the documentation update | Passed |
| Cross-check against existing Gitea evidence | Every promoted row names an existing production test/run | Passed; no application code changed |

P11.2 is locally verified as a documentation reconciliation. AUD-01 remains
the next evidence gap for the clean-clone increment.

## 2026-07-17 — P11.3 — Clean-clone startup verification

- Branch: `security/transport-hardening`
- Proposed commit message: `docs(audit): record clean-clone startup`
- Requirement IDs: REQ-O01, REQ-E02, REQ-S03
- Study modules: S-01, S-03, S-10, S-12
- Audit items: AUD-01, AUD-12, AUD-16
- Status: LOCALLY VERIFIED (pending approved push and Gitea run)

### Goal and boundary

Execute the README startup procedure from a fresh disposable clone rather than
the working directory. The clone was built, tested and packaged against a
disposable Docker MongoDB service; its JAR then served the public Product read
over loopback. No application source changed in this increment.

### Files changed

| File | Change | Why |
|---|---|---|
| `docs/AUDIT_PREP.md` | Marks AUD-01 `AUDIT READY` with clean-clone evidence | Close the auditor startup gap with a reproducible result |
| `PLAN.md`, `docs/STUDY_GUIDE.md` | Records P11.3 scope and evidence boundary | Keep the final handoff traceable |

### Verification

| Check | Expected | Actual result |
|---|---|---|
| Fresh clone of `security/transport-hardening` | Obtain pushed source without working-tree state | Clone completed at commit `4ea38b5` in a disposable TEMP path |
| Complete Maven `clean verify` in the clone | Build and test the clean checkout | Exit 0; `BUILD SUCCESS`; 92 tests, 0 failures/errors/skips; Maven time 13.050 seconds |
| Packaged JAR `GET /products` | Receive a real public response over loopback | HTTP 200; `Content-Type: application/json`; body `[]`; standard security headers present |
| Cleanup | Leave no temporary process, container, network or clone | Java process stopped; Compose service/network removed; clone deleted |

P11.3 is locally verified. AUD-01 is now `AUDIT READY`; final P11 closure still
requires the approved documentation push and verification on `main`.

## 2026-07-17 — P11.4 — Final audit-handoff evidence

- Branch: `security/transport-hardening`
- Proposed commit message: `docs(audit): finalize handoff evidence`
- Requirement IDs: REQ-O01, REQ-O02, REQ-S05
- Study modules: S-10, S-11, S-12
- Audit items: AUD-01, AUD-12, AUD-16
- Status: LOCALLY VERIFIED (pending approved push and main-branch CI)

### Goal and boundary

Finalize the feature-branch audit register after P11.1–P11.3. AUD-12 is marked
`AUDIT READY` because the documented disposable HTTPS procedure was executed;
AUD-16 now includes every P11 feature/documentation workflow. This increment
does not pretend that a feature branch is `main` or that a merge has occurred.

### Files changed

| File | Change | Why |
|---|---|---|
| `docs/AUDIT_PREP.md` | Promotes HTTPS evidence and records P11 workflow runs | Make the final evidence boundary explicit |
| `PLAN.md`, `docs/STUDY_GUIDE.md` | Records P11.4 and the main-branch gate | Prevent an unverified completion claim |

### Verification

| Check | Expected | Actual result |
|---|---|---|
| `git diff --check` | No whitespace errors in the handoff update | Passed |
| Gitea runs 2118, 2119, 2121 and 2122 | P11 feature/documentation commits pass CI | All completed with `success` for their exact SHAs |
| Feature branch status | Local and remote refs agree | Verified before this documentation update; main merge remains pending |

P11.4 is locally verified. P11 can close only after this approved documentation
commit is pushed, the branch is manually merged to `main`, and the resulting
`main` CI run passes.

## 2026-07-17 — P11.5 — Merged-main closure

- Branch: `security/transport-hardening`
- Proposed commit message: `docs(audit): record merged-main closure`
- Requirement IDs: REQ-O01, REQ-O02
- Study modules: S-10, S-11
- Audit items: AUD-01, AUD-16
- Status: CI VERIFIED (main)

### Goal and boundary

Record the final handoff after PR #11 merged the completed P10/P11 work into
`main`. The merge commit and its own workflow run are the closure evidence; this
entry does not add features or imply that the optional bonus phases were done.

### Files changed

| File | Change | Why |
|---|---|---|
| `README.md` | Identifies the 92-test suite as CI-verified on `main` | Align the operator-facing status with the final evidence |
| `docs/AUDIT_PREP.md` | Adds merged-main run 2125 to AUD-16 | Tie CI evidence to the final ref |
| `PLAN.md`, `docs/STUDY_GUIDE.md` | Closes the P11 gate and explains the boundary | Make the completion claim auditable |

### Verification

| Check | Expected | Actual result |
|---|---|---|
| PR #11 merge | Merge `security/transport-hardening` into `main` | Merged; commit `77ca05180edd2ecfb8eeec1957e218405e662cbe` |
| Gitea main workflow run 2125 | Verify the exact merged `main` ref | Completed with `success` for `77ca051` |
| Remote refs | Confirm final branch state | `main` points to `77ca051`; feature branch remains at `9c1edc4` |

P11 is complete for the mandatory scope. Bonus phases B1/B2 remain intentionally
unimplemented and outside the final handoff.
