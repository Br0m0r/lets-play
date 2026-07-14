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
