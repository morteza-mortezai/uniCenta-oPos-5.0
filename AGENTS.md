# AGENTS.md — Working Agreement for AI Coding Agents

This repository is a fork of **uniCenta oPOS 5.0**, adapted for an Iranian
market deployment. This file is the entry point for any AI coding agent
working here. Read it before touching code, and read the deeper documents in
`docs/` for details.

> Language convention: team communication and documentation are in **Dutch**
> in some existing files (`CLAUDE.md`, `.planning/`), but the documentation
> system under `docs/` and this file are written in **English** so they are
> usable by both humans and agents. Code identifiers stay in **English**.

---

## 1. What this project is (short version)

- A desktop Point-of-Sale application (Java Swing, some JavaFX) for a
  baseball/softball club (HSC Jeka, Breda) in the Iranian market.
- Build: **Maven**, Java **11** source/target, packaged as
  `target/unicentaopos.jar` plus `target/lib/`.
- Database: **MariaDB** is the intended primary database; MySQL, PostgreSQL,
  Derby and SQLite are also supported by the data layer. The **default
  out-of-the-box** backend in `AppConfig` is embedded **Derby**.
- Entry point: `com.unicenta.pos.forms.StartPOS`.
- Persian/Jalali support is **partially implemented** (see
  `docs/features/PERSIAN_LOCALIZATION.md` and
  `docs/features/JALALI_CALENDAR.md`). Iranian accounting, tax/invoicing and
  payment-terminal integration are **not implemented or unverified**.

Full overview: `docs/project/PROJECT_OVERVIEW.md`.

---

## 2. Critical rules (non-negotiable)

These sixteen rules exist because this fork has a large amount of inherited
upstream code, a partially finished localization effort, and a live
production target. Breaking them creates silent data corruption or
unmergeable history.

1. **Inspect existing code before writing any.** Locate the real class, read
   the surrounding methods, and understand how the feature is currently wired
   before proposing a change. Never guess a class name or API.
2. **Do not perform unnecessary refactoring.** Keep changes minimal and
   local. Do not rename, reformat, reorganize packages or "clean up" upstream
   code as a side effect of a feature.
3. **Do not upgrade dependencies, Java, Maven, or plugins without explicit
   authorization.** `pom.xml` is a compatibility contract (Java 11, JavaFX
   17.0.2, JasperReports 6.4.0, ICU4J 57.1, etc.). Version bumps must be a
   separate, approved task with a test plan.
4. **Do not change the database schema without fully understanding it.**
   Every schema change must touch the per-engine SQL scripts
   (`*-create.sql`, `*-upgrade_master.sql`) consistently and preserve upgrade
   paths for existing installs. Never edit only one engine.
5. **Preserve backward compatibility.** Existing configuration keys, resource
   names, database columns, printer templates and report definitions are used
   by deployed installations. Removing or renaming them breaks live data.
6. **Keep business logic and the database Gregorian.** Only presentation and
   user input are converted for Jalali. SQL date literals, `Datas.TIMESTAMP`,
   `PreparedSentence`, `DataWriteUtils` and date filters must stay Gregorian.
7. **Update documentation when behaviour changes.** If you change a path,
   class, config key, command, or status, update the relevant file under
   `docs/` in the same change.
8. **Distinguish facts from assumptions.** Label statements as
   **Implemented**, **Partially implemented**, **Planned**, or **Unknown**.
   Every factual claim about the codebase must be traceable to a file/class.
9. **Never invent details.** If you cannot verify a class, method, config key,
   table or behaviour, write `Status: Unknown - Requires further investigation.`
   instead of filling the gap.
10. **Make small, incremental changes.** One logical change per commit/PR.
    Prefer many small edits over one large rewrite. Keep the working tree
    reviewable.
11. **Run the tests after changes.** At minimum build and run the affected
    tests. Report exactly what you ran and the result. Do not claim a test
    passed if you did not run it.
12. **Do not remove existing functionality.** Commenting out, deleting, or
    bypassing upstream features (payments, printers, reports, roles) is not an
    acceptable way to make a change compile. Ask first.
13. **Respect the module boundaries.** Use the existing data-access layer
    (`DataLogicSales`, `DataLogicSystem`, `Session`, `PreparedSentence`) and
    the existing `Formats` facade. Do not open raw JDBC connections from UI
    code.
14. **Do not hardcode locale-specific text or formats in Java.** Use resource
    bundles (`*_messages*.properties`), `AppLocal`, and `Formats`. Literal
    Persian strings in `.java` should be avoided; the existing hardcoded
    strings are technical debt, not a pattern to copy.
15. **Do not touch generated/build output or secrets.** `target/`, local
    config (`~/unicentaopos.properties`), `derby.log`, `COM1`, and database
    credentials are out of scope. Never commit them.
16. **When in doubt, stop and report.** State what you found, what is
    uncertain, and what you would need to proceed. A clear blocked report is
    better than an invented implementation.

---

## 3. Where things live

