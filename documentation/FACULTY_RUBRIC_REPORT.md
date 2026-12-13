# Faculty Project Update & Technical Rubric Report — DevCity

> **Project Title**: DevCity — Interactive Pixel-Art Community City for Computer Scientists & Engineers  
> **Stack**: Java 17, Spring Boot 3.3.5, Maven, Apache PDFBox, TCP Sockets, JUnit 5, HTML5 Canvas (HD-2D Pixel Scenes)  
> **HTTP Web UI**: `http://localhost:8085` | **TCP Socket Server**: `localhost:9095`

---

## Quick Verification Checklist (All Implemented & Tested)

| Rubric Topic | Key Java Classes & Interfaces | Where Implemented in DevCity |
| :--- | :--- | :--- |
| **1. Terminal Execution & Live App** | `DevCityApplication`, `application.properties` | Port `8085` via `mvn spring-boot:run` or `java -jar` |
| **2. Collections** | `Queue`, `PriorityQueue`, `ConcurrentLinkedQueue`, `Set` (`TreeSet`, `HashSet`, `LinkedHashSet`), `Comparator`, `Comparable` | `Developer`, `ProjectDossier`, `ResidentPersistenceService`, `BreadthScoringStrategy`, `StackDrivenLayoutStrategy` |
| **3. File I/O & Serialization** | `FileWriter`, `FileReader`, `FileOutputStream`, `FileInputStream`, `ObjectOutputStream`, `ObjectInputStream`, `Serializable` | `ResidentPersistenceService`, `Developer`, `ProjectDossier`, `ScoreBreakdown`, `VisualWorkItem`, `SkillMedal`, `ApartmentMemento` |
| **4. Threads** | `Thread`, `Runnable`, Daemon Worker Thread (`DevCity-Audit-Worker`), `Acceptor Thread`, `ClientHandler` Threads, `ExecutorService` | `CitySyncSocketServer`, `DevCityRubricAndConcurrencyTest` |
| **5. Networking (Client + Server)** | `java.net.ServerSocket`, `java.net.Socket`, `BufferedReader`, `PrintWriter` | `CitySyncSocketServer` (port `9095`), `CitySyncSocketClient`, `SystemTelemetryController` |
| **6. JUnit Tests** | JUnit 5 (`@Test`, `@TempDir`, `Assertions`) | `DevCityAoopPatternsTest` (7 tests) & `DevCityRubricAndConcurrencyTest` (3 tests) |
| **7. Prompt Engineering (+) Bonus** | Structured AI-assisted scene generation, CV/GitHub extraction rules, and multi-section UI schema design | Implemented across `assets/` HD-2D scenes & `ProfileOnboardingService` |
| **8. Spec-Driven Development (+) Bonus** | Requirements -> Domain Invariants -> API Contracts -> JUnit Verification Traceability | `documentation/SPEC_DRIVEN_DEVELOPMENT.md` & `documentation/PROJECT_ROADMAP.md` |

---

## 1. How to Run the Project from Terminal

```bash
# 1. Navigate to the project root
cd d:\Development\DevCity

# 2. Run all JUnit tests and build the executable JAR
mvn clean test package

# 3. Start the Spring Boot web app (HTTP :8085 + TCP Socket Server :9095)
java -jar target/devcity-app-1.0.0-SNAPSHOT.jar
# (Alternatively: mvn spring-boot:run)
```

Once started:
- Open **`http://localhost:8085`** in any browser.
- Optional CLI TCP Socket Client demo (in a second terminal while the app runs):
  ```bash
  java -cp target/classes com.devcity.net.CitySyncSocketClient STATS
  java -cp target/classes com.devcity.net.CitySyncSocketClient RESIDENT fariya_oshru
  ```

---

## 2. Collections (`Queue`, `Set`, `Comparator`, `Comparable`)

### 2.1 `Comparable<T>` (Natural Ordering)
- **`Developer implements Serializable, Comparable<Developer>`** (`src/main/java/com/devcity/domain/model/Developer.java`):
  - `compareTo(Developer other)` establishes DevCity's canonical leaderboard order: descending by `ScoreBreakdown.compositeScore`, breaking ties by `reputation`, and then alphabetically by `displayName`.
  - Used via `Collections.sort(sorted)` in `ResidentPersistenceService.rankDevelopersNatural(...)` and exposed via `GET /api/system/collections` and the TCP `LEADERBOARD` command.
- **`ProjectDossier implements Serializable, Comparable<ProjectDossier>`** (`src/main/java/com/devcity/domain/model/ProjectDossier.java`):
  - Orders featured projects first, then delegates to `BY_STARS_THEN_COVERAGE`.

