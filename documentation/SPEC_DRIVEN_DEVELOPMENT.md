# Spec-Driven Development (SDD) Specification — DevCity

> **Methodology**: Every backend model, AOOP pattern, REST contract, interactive Canvas hitbox, and JUnit test in **DevCity** was engineered traceably from explicit natural-language product specifications into formal domain invariants and automated verification tests before/during implementation.

---

## 1. End-to-End SDD Pipeline

```mermaid
flowchart LR
    S["1. Written Product Spec (Parts 1 & 2, CV/GitHub Onboarding, Dossier Structure)"] --> I["2. Formal Domain Invariants & OO Pattern Mapping"]
    I --> C["3. API & JSON Schema Contracts (/api/neighborhoods, /api/homes, /api/auth, /api/system)"]
    C --> K["4. Implementation (Java 17 + Spring Boot + Canvas HD-2D Engine)"]
    K --> T["5. Automated JUnit 5 Contract Verification"]
```

---

## 2. Spec-to-Code Traceability Matrix

| Spec Requirement Clause | Formal Invariant / Rule | Implemented Classes / Files | Automated Test Verification |
| :--- | :--- | :--- | :--- |
| **Part 1: Two Camera Views + 13 Neighborhoods** | City View renders all 13 `CityDistrict` blocks; Neighborhood View zooms into a district showing resident count & clickable buildings. | `CityDistrict`, `WorldStateService`, `pixel-engine.js` | `DevCityAoopPatternsTest.testNeighborhoodsAndSampleResidents` |
| **Part 2: Skill-Shaped Rooms (Not Bounded to 4)** | A resident owns `1` room per distinct skill category (`LAB`, `RESEARCH_STUDY`, `STUDIO`, `SERVER_ROOM`, `CREATIVE_ROOM`, etc.) with no 4-room cap. | `StackDrivenLayoutStrategy`, `WorldEntityFactory`, `pixel-engine.js` (Floor 1/2 switcher) | `DevCityAoopPatternsTest.testVariedRoomCountsAndFariyaShowcase` |
| **Part 2: 3-Row Project Shelves (>3 adds extra shelves)** | Each `ShelfComposite` holds at most `3` `ShelfRowComposite` entries; project #4 spawns Shelf #2 automatically. | `ShelfComposite`, `ShelfRowComposite`, `RoomFactory` | `DevCityAoopPatternsTest.testMultiShelfCreationAndThreeObjectsPerRow` |
| **Part 2: 3 Clickable Objects per Shelf Row** | Every row exposes `PROJECT_BOX` (editable summary/contribution/GitHub/live URL), `DEMO_BOX` (video/guidelines), and `OWNER_NOTES` (repurposable 3rd slot). | `ShelfRowComposite`, `ProjectDossier`, `app.js` | `DevCityAoopPatternsTest.testEditableProjectBoxAndOwnerNotesSlot` |
| **Part 2: Visual Works in Design Rooms** | `CREATIVE_ROOM` automatically attaches `POSTER` and `POSTCARD` `VisualWorkObject` items. | `VisualWorkItem`, `VisualWorkObject`, `RoomFactory` | `DevCityAoopPatternsTest.testCreativeRoomVisualWorks` |
| **Onboarding: GitHub + CV Analyzer & Center Popup** | Registration parses PDF/text CV + scans GitHub repos, auto-creates rooms/shelves, recommends best `CityDistrict`, and opens center welcome notification. | `ProfileOnboardingService`, `WorldApiController`, `app.js` | `DevCityAoopPatternsTest.testCvAndGithubOnboardingRecommendation` |
| **Section-Wise Organized Project Box** | Always displays Project Title above the box on Canvas; modal separates Section 1 (About + Banner + Live/Paper Link + README + Contribution + Tech), Section 2 (Demo Video & Guidelines), Section 3 (Links & Editor). | `ProjectDossier`, `ProjectDossierBuilder`, `app.js`, `pixel-engine.js` | `DevCityAoopPatternsTest.testVariedRoomCountsAndFariyaShowcase` |
| **Core Java Rubric (Collections, File I/O, Threads, Sockets)** | Natural & custom sorting (`Comparable`, `Comparator`), `Queue`, `Set`, `FileWriter`/`Reader`, `ObjectOutput`/`InputStream`, worker `Thread`s, `ServerSocket`/`Socket`. | `ResidentPersistenceService`, `CitySyncSocketServer`, `CitySyncSocketClient`, `SystemTelemetryController` | `DevCityRubricAndConcurrencyTest` |
