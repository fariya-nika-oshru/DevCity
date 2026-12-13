# DevCity Project Roadmap & Class Architecture Reference

> **Coursework Context**: Advanced Object-Oriented Programming (AOOP) — Java 17 + Spring Boot 3.3.5 + Maven  
> **Live Application URL**: `http://localhost:8085`  
> **Purpose**: Interactive HD-2D community city for computer scientists, researchers, designers, and engineers where each member owns an apartment in their best-suited neighborhood, structured into skill-shaped rooms populated from GitHub repositories, CVs, and manual customization.

---

## 1. High-Level System Architecture

```mermaid
flowchart TB
    UI["Frontend UI (index.html, app.js, pixel-engine.js, audio.js)"] -->|HTTP REST / JSON| CTRL["Controllers (WorldApiController, AntiCheatController, CommunityArenaController)"]
    CTRL --> ONB["ProfileOnboardingService (CV PDF + GitHub Analyzer)"]
    CTRL --> DHS["DeveloperHomeService (Residents, Projects, Scores, Mementos)"]
    CTRL --> WSS["WorldStateService (13 Districts, Buildings, Community Feed)"]
    CTRL --> ACS["AntiCheatService"]
    CTRL --> MS["MentorService & EconomyAndCompetitionService"]

    ONB --> DHS
    DHS --> FACT["Factories (WorldEntityFactory, RoomFactory)"]
    FACT --> STRAT["SkillShapedLayoutStrategy / StackDrivenLayoutStrategy"]
    FACT --> COMP["Composite Hierarchy (HomeComposite -> RoomComposite -> ShelfComposite -> ShelfRowComposite)"]
    DHS --> BUILD["ProjectDossierBuilder"]
    DHS --> SCORE["DeveloperScoringContext & Strategies"]
    DHS --> OBS["ScoreSubject -> LevelUpNotifier"]
    DHS --> MEM["ApartmentCareTaker -> ApartmentMemento"]
    ACS --> COR["AntiCheatPipeline (CoR Filters)"]
```

---

## 2. Package-by-Package Class Inventory, Significance & Connections

### 2.1 Application Entrypoint & Controllers (`com.devcity`, `com.devcity.controller`)

| Class | Significance & Responsibility | Key Connections |
| :--- | :--- | :--- |
| `DevCityApplication` | Spring Boot `@SpringBootApplication` main entrypoint launching embedded Tomcat on port `8085`. | Bootstraps all `@Service` and `@RestController` beans. |
| `WorldApiController` | Primary REST API (`/api/**`) serving neighborhood summaries, resident profiles, apartment interiors, project CRUD, CV PDF extraction (`/api/auth/parse-cv`), GitHub+CV onboarding (`/api/auth/register`), login (`/api/auth/login`), and profile syncing (`/api/developers/{id}/sync`). | Delegates to `WorldStateService`, `DeveloperHomeService`, `ProfileOnboardingService`, and `ResidentPersistenceService`. |
| `SystemTelemetryController` | Exposes live endpoints (`/api/system/**`) inspecting Collections (`Comparable`, `Comparator`, `TreeSet`, `Queue`), File I/O (`FileReader`/`FileWriter`), Binary Object Serialization (`ObjectInputStream`/`ObjectOutputStream`), and live TCP Socket Client-Server round-trips. | Connects `DeveloperHomeService`, `ResidentPersistenceService`, `CitySyncSocketServer`, and `CitySyncSocketClient`. |
| `AntiCheatController` | Exposes commit telemetry verification endpoints (`/api/anticheat/verify`). | Delegates to `AntiCheatService` -> `AntiCheatPipeline`. |
| `CommunityArenaController` | Handles community events, bounties, peer-help requests, mentorship tours, and guild/duel challenges. | Delegates to `EconomyAndCompetitionService` and `MentorService`. |

---

### 2.2 Services (`com.devcity.service`)

