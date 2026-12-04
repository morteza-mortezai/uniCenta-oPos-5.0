# uniCenta oPOS — Project Context

## About this project

Fork of uniCenta oPOS (open source POS system) for HSC Jeka, a baseball/softball club in Breda.

- **Language**: Java 11
- **UI**: JavaFX 11 + Swing + FlatLaf
- **Build**: Maven (`mvn clean package`)
- **Database**: MariaDB (primary), MySQL, PostgreSQL, Derby, SQLite
- **License**: GPL v3
- **Entry point**: `com.unicenta.pos.forms.StartPOS`

## Conventions

- Communication and documentation in Dutch
- Commit messages in Dutch
- Code and variable names in English (follow existing convention)
- No unnecessary refactoring of upstream code

## Building

```bash
mvn clean package
java -jar ./target/unicentaopos.jar
```

## Testing

```bash
mvn test                          # All tests
mvn test -Dtest=ClassName         # Specific test class
open target/site/jacoco/index.html # Coverage report (after mvn test)
```

- JUnit 4 + Mockito 4.2 + JaCoCo coverage
- Tests in `src/test/java/com/unicenta/` — mirrors the main structure
- Codecov badge + CI check on every PR

## Structure

- `src/main/java/com/unicenta/pos/` — POS core modules
- `src/main/java/com/unicenta/data/` — Data-access layer
- `src/main/java/com/unicenta/beans/` — UI components
- `src/main/resources/` — Reports, templates, localizations
- `src/scripts/` — Start and configuration scripts (bash/bat)
- `.planning/codebase/` — Architecture and codebase documentation

## CI/CD

- GitHub Actions: `ci.yml` (build + test + Codecov), `semgrep.yml` (SAST)
- Branch protection on `main` — always via PR
- CodeRabbit automatic code review on PRs

## Gotchas

- The app requires a database (MariaDB/MySQL) to start — no DB, no UI
- `mockito-junit-jupiter` is in pom.xml but unused (all tests are JUnit 4)
- Logging config is `logback.groovy` (Groovy DSL), not XML
- `src/scripts/` are start scripts, not SQL database scripts