| Concern | Location |
|---|---|
| Startup / lifecycle | `src/main/java/com/unicenta/pos/forms/StartPOS.java`, `JRootApp.java`, `JRootFrame.java` |
| Configuration defaults | `src/main/java/com/unicenta/pos/forms/AppConfig.java` (`loadDefault()`) |
| Configuration UI | `src/main/java/com/unicenta/pos/config/` |
| Sales / checkout | `src/main/java/com/unicenta/pos/sales/` (`JPanelTicket`, `JTicketsBag*`, `TaxesLogic`) |
| Tickets model | `src/main/java/com/unicenta/pos/ticket/` (`TicketInfo`, `TicketLineInfo`, `TaxInfo`) |
| Payments | `src/main/java/com/unicenta/pos/payment/` |
| Printing | `src/main/java/com/unicenta/pos/printer/` (`DeviceTicket`, `TicketParser`, `escpos/`, `javapos/`) |
| Reports | `src/main/java/com/unicenta/pos/reports/` + `src/main/resources/com/unicenta/reports/*.jrxml` + `*.bs` |
| Data access | `src/main/java/com/unicenta/pos/forms/DataLogicSales.java`, `DataLogicSystem.java`, `src/main/java/com/unicenta/data/` |
| Formatting / Jalali | `src/main/java/com/unicenta/format/` |
| DB scripts | `src/main/resources/com/unicenta/pos/scripts/` |
| Menu / ticket templates | `src/main/resources/com/unicenta/pos/templates/` |
| Localization bundles | `src/main/resources/*_messages*.properties` |
| Tests | `src/test/java/com/unicenta/` |

Full map: `docs/architecture/CODEBASE_STRUCTURE.md`.

---

## 4. Build and test (verified)

```bash
mvn clean package
java -jar ./target/unicentaopos.jar
```

Offline / CI-style invocation used in this environment:

```bash
mvn -o -llr -DskipTests package        # build only
mvn -o -llr -Dnet.bytebuddy.experimental=true test   # full test suite
```

Notes:
- `-llr` is `--legacy-local-repository` (needed when the local Maven repo uses
  the legacy layout and the network is unavailable).
- On modern JDKs, Mockito's bundled Byte Buddy needs
  `-Dnet.bytebuddy.experimental=true` for some legacy test classes.
- The application needs a reachable database to start; there is no headless
  UI test.

Full commands and troubleshooting: `docs/development/BUILD_AND_RUN.md` and
`docs/development/TESTING.md`.

---

## 5. Documentation index

Start here, then follow the links:

- `docs/project/PROJECT_OVERVIEW.md` — what the product is
- `docs/project/PRODUCT_VISION.md` — direction for the Iranian fork
- `docs/project/TARGET_MARKET.md` — Iranian market context
- `docs/project/REQUIREMENTS.md` — requirements with status labels
- `docs/architecture/SYSTEM_ARCHITECTURE.md` — runtime architecture
- `docs/architecture/CODEBASE_STRUCTURE.md` — package/file map
- `docs/architecture/DATABASE.md` — schema and migrations
- `docs/architecture/MODULES.md` — feature modules
- `docs/architecture/DATA_FLOW.md` — end-to-end flows
- `docs/development/DEVELOPMENT_GUIDELINES.md` — how to work here
- `docs/development/CODING_STANDARDS.md` — style and conventions
- `docs/development/BUILD_AND_RUN.md` — build/run/debug
- `docs/development/TESTING.md` — test strategy and commands
- `docs/development/DEBUGGING.md` — diagnosing common failures
- `docs/features/PERSIAN_LOCALIZATION.md`
- `docs/features/JALALI_CALENDAR.md`
- `docs/features/IRANIAN_ACCOUNTING.md`
- `docs/features/IRANIAN_PAYMENT_TERMINALS.md`
- `docs/features/TAX_AND_INVOICING.md`
- `docs/decisions/ARCHITECTURE_DECISIONS.md`
- `docs/roadmap/ROADMAP.md`
- `docs/roadmap/KNOWN_ISSUES.md`

---

## 6. Status vocabulary

Use these labels consistently in every document and in code comments:

| Label | Meaning |
|---|---|
| **Status: Implemented** | Verified in source; behaviour can be traced to files/classes. |
| **Status: Partially implemented** | Some code exists, but the feature is incomplete or has known gaps. |
| **Status: Planned - Not verified as implemented.** | Intended work; do not assume any code exists. |
| **Status: Unknown - Requires further investigation.** | Not yet investigated or not verifiable from the repository. |

---

## 7. Hard constraints for this fork

- The Jalali calendar is already implemented and enabled by default
  (`format.calendar=jalali`, `format.calendar.digits=persian`,
  `format.calendar.timezone=Asia/Tehran`). Treat it as an existing, tested
  feature — do not redesign it without a strong reason.
- Persian localization is **partial**: bundles and RTL component orientation
  exist, but fonts, PDF report encoding and ESC/POS Persian output are not
  fully solved.
- Iranian accounting, tax/invoicing and local payment terminals are **not
  verified as implemented**. Do not describe them as done, and do not build
  on assumptions about them.
- `docs/` is currently listed in `.gitignore`. New documentation will not be
  tracked unless the team changes that policy. Do not silently edit
  `.gitignore`; raise it with the maintainers.

See `docs/roadmap/KNOWN_ISSUES.md` for the current list of gaps and risks.