| Class | Significance & Responsibility | Key Connections |
| :--- | :--- | :--- |
| `ProfileOnboardingService` | Automates resident onboarding & profile syncing: parses `.pdf`/`.txt` CVs via Apache PDFBox (`PDDocument` + `PDFTextStripper`), scans public GitHub repositories & `README.md` files, categorizes works into `RoomType` rooms, scores & recommends the best-suited `CityDistrict`, and initializes structured `ProjectDossier` entries. | Uses `ProjectDossierBuilder`, writes through `DeveloperHomeService`, invoked by `WorldApiController`. |
| `DeveloperHomeService` | Stateful registry and orchestrator for residents, auto-generated `HomeComposite` apartments, flagship residents (**Fariya Nika Oshru** + 25 seeded residents across all 13 districts), live score recalculation, full project updates, and layout snapshots. | Calls `WorldEntityFactory`, `DeveloperScoringContext`, `ScoreSubject`, `LevelUpNotifier`, and `ApartmentCareTaker`. |
| `WorldStateService` | Aggregates city-wide state (`13` `CityDistrict` neighborhoods, resident building summaries with room counts & social links, and chat messages) for `CITY_VIEW` and `NEIGHBORHOOD_VIEW`. | Reads live residents & homes from `DeveloperHomeService`. |
| `ResidentPersistenceService` | Implements Collections (`Queue`, `PriorityQueue`, `TreeSet`, `Comparable`, `Comparator`) plus Character File I/O (`FileWriter`/`FileReader`) and Binary Object Serialization (`FileOutputStream`/`ObjectOutputStream`, `FileInputStream`/`ObjectInputStream`). | Persists `.ser` resident snapshots & audit logs in `data/`, drained asynchronously by `CitySyncSocketServer`. |
| `CitySyncSocketServer` & `CitySyncSocketClient` (`com.devcity.net`) | Multi-threaded TCP `ServerSocket` on port `9095` spawning a dedicated `Acceptor Thread`, per-client `ClientHandler` worker `Thread`s, and a background `DevCity-Audit-Worker` daemon `Thread`, paired with `CitySyncSocketClient` (`Socket`). | Connects TCP Socket clients to `DeveloperHomeService`, `WorldStateService`, and `ResidentPersistenceService`. |
| `AntiCheatService` | Evaluates incoming commit activities against integrity filters before reputation/scoring updates. | Runs `AntiCheatPipeline`. |
| `EconomyAndCompetitionService` | Manages developer coins, duels, cosmetics, and community bounty posts. | Operates over `Developer` models from `DeveloperHomeService`. |
| `MentorService` | Generates guided room-by-room mentorship tour stops (`GuidedTourStep`) across a resident's apartment. | Uses `DeveloperHomeService` homes. |

---

### 2.3 Domain Models (`com.devcity.domain.model`)

| Class / Enum | Significance & Responsibility | Connections |
| :--- | :--- | :--- |
| `CityDistrict` | Enum of **13 CS & Engineering neighborhoods** (`AI_ML`, `RESEARCH`, `COMPETITIVE_PROGRAMMING`, `FRONTEND`, `BACKEND`, `DESIGN`, `MOBILE`, `GAME_DEV`, `DATA_DB`, `DEVOPS_CLOUD`, `CYBERSECURITY`, `EMBEDDED_IOT`, `OPEN_SOURCE`) with color accents, grid coordinates, descriptions, and icons. | Assigned to every `Developer`; rendered on `city_view.jpg` in `pixel-engine.js`. |
| `RoomType` | Enum of **12 skill-shaped rooms** (`LAB`, `RESEARCH_STUDY`, `DOJO`, `STUDIO`, `SERVER_ROOM`, `CREATIVE_ROOM`, `MOBILE_LOUNGE`, `GAME_WORKSHOP`, `GARAGE`, `VAULT`, `HARDWARE_BENCH`, `COMMONS`) with icons, descriptions, and neon theme colors. | Controls `RoomFactory` furniture generation, `ProjectDossier` categorization, and Canvas room asset selection. |
| `Developer` | Core resident entity storing profile identity, GitHub/LinkedIn/Portfolio URLs, CV summary, `awards`, `skills`, `streakGrid`, `CityDistrict`, `DeveloperLevel`, `ScoreBreakdown`, `ProjectDossier` list, and `VisualWorkItem` gallery. | Owned root domain entity for `HomeComposite` and scored by `DeveloperScoringContext`. |
| `ProjectDossier` | Structured project/research record powering Shelf Row objects: holds `title`, `summary`, `readmeDetails`, `purpose`, `ownerContribution`, `architectureNotes`, `setupGuidelines`, `keyHighlights`, `toolsAndTech`, `repositoryUrl`, `demoUrl`, `paperUrl`, `demoVideoUrl`, `ownerNotes`, `noteSlotType`, `bannerTheme`, and metrics (`stars`, `forks`, `testCoveragePercent`). | Built by `ProjectDossierBuilder`; wrapped in `ShelfRowComposite`; rendered in 3-section detail view in `app.js`. |
| `VisualWorkItem` | Represents posters and postcards displayed in Creative Design rooms (`medium`, `toolUsed`, `paletteColors`, `motif`). | Wrapped by `VisualWorkObject` inside `RoomComposite`. |
| `DeveloperLevel` / `ApartmentPrivacy` / `ProjectStatus` | Lifecycle enums (`STUDIO`, `TOWNHOUSE`, `HOUSE`; `PUBLIC`/`PRIVATE`; `ACTIVE`/`ARCHIVED`). | Drive `LevelStateManager` and room/badge rendering. |
| `ScoreBreakdown` / `SkillMedal` / `CommitActivity` / `GuidedTourStep` | Supporting metrics, badges, commit audit records, and tour waypoints. | Used by scoring, anti-cheat, and mentor services. |
| `CommunityEvent` / `BountyPost` / `CosmeticItem` / `DuelChallenge` / `HelpRequest` | Community interaction and economy models. | Served by `CommunityArenaController`. |

