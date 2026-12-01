# Dev Home (DevCity)

A pixel-based open-world developer city and skill-shaped apartment portfolio, built as an **AOOP (Advanced Object-Oriented Programming)** coursework project by **Team Pixel City**.

**Status:** Active Prototype / Working Application · **Language:** Java 17+ · **Framework:** Spring Boot 3.3.5 · **Build:** Maven

---

## Table of Contents

1. [Overview](#1-overview)
2. [Project Status](#2-project-status)
3. [Motivation](#3-motivation)
4. [Goals](#4-goals)
5. [Key Features](#5-key-features)
6. [Home and Rooms](#6-home-and-rooms)
7. [Levels and Explainable Score](#7-levels-and-explainable-score)
8. [System Architecture](#8-system-architecture)
9. [Project Structure](#9-project-structure)
10. [Design Patterns (AOOP Concepts)](#10-design-patterns-aoop-concepts)
11. [Technology Stack](#11-technology-stack)
12. [End-to-End Flow](#12-end-to-end-flow)
13. [Getting Started](#13-getting-started)
14. [Configuration](#14-configuration)
15. [Usage](#15-usage)
16. [Testing](#16-testing)
17. [Demonstration Scope and Roadmap](#17-demonstration-scope-and-roadmap)
18. [Limitations and Out of Scope](#18-limitations-and-out-of-scope)
19. [Contributing](#19-contributing)
20. [Team](#20-team)
21. [License](#21-license)

---

## 1. Overview

**Dev Home** (repository **DevCity**) turns a developer's GitHub work, problem-solving skills, and community contributions into an explorable **2D pixel-art open world** and **skill-shaped apartment**. Instead of a static webpage or flat repository list, developers walk through interest-clustered neighborhoods (`AI Street`, `CP Street`, `Web Street`, `Security & CTF Alley`, and `Systems & Cloud Ave`) and step inside apartments whose rooms physically reflect what each builder does.

Inside an apartment, projects sit as interactive pedestals opening into rich **Project Dossiers**—complete with source code highlights, demo videos, prototypes, architecture notes, guidelines, and live links—alongside **daily green streak heatmaps**, **platform medals**, and **cosmetic customizations**.

DevCity sits on top of GitHub, not in place of it: GitHub remains the source of code, while DevCity turns that body of work into a readable, interactive space for both fellow engineers and recruiters.

---

## 2. Project Status

The application is implemented and runnable locally with:
- A layered **Java 17+ / Spring Boot 3.3.5** backend (`com.devcity`) implementing core AOOP design patterns.
- An interactive **HTML5 Canvas 2D** pixel open-world and apartment interior renderer with procedural 16-bit sprites and Web Audio 8-bit sound effects.
- Seeded developer neighborhoods, interactive REST APIs, and a JUnit 5 test suite (`DevCityAoopPatternsTest`).

---

## 3. Motivation

A traditional GitHub profile is slow to read and easy to misinterpret. Repository lists show names and star counts, but they rarely explain what a project does, what role the developer played, or whether activity was meaningful or inflated by noise. Dev Home aims to:

- Present projects, code snippets, prototypes, and visual demos in an intuitive, explorable space.
- Cluster developers into **neighborhoods by interest** so the city has genuine community structure rather than a flat leaderboard.
- Explain a developer's level with a transparent breakdown instead of an opaque score.
- Reward meaningful work, sustained daily streaks, and mentoring reputation over raw commit volume.

---

## 4. Goals

- Generate rich **Project Dossiers** storing source code highlights, demo videos, prototypes, guidelines, live URLs, tools, and architecture notes.
- Shape each developer's **2D apartment** dynamically around their actual tech stack.
- Explain developer levels (`Studio → Apartment → Townhouse → House`) with a visible four-part score breakdown.
- Filter spam, generated lockfiles, and single-day bursts using an anti-cheat pipeline.
- Offer **60-second Guided Ghost Tours** and a **Recruiter Directory** alongside **Public / Private** apartment controls.
- Foster community collaboration through **1v1 Duels**, **District-vs-District Battles**, **Bounties**, and **Mentor Door-Knocks**.

---

## 5. Key Features

| Feature | Description |
| --- | --- |
| **Neighborhoods by Interest** | Developers cluster across `AI Street`, `CP Street`, `Web Street`, `Security & CTF Alley`, and `Systems & Cloud Ave`. |
| **Skill-Shaped Apartments** | Rooms are chosen dynamically from the developer's stack (e.g., ML builds an `AI & ML Lab`; Security builds a `Security & CTF Vault`). |
| **Multimedia Project Dossiers** | Stores repository links, source code snippets, demo video URLs, prototypes, guidelines, live demos, tech stack, and test coverage. |
| **Daily Streaks & Medals** | 28-day green streak heatmap, streak counters, problem-solving stats, and rarity-tiered skill medals. |
| **Apartment Privacy Modes** | Toggle between `PUBLIC`, `NEIGHBORS_ONLY`, and `PRIVATE_WITH_GHOST_TOUR`. |
| **60-Second Ghost Tour** | Automated guided tour walking recruiters room-by-room through a developer's best work with live narration. |
| **Mentor Knock System** | Press `K` at a higher-tier neighbor's door to ask for help; answering earns **Mentor Reputation**. |
| **1v1 Duels & District Battles** | Compete in CP, CTF, Hackathon, or System Design challenges individually or street-vs-street. |
| **Bounties & Cosmetic Shop** | Spend coins on cosmetic/social items only—apartment furniture, duel stakes, problem bounties, and team event banners. |
| **Anti-Cheat Filters** | Ignore generated lockfiles/bundles, block bot spam commits, cap daily credit, and trust merged PRs. |
| **Layout History** | Save and restore apartment object layouts via snapshots. |

---

## 6. Home and Rooms

Rather than giving everyone identical rooms, `StackDrivenLayoutStrategy` inspects a developer's projects and district specialty to build a **skill-shaped home** from the following room types (`RoomType`):

| Room | Work Represented |
| --- | --- |
| **Backend Server Room** (`SERVER_ROOM`) | APIs, microservices, and distributed databases |
| **Frontend & UX Studio** (`STUDIO`) | Interactive UI, design systems, and web graphics |
| **AI & ML Lab** (`LAB`) | Neural models, data pipelines, and ML experiments |
| **Security & CTF Vault** (`VAULT`) | Cryptography, penetration testing, and Capture The Flag |
| **CP & Algorithm Dojo** (`DOJO`) | Competitive programming, problem solving, and 1v1 duels |
| **Systems & DevOps Garage** (`GARAGE`) | Containers, CI/CD pipelines, and cloud infrastructure |
| **Trophy & Streak Hall** (`TROPHY_HALL`) | Verified skill medals, 28-day green streak grid, and layout snapshots |

Projects appear on interactive pedestals (`[E]` to open dossier), alongside terminal consoles for score breakdown, anti-cheat simulation, streaks, and layout snapshots.

---

## 7. Levels and Explainable Score

### Levels

The progression is:

**`Studio` → `Apartment` → `Townhouse` → `House`**

Each tier increases unlocked room capacity (`1 → 2 → 4 → 5+`), exterior building appearance, and display perks.

### Score Dimensions

The composite score always shows its four contributing dimensions:

| Dimension | Weight | What It Measures |
| --- | --- | --- |
| **Consistency** | 25% | Active project cadence, daily coding streak days, and problems solved |
| **Breadth** | 25% | Diversity of domains/rooms covered and tools used |
| **Depth** | 30% | Automated test coverage and architectural design patterns used |
| **Teamwork** | 20% | Community stars, forks, and collaborative contributions |

### Anti-Cheat and Data-Quality Measures

- **`SpamCommitFilter`**: Rejects bot-generated and repetitive synthetic commits (`autocommit`, `dummy update`).
- **`GeneratedCodeFilter`**: Deflates `.lock`, `.min.js`, `.min.css`, `.map`, and large vendor bundle commits.
- **`DailyCreditCapFilter`**: Enforces a 1,000-line daily credit cap to neutralize single-day commit floods.
- **`ForkTrustFilter`**: Grants verified credit to genuine merged pull-request contributions.

### Cosmetic & Social Economy vs. Reputation

- **Coins (`🪙`)**: Strictly cosmetic and social—never pay-to-win power. Spent on apartment cosmetics (`Retro Arcade Cabinet`, `Cyber Neon Bonsai`, `Espresso Pixel Bar`), 1v1 duel stakes, community bounties, and district event banners.
- **Reputation (`⭐`)**: Earned by answering neighbors' help knocks and solving community bounties.

---

## 8. System Architecture

The application follows a layered Java architecture separating web APIs, application services, domain models/patterns, and the pixel-canvas frontend:

```mermaid
flowchart TD
    Browser[Browser: HTML5 Canvas Pixel World, Apartments & HUD]
    Web[Controller Layer: WorldApiController, CommunityArenaController, AntiCheatController]
    App[Service Layer: DeveloperHomeService, WorldStateService, EconomyAndCompetitionService, MentorService, AntiCheatService]
    Domain[Domain Layer: Models, Composite, Strategy, CoR, Builder, State, Factory, Observer, Decorator, Memento, Adapter]
    External[GitHubProfileAdapter / Seeded Developer Data]

    Browser --> Web
    Web --> App
    App --> Domain
    Domain --> External
```

### Layer Responsibilities

| Layer | Responsibility |
| --- | --- |
| **Presentation (`static/` + `controller/`)** | HTML5 Canvas pixel engine, procedural sprite sheet, 8-bit audio synth, interactive HUD/modals, and Spring REST controllers (`/api/**`). |
| **Application (`service/`)** | Coordinates world snapshots, skill-shaped home generation, 60-second Ghost Tours, score recalculation, duels, bounties, cosmetics, mentor knocks, and anti-cheat simulation. |
| **Domain (`domain/`)** | Pure Java domain entities, room/home composites, scoring strategies, anti-cheat filter chain, dossier builder, level states, and layout strategies. |

---

## 9. Project Structure

```text
DevCity/
├── pom.xml
├── README.md
└── src/
    ├── main/
    │   ├── java/com/devcity/
    │   │   ├── DevCityApplication.java
    │   │   ├── controller/
    │   │   │   ├── AntiCheatController.java
    │   │   │   ├── CommunityArenaController.java
    │   │   │   └── WorldApiController.java
    │   │   ├── domain/
    │   │   │   ├── adapter/       # GitHubProfileAdapter, RawGitHubProfile
    │   │   │   ├── builder/       # ProjectDossierBuilder
    │   │   │   ├── composite/     # WorldComponent, HomeComposite, RoomComposite, pedestals, furniture
    │   │   │   ├── cor/           # AntiCheatPipeline & 4 AntiCheatFilter implementations
    │   │   │   ├── decorator/     # ProjectDecorator, GoldenTrophyDecorator, NeonGlowDecorator
    │   │   │   ├── factory/       # RoomFactory, WorldEntityFactory
    │   │   │   ├── memento/       # ApartmentMemento, ApartmentCareTaker
    │   │   │   ├── model/         # Developer, CityDistrict, ApartmentPrivacy, ProjectDossier, DuelChallenge, BountyPost, HelpRequest, etc.
    │   │   │   ├── observer/      # ScoreSubject, ScoreObserver, LevelUpNotifier
    │   │   │   ├── state/         # LevelStateManager & Studio/Apartment/Townhouse/House states
    │   │   │   └── strategy/      # ScoringStrategy implementations & SkillShapedLayoutStrategy
    │   │   └── service/
    │   │       ├── AntiCheatService.java
    │   │       ├── DeveloperHomeService.java
    │   │       ├── EconomyAndCompetitionService.java
    │   │       ├── MentorService.java
    │   │       └── WorldStateService.java
    │   └── resources/
    │       ├── application.properties
    │       └── static/
    │           ├── index.html
    │           ├── css/style.css
    │           └── js/            # app.js, pixel-engine.js, sprites.js, audio.js
    └── test/
        └── java/com/devcity/
            └── DevCityAoopPatternsTest.java
```

---

## 10. Design Patterns (AOOP Concepts)

| Pattern | Implemented Classes | Role in DevCity |
| --- | --- | --- |
| **Adapter** | `GitHubProfileAdapter`, `RawGitHubProfile` | Converts external GitHub repository payloads into `Developer` and `ProjectDossier` entities. |
| **Factory Method** | `RoomFactory`, `WorldEntityFactory` | Builds skill-shaped homes and themed rooms (`Server Room`, `Studio`, `Lab`, `Vault`, `Dojo`, `Garage`, `Trophy Hall`). |
| **Builder** | `ProjectDossierBuilder` | Fluently constructs `ProjectDossier` objects with source snippets, videos, prototypes, and guidelines. |
| **Strategy** | `ScoringStrategy`, `DeveloperScoringContext`, `SkillShapedLayoutStrategy`, `StackDrivenLayoutStrategy` | Pluggable scoring dimensions (`Consistency`, `Breadth`, `Depth`, `Teamwork`) and stack-driven room selection. |
| **Chain of Responsibility** | `AntiCheatPipeline`, `SpamCommitFilter`, `GeneratedCodeFilter`, `DailyCreditCapFilter`, `ForkTrustFilter` | Sequentially filters synthetic commits, generated lockfiles, and daily burst inflation. |
| **Composite** | `WorldComponent`, `HomeComposite`, `RoomComposite`, `ProjectPedestal`, `TrophyPedestal`, `TerminalConsole`, `FurnitureItem` | Models a home as a uniform hierarchy of rooms and interactive objects. |
| **State** | `LevelState`, `LevelStateManager`, `StudioLevelState`, `ApartmentLevelState`, `TownhouseLevelState`, `HouseLevelState` | Encapsulates room limits, unlocked perks, and facade behavior per developer level. |
| **Observer** | `ScoreSubject`, `ScoreObserver`, `LevelUpNotifier` | Broadcasts notifications when developer scores update or levels advance. |
| **Decorator** | `ProjectDecorator`, `GoldenTrophyDecorator`, `NeonGlowDecorator` | Adds visual golden borders and neon glow metadata to featured project pedestals. |
| **Memento** | `ApartmentMemento`, `ApartmentCareTaker` | Captures and restores snapshots of apartment object coordinates. |

---

## 11. Technology Stack

| Technology | Purpose |
| --- | --- |
| **Java 17+** | Application language and object-oriented domain model |
| **Spring Boot 3.3.5** | Application configuration, dependency injection, and embedded Tomcat server |
| **Spring Web (MVC)** | REST endpoints and static asset hosting |
| **HTML5 Canvas 2D + CSS3 + Vanilla JS** | 60 FPS pixel-art open world, procedural 16-bit sprites, Ghost Tour engine, and CRT HUD |
| **Web Audio API** | Procedural 8-bit retro sound effects |
| **H2 Database (runtime)** | Lightweight database dependency ready for persistence expansion |
| **Maven** | Build, test, and executable JAR packaging |
| **JUnit 5** | Unit tests for design patterns, anti-cheat chain, scoring, and services |

---

## 12. End-to-End Flow

1. **World Initialization**: `DeveloperHomeService` seeds neighborhood citizens across `AI Street`, `CP Street`, `Web Street`, `Security & CTF Alley`, and `Systems & Cloud Ave`, computing scores via `DeveloperScoringContext`.
2. **Skill-Shaped Home Assembly**: `WorldEntityFactory` invokes `StackDrivenLayoutStrategy` and `RoomFactory` to generate rooms tailored to each developer's projects and owned cosmetics.
3. **Anti-Cheat Audit**: `AntiCheatPipeline` evaluates commit history through its 4-stage Chain of Responsibility before crediting scores.
4. **Open-World Exploration**: The browser fetches `/api/world/snapshot` and renders streets, buildings, NPCs, and central Duel/Bounty Arena on Canvas 2D.
5. **Interior Inspection & Ghost Tours**: Walking into an open home loads `/api/homes/{id}` (`HomeComposite`); private or recruiter visits launch `/api/homes/{id}/tour` for a 60-second guided Ghost Tour.
6. **Community Interactions**: Citizens duel 1v1, boost district events, post/solve bounties, buy cosmetic furniture, add projects, and knock on neighbors' doors via `/api/community/**`.

---

## 13. Getting Started

### Prerequisites

- **JDK 17 or later**
- **Maven 3.8+**

### Installation & Run

```bash
# 1. Clone the repository
git clone https://github.com/fariya-nika-oshru/DevCity.git
cd DevCity

# 2. Run unit tests and build the executable JAR
mvn clean test package

# 3. Run the Spring Boot application
java -jar target/devcity-app-1.0.0-SNAPSHOT.jar
```

The application launches at **`http://localhost:8085`**.

---

## 14. Configuration

Application server and static resource settings live in [application.properties](file:///d:/Development/DevCity/src/main/resources/application.properties):

| Property | Default | Description |
| --- | --- | --- |
| `server.port` | `8085` | Local HTTP port for the web app and REST APIs |
| `spring.application.name` | `DevCity` | Spring application name |
| `spring.web.resources.static-locations` | `classpath:/static/` | Serves the Canvas pixel world and HUD |

---

## 15. Usage

1. Open **`http://localhost:8085`** in your browser.
2. Use **`W A S D`** or **Arrow Keys** to walk through the 5 developer street districts.
3. Walk up to any apartment door and press **`E`** to enter (or launch a **60s Ghost Tour** on private apartments like Mira Knox's Security Vault).
4. Press **`K`** at a neighbor's door to **knock and ask for mentor help**.
5. Inside an apartment, walk up to project pedestals, trophies, or terminal consoles and press **`E`** to inspect dossiers, source code snippets, demo videos, score breakdowns, anti-cheat logs, or green streak grids.
6. Click **`⚔️ ARENA & HUB`** (or visit the central plaza pillar) to enter **1v1 Duels**, boost **District Battles**, post/solve **Bounties**, buy **Cosmetic Shop** items, or answer **Mentor Knocks**.
7. Press **`TAB`** or click **`👻 RECRUITER / TOUR`** to open the recruiter directory and trigger 60-second guided Ghost Tours.
8. Click **`➕ ADD PROJECT`** to add a new project and watch your apartment rooms adapt to your stack.

---

## 16. Testing

Unit tests are implemented with **JUnit 5** in [DevCityAoopPatternsTest.java](file:///d:/Development/DevCity/src/test/java/com/devcity/DevCityAoopPatternsTest.java), verifying:

- **Builder Pattern**: Multi-artifact `ProjectDossierBuilder` validation and metadata assembly.
- **Skill-Shaped Home + Composite**: ML-heavy developer profile dynamically generating an `AI & ML Lab` room.
- **Strategy Pattern**: Scoring dimensions including daily streak bonus and breadth across rooms.
- **Chain of Responsibility**: Blocking bot spam commits and deflating `.lock` vendor line inflation.
- **Economy & Mentor Systems**: Cosmetic coin purchases, mentor knock replies granting Reputation, and 60-second Ghost Tour generation.

Run the test suite with:

```bash
mvn test
```

---

## 17. Demonstration Scope and Roadmap

### Current Demo Scope

- Interactive 2D pixel-art open-world metropolis organized into 5 domain streets.
- Skill-shaped apartments with 7 specialized room types and cosmetic customization.
- Multimedia project dossiers (source snippets, videos, prototypes, guidelines, live links).
- Explainable 4-dimension scoring with live Chain-of-Responsibility anti-cheat audit simulation.
- 60-second Guided Ghost Tours, Privacy toggles, Mentor Knocks, 1v1 Duels, District Battles, and Bounties.

### Roadmap

- Live GitHub OAuth sign-in and automated repository/commit import via `GitHubProfileAdapter`.
- Persistent PostgreSQL storage via Spring Data JPA repositories.
- Real-time WebSocket multiplayer sync across active browser sessions.

---

## 18. Limitations and Out of Scope

- Currently uses in-memory seeded developer profiles, duels, bounties, and NPCs rather than persistent PostgreSQL + live GitHub OAuth tokens.
- 3D WebGL navigation and real-time multi-client WebSocket movement are outside the current 2D Canvas scope.

---

## 19. Contributing

Suggestions and coursework improvements are welcome:

1. Fork the repository.
2. Create a feature branch: `git checkout -b feature/your-feature`.
3. Commit your changes with clear messages.
4. Push the branch and open a pull request describing what changed and why.

Please keep domain logic decoupled from controllers and add JUnit 5 tests for new domain behavior.

---

## 20. Team

**Team Pixel City**

- Fariya Nika Oshru
- Zishan Ahmed
- Taheer Hossain Zidan

---

## 21. License

No license has been chosen yet. Add a `LICENSE` file (for example, MIT) before accepting outside contributions.