### 2.2 `Comparator<T>` (Custom Multi-Criteria Ordering)
- **`Developer.BY_REPUTATION_DESC`** & **`Developer.BY_PROJECT_COUNT_DESC`**: Custom `Comparator<Developer>` instances sorting residents by reputation or project volume.
- **`ProjectDossier.BY_STARS_THEN_COVERAGE`**: `Comparator<ProjectDossier>` sorting projects by GitHub stars (desc), test coverage % (desc), and title (asc).
- **Priority Audit Comparator** (`ResidentPersistenceService`): Orders queued audit jobs by descending priority (`PriorityQueue<>(Comparator.comparingInt(AuditJob::priority).reversed()...)`).

### 2.3 `Set<T>` (`TreeSet`, `LinkedHashSet`, `HashSet`)
- **`TreeSet`** (`ResidentPersistenceService.collectAllUniqueSkills`): Aggregates every developer's CV skills and project technologies across the entire city into a deduplicated, case-insensitive sorted `Set<String>`.
- **`LinkedHashSet`** (`StackDrivenLayoutStrategy` & `ProfileOnboardingService`): Guarantees insertion-ordered, duplicate-free room blueprints (`1` room per distinct engineering domain) and scraped GitHub repository names.
- **`HashSet`** (`BreadthScoringStrategy`): Measures distinct tool & skill-room breadth during score computation.

### 2.4 `Queue<T>` (`ConcurrentLinkedQueue` & `PriorityQueue`)
- **FIFO Thread-Safe Queue (`ConcurrentLinkedQueue<String> auditEventQueue`)** in `ResidentPersistenceService`:
  - Producer endpoints (`WorldApiController.registerResident`, `CitySyncSocketServer` incoming `MSG`) enqueue audit events via `auditEventQueue.offer(...)`.
  - A background consumer thread (`DevCity-Audit-Worker`) drains events via `auditEventQueue.poll()` without blocking HTTP or socket callers.
- **Priority Queue (`PriorityQueue<AuditJob> priorityAuditQueue`)**:
  - Prioritizes high-priority events (`REGISTER` events receive priority `10` over standard priority `5`) when `drainPriorityQueue` polls pending jobs.

---

## 3. File I/O (`FileReader`, `FileWriter`, `FileInputStream`, `FileOutputStream`, `ObjectInputStream`, `ObjectOutputStream`)

All stream classes are implemented cleanly in **`ResidentPersistenceService`** (`src/main/java/com/devcity/service/ResidentPersistenceService.java`) writing to `data/`:

1. **Character Streams (`FileWriter` + `FileReader`)**:
   - `writeAuditLogEntry(String line)`: Opens `data/devcity-audit.log` using `new FileWriter(auditLogPath.toFile(), true)` wrapped in `BufferedWriter` to append timestamped system, registration, socket, and snapshot audit entries.
   - `readAuditLogEntries()`: Reads persisted audit lines back from disk via `new FileReader(auditLogPath.toFile())` wrapped in `BufferedReader`.
   - Live Endpoint: `GET /api/system/audit-logs`.

2. **Byte Streams & Object Serialization (`FileOutputStream`, `ObjectOutputStream`, `FileInputStream`, `ObjectInputStream`)**:
   - `Developer`, `ProjectDossier`, `ScoreBreakdown`, `VisualWorkItem`, `SkillMedal`, and `ApartmentMemento` all implement `java.io.Serializable` (`serialVersionUID = 1L`).
   - `saveDeveloperBinary(Developer developer)`: Serializes the full resident object graph (skills, awards, scores, projects, visual works) into `data/snapshots/{id}.ser` using `FileOutputStream` + `ObjectOutputStream`.
   - `loadDeveloperBinary(String developerId)`: Reconstructs the serialized `Developer` object from disk using `FileInputStream` + `ObjectInputStream`.
   - Live Endpoint: `POST /api/system/persist/{developerId}` saves a resident to disk and verifies immediate round-trip deserialization.

---

## 4. Threads (`java.lang.Thread`, `Runnable`, Daemon Workers, Concurrency)

Implemented in **`CitySyncSocketServer`** (`src/main/java/com/devcity/net/CitySyncSocketServer.java`):
1. **Socket Acceptor Thread (`DevCity-Socket-Acceptor`)**: Runs `CitySyncSocketServer.run()` continuously calling blocking `serverSocket.accept()` without freezing Spring Boot's main thread or Tomcat HTTP threads.
2. **Per-Client Worker Threads (`DevCity-Socket-Client-<N>`)**: Every accepted TCP `Socket` spawns an isolated `Thread(new ClientHandler(clientSocket))` implementing `Runnable`, enabling multiple clients to execute `PING`, `STATS`, `RESIDENT`, `LEADERBOARD`, and `MSG` commands concurrently.
3. **Background Queue Consumer Thread (`DevCity-Audit-Worker`)**: Runs `runAuditQueueLoop()` periodically polling `ResidentPersistenceService.getAuditEventQueue()` and flushing events to disk via `FileWriter`, shutting down cleanly via `@PreDestroy` (`interrupt()`).