---

### 2.4 AOOP Design Patterns (`com.devcity.domain.*`)

#### 1. Composite Pattern (`com.devcity.domain.composite`)
Represents the entire spatial world hierarchy uniformly via `WorldComponent` (`toVisualMetadata()`, `getId()`, `getName()`, `getComponentType()`):
- `HomeComposite`: Root apartment containing **1..N dynamic `RoomComposite`s** (not bounded to 4 rooms).
- `RoomComposite`: Represents a skill-shaped room with domain furniture, `ShelfComposite` shelves, and (for Design rooms) `VisualWorkObject` wall frames.
- `ShelfComposite`: Represents one **3-row Project Shelf** inside a room; `RoomFactory` automatically adds Shelf #2, #3, etc. when a room holds more than 3 projects.
- `ShelfRowComposite`: Represents **1 project row** exposing the 3 interactive showcase objects: `PROJECT_BOX`, `DEMO_BOX`, and `OWNER_NOTES`.
- **Leaf Components**: `FurnitureItem`, `VisualWorkObject`, `InteractiveObject`, `ProjectPedestal`, `TerminalConsole`, `TrophyPedestal`.

#### 2. Builder Pattern (`com.devcity.domain.builder`)
- `ProjectDossierBuilder`: Fluent builder assembling complete, valid `ProjectDossier` records with safe defaults for editable README details, owner contributions, setup guidelines, paper/live links, highlights, and notes slot types.

#### 3. Factory Pattern (`com.devcity.domain.factory`)
- `WorldEntityFactory`: Creates a resident's `HomeComposite` dynamically from a `SkillShapedLayoutStrategy` blueprint (`1` room per distinct skill/project category + Creative Design Room if visual works exist).
- `RoomFactory`: Instantiates typed `RoomComposite` rooms stocked with domain-specific furniture, chunks projects into **3-row `ShelfComposite`s**, and attaches posters/postcards to `CREATIVE_ROOM`.

#### 4. Strategy Pattern (`com.devcity.domain.strategy`)
- **Layout Strategies**: `SkillShapedLayoutStrategy` implemented by `StackDrivenLayoutStrategy` — computes the ordered `List<RoomType>` blueprint for any developer without modifying `WorldEntityFactory`.
- **Scoring Strategies**: `ScoringStrategy` implemented by `ConsistencyScoringStrategy`, `DepthScoringStrategy`, `BreadthScoringStrategy`, and `TeamworkScoringStrategy`, orchestrated by `DeveloperScoringContext` to produce a unified `ScoreBreakdown`.

#### 5. Adapter Pattern (`com.devcity.domain.adapter`)
- `RawGitHubProfile` & `GitHubProfileAdapter`: Adapts external GitHub JSON/scraped repository maps into DevCity `Developer` and `ProjectDossier` entities.

