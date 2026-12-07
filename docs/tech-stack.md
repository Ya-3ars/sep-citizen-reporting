# Technology Stack — City Reports

A study reference for the team, and raw material for the report's *"eingesetzte Technik"*
section. For every technology: **what it is · how it works · why it works that way ·
what it does for us · why we chose it over alternatives.**

Updated 2026-12-07. See [implementation-plan.md](implementation-plan.md) for the
selected contract and task order. The HTML comparison is historical.
For the verified implemented architecture and report-ready rationale, use
[the report package](../report/07-architektur-und-muster.md). General framework
capabilities below do not establish that every capability is used in this code.

---

## At-a-glance overview

| Layer | Technology | Version | Role |
|-------|-----------|---------|------|
| Backend language | Java | 17 | Server-side logic |
| Backend framework | Spring Boot | 3.3.5 | Web API + wiring |
| Persistence | Spring Data JPA (Hibernate) | via Boot 3.3.5 | Object ↔ table mapping |
| Database | PostgreSQL | 16 in Compose | Persistent local data and photo bytes |
| Validation | Explicit ReportRules / PhotoService checks | project code | Input and decoded image checking |
| HTTP server | Spring MVC / embedded Tomcat | via Boot | Local loopback API |
| Backend build | Maven Wrapper | 3.9.9 | Build + dependencies |
| Android language | Java | (source compat 11) | App logic |
| Android UI | XML layouts + AndroidX Views | AppCompat 1.6.1, ConstraintLayout 2.1.4, Material 1.10.0 | Screens |
| Android build | Gradle (AGP 9.4.1) | wrapper | Build + dependencies |
| Web framework | React | 19 | Staff dashboard UI |
| Web build/dev server | Vite | 8 | Dev server + bundler |
| Web linter | oxlint | 1 | Static code checks |
| Maps (selected) | OSMDroid + Leaflet + OSM | 6.1.20 / 1.9.4 | Android picker and web detail map |
| Architecture style | Layered + REST client-server | — | Overall shape |

---

## Backend

### Java 17
- **What:** A statically-typed, compiled, object-oriented language running on the JVM.
- **How:** Source compiles to bytecode; the JVM executes it (and JIT-compiles hot paths to native code). Strong typing catches many errors at compile time.
- **Why that way:** "Write once, run anywhere" via the JVM; the type system and mature tooling favour large, maintainable codebases.
- **For us:** The backend language. Version 17 is a Long-Term-Support release and is the backend target. The Android Gradle daemon uses its separately configured JDK 25.
- **Chosen over:** The brief permits Java and/or JavaScript/TypeScript. We selected Java for Spring and the team's Java knowledge.

### Spring Boot 3.3.5
- **What:** A framework that turns Java into a productive web-application platform. It bundles an embedded web server (Tomcat), dependency injection, and "starters" that pre-wire common tech.
- **How:** **Auto-configuration** — Boot inspects which libraries are on the classpath and configures sensible defaults automatically (see a JPA starter → it sets up a datasource + ORM). **Dependency Injection / Inversion of Control** — you annotate classes (`@RestController`, `@Service`, `@Repository`) and Spring instantiates and connects them for you, as singletons, instead of you writing `new` everywhere.
- **Why that way:** Convention over configuration. It removes the mountain of boilerplate that plain Java web apps needed, so a small team ships features instead of plumbing.
- **For us:** Hosts report/reservation/status APIs, wires controllers and services, and runs the embedded server on port 8080. Spring Data/JPA handles Report/Photo; ReservationService uses JdbcTemplate directly. Default singleton scope is per Bean definition and container, not a manually implemented global singleton.
- **Chosen over:** Plain Java Servlets / Jakarta EE (far more boilerplate, more manual setup) and Quarkus/Micronaut (capable, but Spring Boot has the largest community and the most tutorials, which matters for a student team — when stuck, the answer exists online).

### Spring Data JPA and Hibernate

- **What** — JPA specifies object-relational mapping. Hibernate implements it.
  Spring Data supplies repositories and query-method implementations.
- **How** — Entity annotations map Java fields and relationships to columns and
  foreign keys. Repository interfaces provide queries and persistence operations.
- **For us** — Report and Photo are the selected persistent entities. T01 introduced
  Flyway schema migrations and Hibernate validation. PostgreSQL-specific behavior needs real DB tests.
- **Choice** — Fits Spring and the existing Java entities, while reducing routine
  JDBC mapping code. Explicit SQL migrations preserve a reviewable schema history.

### PostgreSQL 16

- **What** — A persistent relational server with transactions and constraints.
- **How** — Spring connects through JDBC. Compose supplies a PostgreSQL 16 service
  with a named data volume and loopback port binding.