---

## 5. Networking — Socket Programming (`ServerSocket` + `Socket` Client)

```mermaid
sequenceDiagram
    participant C as CitySyncSocketClient (Socket)
    participant S as CitySyncSocketServer (ServerSocket :9095)
    participant W as Worker Thread (ClientHandler)
    participant Q as Audit Queue + FileWriter Thread

    C->>S: TCP Connect ("localhost", 9095)
    S->>W: Spawn Thread("DevCity-Socket-Client-N")
    C->>W: "RESIDENT fariya_oshru"
    W-->>C: "RESIDENT name=Fariya Nika Oshru district=AI / ML rooms=7 projects=16"
    C->>W: "MSG Faculty|Great demo"
    W->>Q: enqueueAuditEvent(...) -> FileWriter log
    W-->>C: "ACK delivered message from Faculty"
    C->>W: "QUIT" -> Close Socket
```

- **Server** (`CitySyncSocketServer`): Opens `ServerSocket` on port `9095` (with automatic ephemeral port `0` support in isolated JUnit tests), processes interactive TCP text protocols over `Socket` I/O streams (`BufferedReader` / `PrintWriter`), and queries live `DeveloperHomeService` / `WorldStateService` state.
- **Client** (`CitySyncSocketClient`): Connects to the server over `java.net.Socket`, configures `setSoTimeout(4000)`, transmits protocol commands, reads responses, and cleanly sends `QUIT`. Accessible both via CLI `main(...)` and via `GET /api/system/socket/status` & `POST /api/system/socket/send`.

---

## 6. JUnit 5 Automated Testing

Located in `src/test/java/com/devcity/`:
1. **`DevCityAoopPatternsTest` (7 tests)**: Verifies all 13 neighborhoods & residents, 3-row multi-shelf overflow creation (>3 projects), Creative Design room posters/postcards, editable Project Box & repurposable Notes slot, Anti-Cheat Chain of Responsibility & Scoring Strategies, varied resident room counts (2 to 7 rooms), and CV+GitHub automated onboarding recommendations.
2. **`DevCityRubricAndConcurrencyTest` (3 tests)**:
   - `testCollectionsQueueSetComparableComparator`: Asserts natural sorting via `Comparable<Developer>`, custom `Comparator<ProjectDossier>`, `TreeSet` deduplication, FIFO `Queue`, and prioritized `PriorityQueue` polling.
   - `testFileIoStreamsAndObjectSerialization`: Uses `@TempDir` to prove `FileWriter`/`FileReader` log persistence and `FileOutputStream`+`ObjectOutputStream` -> `FileInputStream`+`ObjectInputStream` full `Developer` deserialization.
   - `testMultiThreadedTcpSocketServerAndClients`: Starts `CitySyncSocketServer` on an ephemeral `ServerSocket(0)` and fires **4 concurrent client threads** through `CitySyncSocketClient` simultaneously using a `CountDownLatch` and `ExecutorService`, verifying responses and background worker `FileWriter` flushing.

---

## 7. Prompt Engineering (+) Bonus

Prompt Engineering principles were systematically applied in two layers of DevCity:
1. **Visual Consistency Prompting for HD-2D Pixel-Art Assets**:
   - Engineered structured visual prompts preserving exact perspective geometry (`16:9` top-down 2.5D dollhouse / RPG town viewpoint), lighting anchors (twilight navy canal, neon ceiling cove lights, hexagonal foreground pedestals), and domain props so generated scenes (`city_view.jpg`, `room_server.jpg`, `room_design.jpg`) match the exact reference aesthetic while sharing deterministic hitbox coordinates (`[310, 510, 706]`).
2. **Structured Information Extraction & Narrative Formatting (`ProfileOnboardingService` & Project Box Schema)**:
   - Designed deterministic section-extraction rules over CVs (`SUMMARY`, `RESEARCH & ACADEMIC PROJECTS`, `TECHNICAL PROJECTS`, `AWARDS`, `TECHNICAL SKILLS`) and GitHub `README.md` text, transforming unstructured paragraphs into standardized, prompt-inspired multi-section dossiers (Banner -> Live/Paper Link -> README -> Contribution -> Tech Stack -> Usage Guidelines).

---

## 8. Spec-Driven Development (+) Bonus

DevCity followed **Spec-Driven Development (SDD)** end-to-end (documented in detail in [SPEC_DRIVEN_DEVELOPMENT.md](file:///d:/Development/DevCity/documentation/SPEC_DRIVEN_DEVELOPMENT.md)):
- Requirements from the project specification (`PART 1`, `PART 2`, Onboarding workflow, Section-wise Project Box layout, Core Java rubric) were codified first as domain models & strategy/composite contracts before wiring UI interactions.
- Every core requirement maps 1-to-1 to executable JUnit assertions, guaranteeing zero drift between specification, implementation, and faculty demonstration.