#### 6. Observer Pattern (`com.devcity.domain.observer`)
- `ScoreSubject`, `ScoreObserver`, `LevelUpNotifier`: Decouples score calculation from notifications when a developer's score changes or apartment level upgrades.

#### 7. Chain of Responsibility Pattern (`com.devcity.domain.cor`)
- `AntiCheatPipeline` chaining `AntiCheatFilter` handlers (`SpamCommitFilter` -> `DailyCreditCapFilter` -> `ForkTrustFilter` -> `GeneratedCodeFilter`) -> `FilterResult`.

#### 8. State Pattern (`com.devcity.domain.state`)
- `LevelState`, `StudioLevelState`, `TownhouseLevelState`, `HouseLevelState`, `ApartmentLevelState`, `LevelStateManager`: Encapsulates tier-specific apartment perks and progression transitions.

#### 9. Decorator Pattern (`com.devcity.domain.decorator`)
- `ProjectDecorator`, `GoldenTrophyDecorator`, `NeonGlowDecorator`: Dynamically attaches visual/recognition embellishments onto featured projects.

#### 10. Memento Pattern (`com.devcity.domain.memento`)
- `ApartmentMemento` & `ApartmentCareTaker`: Snapshots and restores room layout coordinate preferences per resident.

---

### 2.5 Interactive Frontend Layer (`src/main/resources/static/`)

| File | Responsibility |
| :--- | :--- |
| `index.html` & `css/style.css` | HUD overlay (breadcrumbs, camera controls, Inspector toggle, **Register / Login / Logout** controls), Side Inspector panel, **Center Welcome Notification popup**, and 3-section Project modal layout styling. |
| `js/pixel-engine.js` | `IsometricCityEngine` rendering the 6 `1024×576` HD-2D scene illustrations (`city_view.jpg`, `neighborhood_view.jpg`, `apartment_view.jpg`, `room_lab.jpg`, `room_server.jpg`, `room_design.jpg`) with: 13 neighborhood hotzones, **Floor 1/Floor 2 switcher** for apartments with `> 4` rooms, **labeled doors**, clickable **resident avatar**, always-visible **Project Titles above pedestals**, `Box`/`Demo`/`Notes` triggers, **Shelf 1..N switcher**, and **Design posters/postcards**. |
| `js/app.js` | Connects Canvas events & REST endpoints: Registration modal (PDF/text CV upload + GitHub scan -> Center Popup & auto-navigation), Login/Logout session manager, Resident Profile & Manual Project Creator/GitHub Sync modal, and **3-Section Project Box Modal** (1. About the Project w/ Banner, Live/Paper Link, README, Contribution, Tech & Architecture; 2. Demo Video & Usage Guidelines; 3. Quick Actions & Full Inline Customization). |
| `js/audio.js` | Web Audio API synthesized retro RPG sound effects for interactions, doors, and chimes. |

---

## 3. Feature & Phase Roadmap

| Phase | Status | Capabilities Covered |
| :--- | :--- | :--- |
| **Phase 1 — Interactive Core City, Neighborhoods, Apartments & Rooms** | ✅ Implemented | 13 Neighborhoods (`CityDistrict`), HD-2D pixel scenes across all 4 camera levels, dynamic 1..N skill-shaped rooms with labeled doors, animated working residents, 3-row shelves (auto-adding extra shelves > 3 projects), `Project Box` / `Demo Box` / `Owner's Notes`, and Design posters/postcards. |
| **Phase 2 — Automated CV/GitHub Onboarding, Profiles & Organized Dossiers** | ✅ Implemented | User registration with PDF/text CV parser + GitHub repository analyzer, best-suited neighborhood recommendation with center popup notification, login/logout session flow, clickable Resident Profile manager (manual project addition + GitHub/CV re-sync), always-visible Project Box titles, and 3-section structured Project Box inspection & editing. Also seeded **Fariya Nika Oshru** (`7 rooms`, 14 repos/CV works) + 25 diverse multi-room residents. |
| **Phase 3 — Recruiter Discovery & Economy Expansions** | 🔜 Planned | Recruiter candidate search/filtering inside neighborhoods, coin-purchased second apartments across districts, and live OAuth GitHub webhook syncing. |