- **For us** — Development, local demonstration, and database integration tests.
  Report metadata and photo BYTEA data share one transaction, deletion, and backup.
- **Choice** — Melcher requires persistent storage. The user selected PostgreSQL.
  Local hosting fits the laptop/emulator demo. Supabase was a hosting suggestion.
- **Setup** — [backend/README.md](../backend/README.md) describes the default
  PostgreSQL configuration. Record provisioning and persistence checks as they run.

### Input validation: actual implementation
- **For us:** ReportRules normalizes/checks description, enums and coordinates; PhotoService checks byte limits, decoded image format and pixel limits. Services share the rules and ApiErrorHandler produces structured errors.
- **Alternative:** Jakarta Bean Validation supports declarative DTO constraints such as `@NotNull`/`@Size`, typically activated with `@Valid` at the controller boundary.
- **Correction of the earlier plan:** The validation starter is present, but the implemented DTOs/controller do not use those annotations. Do not claim annotation-based validation ran. Explicit checks also cover image decoding and cross-field behavior.

### Local HTTP scope

The backend binds to loopback. Vite proxies web calls and adb reverse connects
Android. Staff login is deferred, and T01 removed the unused authentication and
Spring Security scaffolds. Internet deployment would require a separate access-control design.

### Maven (backend build tool)
- **What:** A build-and-dependency-management tool for Java.
- **How:** You declare dependencies and build config in `pom.xml` (declarative XML). Maven downloads the libraries, compiles, tests, and packages the app, following a fixed lifecycle.
- **Why that way:** Declarative and predictable — the same `pom.xml` builds the same way everywhere.
- **For us:** The committed Maven Wrapper downloads/uses Maven 3.9.9 and builds with JDK 17. Tests and CI use ./mvnw; no IDE-bundled Maven is required.
- **Chosen over:** **Gradle** (which we *do* use for Android). Maven is Spring's documentation default and uses boring, predictable XML — better for a student team than Gradle's more powerful but trickier build-as-code. (Note: Android *must* use Gradle — Google ships it that way — so the project uses both, each in its own component. That's standard for a hybrid app, not an inconsistency.)

---

## Android

### Java (Android app language)
- **What / why:** Same language as the backend, selected under the brief's Java/JavaScript language constraint. Shared language across backend + Android is a small bonus.
- **For us:** All Activity logic and the backend HTTP calls are written in Java.
- **Note for the defense:** The Gradle build sets Java source/target compatibility to 11 (an Android toolchain default); our code is plain Java. A library called `activity-ktx` appears in the dependency list — it's a Kotlin-flavoured AndroidX utility pulled in transitively by the template; **our own code contains no Kotlin** (verified: the build reports `compileDebugKotlin NO-SOURCE`).

### XML layouts + AndroidX Views
- **What:** The classic Android UI approach — screens defined in XML layout files, driven by Java `Activity` classes. AndroidX provides the widget libraries: **AppCompat** (backward-compatible UI), **ConstraintLayout** (flexible positioning), **Material Components** (Google's design widgets).
- **How:** An XML file (`activity_main.xml`) declares the view tree; the Activity inflates it with `setContentView(...)` and wires behaviour via `findViewById`. This is the "Empty Views Activity" template.
- **Why that way:** Separates UI structure (XML) from behaviour (Java) — and XML pairs naturally with Java.
- **For us:** Our screens (the connection-test screen now; the report-submission + map screens later). We deliberately picked **Views, not Jetpack Compose**, because Compose is Kotlin-first and awkward in pure Java — Views is the correct choice given the no-Kotlin rule, and it reuses the XML the team already learned.
- **Chosen over:** **Jetpack Compose** (modern, but effectively requires Kotlin — ruled out).

### Gradle (Android build tool, AGP 9.4.1)
- **What:** Android's build system (the Android Gradle Plugin on top of Gradle).
- **How:** Build logic in `build.gradle.kts` files; a version catalog (`libs.versions.toml`) centralises dependency versions. Gradle compiles code, processes resources, and packages the APK. The **Gradle wrapper** (`gradlew`) pins the exact Gradle version so every machine builds identically — this is why a teammate can just pull and build.
- **Why that way:** Android's entire toolchain (SDK, resource compiler, APK packaging) is built on Gradle — it's not optional for Android.
- **For us:** Builds and packages the Android app; `minSdk 24`. Device coverage percentages were not verified.
- **Chosen over:** Nothing — Gradle is mandatory for Android.

---

## Web

### React 19
- **What:** A JavaScript **library** for building user interfaces from reusable components.
- **How:** You describe UI as components that return markup (JSX, which compiles to plain JavaScript). React keeps a **virtual DOM** and, when your data (*state*) changes, efficiently updates only the parts of the real page that changed.
- **Why that way:** Declarative UI ("describe what the screen should look like for this state") is easier to reason about than manually poking the DOM, especially for a stateful dashboard (list → filter → detail → edit).
- **For us:** The staff dashboard — fetching and displaying reports, and later filters/detail/edit forms.
- **Defense point:** React is a **JavaScript library** — it compiles to plain JS, so it satisfies the professor's "JavaScript" requirement. The code we write is JavaScript/JSX.
- **Chosen over:** Plain vanilla JS (simpler, but weaker for a stateful multi-view dashboard) or Angular/Vue (Angular is heavier and TypeScript-centric; Vue is fine but React has the largest ecosystem). We weighed vanilla JS seriously; React won on fit for a dashboard with shared state.

### Vite 8
- **What:** A fast build tool + development server for modern web projects.
- **How:** In dev it serves files over native ES modules with **hot module replacement** (edits appear instantly without a full reload); for production Vite 8 bundles via Rolldown.
- **Why that way:** Near-instant dev feedback and a clean dev/build split, without heavy configuration.
- **For us:** `npm run dev` runs the dashboard on `localhost:5173`; `npm run build` produces the deployable bundle.
- **Chosen over:** Create-React-App (deprecated, slow) or Webpack (powerful but config-heavy). Vite is the current standard.

### oxlint
- **What:** A fast JavaScript/React linter (static analysis for JS).
- **How:** Scans source for likely bugs and style issues without running it.
- **For us:** Catches mistakes early in the web code — and counts toward the *Werkzeugeinsatz* (tooling) grading dimension.

---

## Cross-cutting concepts

### REST API (client–server contract)
- **What:** The backend exposes resources over HTTP (`GET/POST/PUT/DELETE /api/reports`); both clients (Android, Web) talk to it the same way, exchanging JSON.
- **Why:** One backend, two front-ends — a shared, language-neutral contract lets the native Android app and the React web app reuse the exact same server. This is the backbone of the hybrid architecture.

### Layered architecture and patterns

The selected layers are controller, service, repository, and PostgreSQL. The
service layer still needs implementation. Explain DI/IoC, Repository, and layered
responsibilities using concrete completed code. Spring bean scope has its specific
container singleton meaning. Framework use alone does not prove all SOLID claims.

### Maps — OSMDroid, Leaflet, OpenStreetMap
- **What:** OpenStreetMap is free, open map data; Leaflet is a lightweight JS library to display interactive maps.
- **Why:** Reports carry a map location (core requirement); the brief explicitly recommends this pair. Free, no API key (vs. Google Maps, which requires paid billing credentials).
- **For us:** Web detail shows one report location with Leaflet 1.9.4. Android uses OSMDroid 6.1.20 for pin selection and AndroidX location APIs for GPS prefill. The overview map remains deferred. See map-compatibility.md for the probe and archived-library decision.

### External system interfaces (Schnittstellen)
Identified at **specification time** — their constraints shape the architecture and must be planned early, not discovered during implementation. These are the third-party services the system depends on but does *not* control (distinct from our own REST API, which is the internal seam, not an external interface).

| Interface | Used by | Protocol / data | Constraints & policy |
|-----------|---------|-----------------|----------------------|
| **OpenStreetMap tile servers** | Web (Leaflet), Android (OSMDroid) | Outbound HTTPS `GET` for raster tiles from `tile.openstreetmap.org`; response is PNG images (one-way, read-only) | No API key. Governed by the **OSM Tile Usage Policy**: valid `User-Agent`, no bulk downloading, and **OSM attribution must be shown** on the map. Free at our scale. |
| **Nominatim** *(optional, deferred)* | Web + Android, only if address search is added | Outbound HTTPS `GET` for geocoding / reverse-geocoding (address ↔ coordinates), JSON | Stricter: **max 1 request/second**, required `User-Agent`. We plan click/tap-to-pin, which needs no geocoding — documented so the limit is known *if* we build address search. |
| **Device GPS** | Android | Local OS location API (not a network call); reads current coordinates to pre-fill the report location | Requires runtime **location permission**; must degrade gracefully (manual pin) if denied. |

- **Attribution requirement is a real deliverable:** the "© OpenStreetMap contributors" credit on every map view is a policy obligation, not optional polish.
- **Failure handling:** saving requires a valid selected position. Previously selected coordinates remain usable if tiles fail. GPS denial leaves manual selection available. Uncached tile rendering requires network access.
- **Why we flag this:** Dorrhauer's script treats external interfaces (*Schnittstellen*) as a specification-phase concern. Naming them now, with their usage limits and failure modes, is a direct contribution to the **Softwarearchitektur** grading dimension.
