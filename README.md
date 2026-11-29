# Dev Home

**Dev Home** (the repository is named **DevCity**) is a proposed GitHub-powered developer portfolio for AOOP coursework. It turns a developer's project history into an explorable home: rooms group projects by the kind of work they represent, and each project opens into a concise dossier.

The idea is to sit on top of GitHub, not replace it. GitHub remains the source of code and project history; Dev Home presents that work in a quick, understandable way.

> **Project status:** This repository currently contains the coursework proposal and design. The architecture and technology choices below describe the planned implementation, not a finished application.

## Goals

- Import a developer's GitHub projects and generate a dossier for each one: purpose, tools, architecture, platform, status, and the developer's role.
- Arrange projects into an owner-customized 2D home, with rooms for different areas of work.
- Explain a developer level with a visible breakdown rather than an opaque score.
- Filter low-quality or misleading activity so the score rewards meaningful work.
- Offer both an explorable home and a quick, recruiter-friendly project list.

## Home and rooms

| Room | Work represented |
| --- | --- |
| **Workshop** | Backend and application services |
| **Studio** | Frontend and user experience |
| **Lab** | Data and AI |
| **Garage** | Systems and DevOps |

Projects are objects placed in rooms. Selecting an object opens its generated dossier. Developers can also use a compact list view when they need to scan projects quickly.

## Levels and explainable score

The proposed progression is **Studio → Apartment → Townhouse → House**. Each level can unlock additional home presentation options, such as more rooms or a featured project. The score always shows its contributing dimensions:

- **Consistency:** active weeks across the year.
- **Breadth:** areas of work and tools used.
- **Depth:** evidence such as tests, documentation, and releases.
- **Teamwork:** merged contributions and reviews.

Lines of code and raw commit counts are only minor hints, not the basis of the score. Planned anti-cheat measures include ignoring generated files and capping daily credit; merged work receives more trust than noisy activity.

## Proposed Java architecture

The implementation is planned as a layered Java application. The layers keep GitHub-specific details, web concerns, persistence, and coursework domain logic separate.

```mermaid
flowchart TD
    Browser[Browser: home, rooms, dossier, score]
    Web[Presentation: Spring MVC controllers and views]
    App[Application: import, dossier, scoring, and home use cases]
    Domain[Domain: DeveloperHome, Room, ProjectDossier, ScoreBreakdown]
    Github[GitHub integration: OAuth and API adapter]
    Persistence[Persistence: Spring Data JPA repositories]
    GithubAPI[GitHub REST API]
    DB[(PostgreSQL)]

    Browser --> Web
    Web --> App
    App --> Domain
    App --> Github
    App --> Persistence
    Github --> GithubAPI
    Persistence --> DB
```

### Main responsibilities

- **Presentation:** Spring MVC controllers handle sign-in callbacks and requests for the home, project dossiers, and score details. Server-rendered Thymeleaf views can provide the initial 2D interface.
- **Application:** use-case services coordinate importing repositories, generating dossiers, arranging rooms, recalculating scores, and recording level changes.
- **Domain:** Java classes represent a developer's home, rooms, project dossiers, scoring dimensions, and level rules. Scoring and anti-cheat policies belong here rather than in controllers.
- **Integration:** a GitHub adapter translates GitHub API responses into application/domain data. OAuth is used for authorized account access.
- **Persistence:** Spring Data JPA repositories store imported project data, room arrangements, score history, and user preferences in PostgreSQL.

### AOOP concepts and design patterns

| Pattern | Planned use |
| --- | --- |
| **Adapter** | Isolate the GitHub API behind a provider interface so other sources can be added later. |
| **Factory** | Select or create provider-specific import components. |
| **Visitor** | Inspect normalized project data to identify tools or ecosystem evidence. |
| **Builder** | Assemble a project dossier from repository metadata and analysis results. |
| **Strategy** | Keep score dimensions and level policies independently replaceable and testable. |
| **Chain of Responsibility** | Apply anti-cheat and data-quality filters in a clear sequence. |
| **Composite** | Model a home as rooms containing project objects, all with common presentation behavior. |
| **State** | Represent level progression and the behavior associated with each level. |
| **Observer** | Notify the interface when a score or level changes. |
| **Decorator** | Add optional visual decorations or level perks without changing core project objects. |
| **Memento** | Preserve snapshots of a home arrangement so earlier layouts can be restored. |

These are design intentions for the coursework implementation; the final code should use each pattern where it makes the design clearer rather than adding patterns for their own sake.

## Technology plan

- **Java 17 or later** — application language and object-oriented domain model.
- **Spring Boot 3** — application configuration and dependency management.
- **Spring MVC** — web endpoints and server-rendered pages.
- **Spring Security OAuth2 Client** — GitHub sign-in and authorized API access.
- **Spring Data JPA + PostgreSQL** — persistence for imported data and user-customized homes.
- **Thymeleaf + Bootstrap** — initial responsive 2D home and list interface.
- **Maven** — build and dependency management.
- **JUnit 5 + Mockito** — unit tests for scoring, filtering, and domain behavior.

The initial scope is intentionally a 2D home rather than a 3D environment. Framework and version choices can be finalized when implementation begins.

## End-to-end tech flow

1. **Sign in:** the developer authorizes the application through GitHub OAuth.
2. **Import:** the GitHub integration requests the account's repositories and relevant available activity, then converts provider responses into application data.
3. **Filter:** the import pipeline excludes generated-file noise and applies the daily-credit cap before scoring.
4. **Build dossiers:** the dossier builder combines repository metadata and detected tools into a consistent project summary.
5. **Classify and arrange:** projects are grouped into suitable rooms; the developer can adjust the home layout.
6. **Score:** separate strategies calculate consistency, breadth, depth, and teamwork. The application stores the breakdown so each result is explainable.
7. **Present:** the interface shows the home, project dossiers, compact list, and score details. A level change can trigger an update in the interface.

## Coursework demonstration scope

The proposal's first demo should support one GitHub account, generated dossiers, a 2D room layout, a score breakdown, and level changes with anti-cheat filters. A useful demonstration is to compare legitimate work with a test account containing noisy activity and show that the filters prevent it from inflating the result.

3D navigation, item shops, live multiplayer, and real community features are explicitly outside this first scope.

## Team

The proposal lists Team Pixel City:

- Fariya Nika Oshru
- Zishan Ahmed
- Taheer Hossain Zidan
- S M Tarikul Ahamad
