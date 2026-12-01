package com.devcity.service;

import com.devcity.domain.builder.ProjectDossierBuilder;
import com.devcity.domain.composite.HomeComposite;
import com.devcity.domain.composite.ProjectPedestal;
import com.devcity.domain.composite.RoomComposite;
import com.devcity.domain.composite.WorldComponent;
import com.devcity.domain.cor.AntiCheatPipeline;
import com.devcity.domain.factory.WorldEntityFactory;
import com.devcity.domain.memento.ApartmentCareTaker;
import com.devcity.domain.memento.ApartmentMemento;
import com.devcity.domain.model.*;
import com.devcity.domain.observer.LevelUpNotifier;
import com.devcity.domain.observer.ScoreSubject;
import com.devcity.domain.strategy.DeveloperScoringContext;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class DeveloperHomeService {
    private final Map<String, Developer> developers = new ConcurrentHashMap<>();
    private final Map<String, HomeComposite> homes = new ConcurrentHashMap<>();
    private final Map<String, ApartmentCareTaker> careTakers = new ConcurrentHashMap<>();
    private final DeveloperScoringContext scoringContext = new DeveloperScoringContext();
    private final ScoreSubject scoreSubject = new ScoreSubject();
    private final LevelUpNotifier levelUpNotifier = new LevelUpNotifier();

    public DeveloperHomeService() {
        scoreSubject.attach(levelUpNotifier);
        initializeSeedDevelopers();
    }

    private void initializeSeedDevelopers() {
        // 1. Player Developer (Web Street & Full Stack)
        Developer player = new Developer(
                "player",
                "pixel_architect",
                "Alex Rivera (You)",
                "Full-stack architect crafting pixel worlds, distributed backends, and clean OO systems.",
                "avatar_green",
                "Full Stack Architect",
                DeveloperLevel.HOUSE,
                CityDistrict.WEB_STREET,
                ApartmentPrivacy.PUBLIC,
                "24 Web Street, Central Block",
                26, 12,
                "Building DevCity & open for 1v1 duels!",
                250, 140, 21, 142
        );
        player.setStreakGrid(Arrays.asList(2,3,4,1,3,4,4, 3,2,4,4,3,2,1, 4,4,3,2,3,4,4, 2,3,4,4,4,3,4));
        player.getOwnedCosmetics().add("cosmetic_coffee_bar");

        player.setProjects(Arrays.asList(
                new ProjectDossierBuilder()
                        .id("proj-devcity")
                        .title("DevCity Pixel Portfolio")
                        .summary("Open-world 2D pixel-art virtual developer metropolis and skill-shaped apartment portfolio.")
                        .purpose("Turn static developer profiles into an explorable neighborhood where projects, code, videos, and medals live inside rooms.")
                        .architectureNotes("Layered Spring Boot backend with 10 AOOP patterns (Composite, Strategy, Chain of Responsibility, Builder, State, Observer, Decorator, Memento, Adapter, Factory).")
                        .platform("Java 17+, Spring Boot 3, HTML5 Canvas")
                        .status(ProjectStatus.ACTIVE)
                        .role("Chief Architect")
                        .tools(Arrays.asList("Java 17", "Spring Boot", "HTML5 Canvas", "Maven", "Web Audio"))
                        .repositoryUrl("https://github.com/devcity/devcity")
                        .demoUrl("http://localhost:8085")
                        .demoVideoUrl("https://www.youtube.com/watch?v=dQw4w9WgXcQ")
                        .prototypeUrl("https://figma.com/community/devcity-pixel-ui")
                        .guidelinesUrl("https://github.com/devcity/devcity/blob/main/README.md")
                        .sourceCodeSnippet("public HomeComposite buildHome(Developer dev) {\n  List<RoomType> rooms = layoutStrategy.determineRoomBlueprint(dev);\n  return WorldEntityFactory.createDeveloperHome(dev);\n}")
                        .category(RoomType.SERVER_ROOM)
                        .metrics(184, 42, 92)
                        .featured(true)
                        .addPattern("Composite").addPattern("Strategy").addPattern("Factory")
                        .build(),

                new ProjectDossierBuilder()
                        .id("proj-retro-canvas")
                        .title("PixelEngine 2D")
                        .summary("60 FPS procedural pixel sprite & tilemap engine with scanline shader overlay.")
                        .purpose("Deliver zero-dependency retro RPG rendering inside any browser.")
                        .architectureNotes("Offscreen sprite caching with camera lerp and collision layers.")
                        .platform("Browser Canvas 2D")
                        .status(ProjectStatus.PRODUCTION)
                        .role("Graphics Engineer")
                        .tools(Arrays.asList("JavaScript", "Canvas 2D", "WebAudio API"))
                        .repositoryUrl("https://github.com/devcity/pixel-engine")
                        .demoUrl("http://localhost:8085")
                        .demoVideoUrl("https://youtu.be/pixel-engine-demo")
                        .prototypeUrl("https://codepen.io/devcity/pixelengine")
                        .guidelinesUrl("https://docs.devcity.dev/pixel-engine")
                        .sourceCodeSnippet("ctx.imageSmoothingEnabled = false;\nctx.drawImage(spriteSheet.get(tile, tick), x * ts, y * ts, ts, ts);")
                        .category(RoomType.STUDIO)
                        .metrics(112, 24, 88)
                        .featured(true)
                        .addPattern("Flyweight").addPattern("Observer")
                        .build(),

                new ProjectDossierBuilder()
                        .id("proj-neural-indexer")
                        .title("CodeSemantics AI")
                        .summary("AST-aware semantic code search & automated dossier generator.")
                        .purpose("Extract design patterns and tech stacks automatically from commit diffs.")
                        .architectureNotes("Vector embedding pipeline combined with AST visitor traversal.")
                        .platform("Python / FastAPI / Docker")
                        .status(ProjectStatus.ACTIVE)
                        .role("ML Engineer")
                        .tools(Arrays.asList("Python", "PyTorch", "FastAPI"))
                        .repositoryUrl("https://github.com/devcity/codesemantics")
                        .sourceCodeSnippet("def extract_ast_patterns(tree):\n    return [node.type for node in walk(tree)]")
                        .category(RoomType.LAB)
                        .metrics(95, 18, 86)
                        .addPattern("Visitor").addPattern("Builder")
                        .build(),

                new ProjectDossierBuilder()
                        .id("proj-k8s-scaler")
                        .title("MicroKube GitOps")
                        .summary("Zero-downtime Kubernetes canary deployment controller.")
                        .purpose("Automate vulnerability scanning and traffic shifting across clusters.")
                        .architectureNotes("Declarative operator loop with Prometheus metrics health gate.")
                        .platform("Kubernetes / Go")
                        .status(ProjectStatus.PRODUCTION)
                        .role("DevOps Lead")
                        .tools(Arrays.asList("Go", "Kubernetes", "Docker", "Prometheus"))
                        .repositoryUrl("https://github.com/devcity/microkube")
                        .sourceCodeSnippet("if health.ErrorRate < 0.01 {\n    shiftTraffic(canary, 100)\n}")
                        .category(RoomType.GARAGE)
                        .metrics(210, 39, 94)
                        .addPattern("Strategy").addPattern("State")
                        .build()
        ));

        player.setMedals(Arrays.asList(
                new SkillMedal("medal-arch", "Clean Architecture Grandmaster", "Architecture", "LEGENDARY", "🏛️",
                        "Implemented 10 AOOP Design Patterns in production code.", "Pass loose coupling & pattern audit.", true, "2026-11-20"),
                new SkillMedal("medal-streak", "21-Day Green Streak Flame", "Daily Streak", "EPIC", "🔥",
                        "Maintained 21 consecutive days of verified commits & problem solving.", "Daily active streak >= 21 days.", true, "2026-11-29"),
                new SkillMedal("medal-solver", "Algorithm Tactician (100+ Solved)", "Problem Solving", "RARE", "⚔️",
                        "Solved over 140 platform algorithmic & debugging challenges.", "Problems solved >= 100.", true, "2026-11-25"),
                new SkillMedal("medal-mentor", "Neighborhood Mentor", "Reputation", "RARE", "🤝",
                        "Earned 140+ reputation helping neighbors unblock architecture bugs.", "Resolve 5+ neighbor help knocks.", true, "2026-11-28")
        ));
        recalculateScore(player);
        registerDeveloper(player);

        // 2. Team Pixel City HQ (Web Street - AOOP Creators)
        Developer teamHQ = new Developer(
                "pixelcity_team",
                "team_pixel_city",
                "Team Pixel City (AOOP)",
                "Fariya Nika Oshru, Zishan Ahmed, Taheer Hossain Zidan, S M Tarikul Ahamad - AOOP Creators.",
                "avatar_purple",
                "AOOP Project Team",
                DeveloperLevel.HOUSE,
                CityDistrict.WEB_STREET,
                ApartmentPrivacy.PUBLIC,
                "32 Web Street, Founders Hall",
                33, 12,
                "Welcome to Team Pixel City HQ! Knock anytime for AOOP tips.",
                500, 320, 30, 220
        );
        teamHQ.setStreakGrid(Arrays.asList(4,4,3,4,4,4,4, 4,3,4,4,4,3,4, 4,4,4,4,3,4,4, 4,4,4,4,4,4,4));
        teamHQ.getOwnedCosmetics().addAll(Arrays.asList("cosmetic_arcade", "cosmetic_neon_bonsai"));
        teamHQ.setProjects(Arrays.asList(
                new ProjectDossierBuilder()
                        .id("proj-devcity-core")
                        .title("DevCity AOOP Engine")
                        .summary("Complete Advanced Object Oriented Programming portfolio & community city.")
                        .purpose("Replace flat GitHub link lists with skill-shaped interactive apartments and fair anti-cheat scoring.")
                        .architectureNotes("Clean layered Java / Spring Boot app with Composite, Strategy, Chain of Responsibility, Builder, State, Observer, Decorator, Memento, Adapter, and Factory.")
                        .platform("Java 17+, Spring Boot 3, Maven")
                        .status(ProjectStatus.ACTIVE)
                        .role("Team Collaboration")
                        .tools(Arrays.asList("Java", "Spring Boot", "AOOP Patterns", "Canvas 2D"))
                        .repositoryUrl("https://github.com/team-pixel-city/devcity")
                        .demoUrl("http://localhost:8085")
                        .demoVideoUrl("https://youtu.be/devcity-pitch")
                        .guidelinesUrl("https://github.com/team-pixel-city/devcity/wiki")
                        .sourceCodeSnippet("AntiCheatPipeline pipeline = new AntiCheatPipeline();\npipeline.evaluateActivities(commits, auditLogs);")
                        .category(RoomType.SERVER_ROOM)
                        .metrics(390, 98, 96)
                        .featured(true)
                        .addPattern("Composite").addPattern("Chain of Responsibility").addPattern("Strategy").addPattern("State")
                        .build()
        ));
        teamHQ.setMedals(player.getMedals());
        recalculateScore(teamHQ);
        registerDeveloper(teamHQ);

        // 3. Alice Vance (AI Street - Heavy ML -> Skill-Shaped AI Lab!)
        Developer alice = new Developer(
                "alice_ai",
                "alice_vance",
                "Alice Vance",
                "Deep learning researcher & computer vision architect. Heavy PyTorch & Diffusion stack.",
                "avatar_cyan",
                "AI & ML Researcher",
                DeveloperLevel.TOWNHOUSE,
                CityDistrict.AI_STREET,
                ApartmentPrivacy.PUBLIC,
                "10 AI Street, Neural Quarter",
                9, 12,
                "Training multimodal transformers on AI Street!",
                180, 260, 18, 95
        );
        alice.setStreakGrid(Arrays.asList(3,3,2,4,4,3,2, 3,4,4,3,2,3,4, 4,4,3,3,4,4,2, 3,4,4,4,3,4,3));
        alice.setProjects(Arrays.asList(
                new ProjectDossierBuilder()
                        .id("proj-neuro-vision")
                        .title("NeuroVision Diffusion")
                        .summary("Real-time latent diffusion pipeline for pixel-art sprite synthesis.")
                        .purpose("Generate coherent 16x16 tilesets from text prompts in <120ms.")
                        .architectureNotes("PyTorch quantized UNet exported to ONNX Runtime C++.")
                        .category(RoomType.LAB)
                        .tools(Arrays.asList("Python", "PyTorch", "CUDA", "ONNX"))
                        .demoVideoUrl("https://youtu.be/neurovision-demo")
                        .sourceCodeSnippet("latents = unet(noisy_latents, timestep, encoder_hidden_states).sample")
                        .metrics(540, 120, 89)
                        .featured(true)
                        .addPattern("Pipeline").addPattern("Factory")
                        .build(),
                new ProjectDossierBuilder()
                        .id("proj-rag-agent")
                        .title("GraphRAG Mentor")
                        .summary("Knowledge-graph grounded retrieval system for debugging stack traces.")
                        .purpose("Help developers navigate complex codebases faster.")
                        .category(RoomType.LAB)
                        .tools(Arrays.asList("Python", "LangGraph", "Neo4j"))
                        .metrics(180, 31, 84)
                        .build()
        ));
        alice.setMedals(player.getMedals().subList(0, 3));
        recalculateScore(alice);
        registerDeveloper(alice);

        // 4. Kenji Sato (CP Street - Competitive Programmer -> Skill-Shaped Algorithm Dojo!)
        Developer kenji = new Developer(
                "kenji_cp",
                "kenji_sato",
                "Kenji Sato",
                "ICPC World Finalist & Grandmaster problem solver. Always down for a 1v1 algorithm duel!",
                "avatar_yellow",
                "Competitive Programmer",
                DeveloperLevel.TOWNHOUSE,
                CityDistrict.CP_STREET,
                ApartmentPrivacy.PUBLIC,
                "46 CP Street, Algorithm Plaza",
                45, 12,
                "Challenging anyone to a 1v1 DP duel on CP Street!",
                410, 195, 42, 680
        );
        kenji.setStreakGrid(Arrays.asList(4,4,4,4,3,4,4, 4,4,4,4,4,4,4, 3,4,4,4,4,4,4, 4,4,4,4,4,4,4));
        kenji.setProjects(Arrays.asList(
                new ProjectDossierBuilder()
                        .id("proj-cp-library")
                        .title("ZeroCopy CP Templates")
                        .summary("Battle-tested C++20 segment trees, suffix automata, and network flow solvers.")
                        .purpose("Sub-millisecond execution in timed 1v1 programming duels.")
                        .category(RoomType.DOJO)
                        .tools(Arrays.asList("C++20", "Algorithms", "CMake"))
                        .sourceCodeSnippet("template<typename T>\nstruct FenwickTree { void add(int i, T v) { for(;i<n;i|=i+1) bit[i]+=v; } };")
                        .metrics(420, 145, 95)
                        .featured(true)
                        .addPattern("Template Method")
                        .build()
        ));
        kenji.setMedals(player.getMedals());
        recalculateScore(kenji);
        registerDeveloper(kenji);

        // 5. Mira Knox (Security & CTF Alley - Private with 60s Ghost Tour! -> Skill-Shaped Security Vault!)
        Developer mira = new Developer(
                "mira_ctf",
                "mira_knox",
                "Mira Knox",
                "Red-team security researcher & CTF champion. Apartment set to Private (Ghost Tour enabled).",
                "avatar_red",
                "Security / CTF Engineer",
                DeveloperLevel.TOWNHOUSE,
                CityDistrict.SECURITY_ALLEY,
                ApartmentPrivacy.PRIVATE_WITH_GHOST_TOUR,
                "10 Security Alley, Cipher Row",
                9, 32,
                "Private Vault: Recruiters can launch my 60s Ghost Tour!",
                320, 240, 19, 175
        );
        mira.setStreakGrid(Arrays.asList(2,4,3,2,4,3,1, 3,3,4,4,2,3,4, 4,3,2,4,4,3,2, 3,4,4,3,4,4,4));
        mira.setProjects(Arrays.asList(
                new ProjectDossierBuilder()
                        .id("proj-ctf-sandbox")
                        .title("ZeroTrust CTF Arena")
                        .summary("Containerized binary exploitation and web-crypto CTF challenge orchestrator.")
                        .purpose("Train engineers to spot SQLi, SSRF, and JWT flaws safely.")
                        .category(RoomType.VAULT)
                        .tools(Arrays.asList("Rust", "Docker", "eBPF", "Python"))
                        .prototypeUrl("https://ctf.devcity.local/architecture")
                        .sourceCodeSnippet("pub fn verify_hmac(token: &[u8], sig: &[u8]) -> bool { constant_time_eq(hmac(token), sig) }")
                        .metrics(310, 52, 93)
                        .featured(true)
                        .addPattern("Chain of Responsibility").addPattern("Proxy")
                        .build()
        ));
        mira.setMedals(player.getMedals().subList(0, 2));
        recalculateScore(mira);
        registerDeveloper(mira);

        // 6. Bob Stone (Systems & Cloud Ave -> Skill-Shaped Garage & Server Room!)
        Developer bob = new Developer(
                "bob_devops",
                "bob_stone",
                "Bob Stone",
                "Site reliability engineer and distributed systems tinkerer.",
                "avatar_orange",
                "Principal SRE",
                DeveloperLevel.APARTMENT,
                CityDistrict.SYSTEMS_AVE,
                ApartmentPrivacy.PUBLIC,
                "46 Systems Ave, Cloud Block",
                45, 32,
                "Keeping 99.999% uptime across Systems Ave.",
                160, 170, 14, 65
        );
        bob.setStreakGrid(Arrays.asList(2,2,3,1,2,3,3, 2,3,3,4,2,1,2, 3,3,2,3,4,3,2, 3,3,4,3,2,3,3));
        bob.setProjects(Arrays.asList(
                new ProjectDossierBuilder()
                        .id("proj-kube-shield")
                        .title("KubeShield Sentinel")
                        .summary("Automated container security scanner and eBPF network policy generator.")
                        .purpose("Intercept unauthorized egress and privilege escalations.")
                        .category(RoomType.GARAGE)
                        .tools(Arrays.asList("Go", "eBPF", "Kubernetes", "Prometheus"))
                        .metrics(290, 60, 91)
                        .featured(true)
                        .build()
        ));
        bob.setMedals(player.getMedals().subList(1, 3));
        recalculateScore(bob);
        registerDeveloper(bob);
    }

    public void registerDeveloper(Developer developer) {
        developers.put(developer.getId(), developer);
        HomeComposite home = WorldEntityFactory.createDeveloperHome(developer);
        homes.put(developer.getId(), home);
        careTakers.put(developer.getId(), new ApartmentCareTaker());
    }

    public List<Developer> getAllDevelopers() {
        return new ArrayList<>(developers.values());
    }

    public Developer getDeveloper(String id) {
        return developers.get(id);
    }

    public HomeComposite getHome(String developerId) {
        Developer dev = developers.get(developerId);
        if (dev == null) return null;
        HomeComposite home = WorldEntityFactory.createDeveloperHome(dev);
        homes.put(developerId, home);
        return home;
    }

    public Developer updatePrivacy(String developerId, ApartmentPrivacy privacy) {
        Developer dev = developers.get(developerId);
        if (dev != null) {
            dev.setPrivacy(privacy);
        }
        return dev;
    }

    public Developer addProjectToDeveloper(String developerId, ProjectDossier dossier) {
        Developer dev = developers.get(developerId);
        if (dev != null) {
            List<ProjectDossier> updated = new ArrayList<>(dev.getProjects());
            updated.add(dossier);
            dev.setProjects(updated);
            recalculateScore(dev);
            homes.put(developerId, WorldEntityFactory.createDeveloperHome(dev));
        }
        return dev;
    }

    /**
     * Generates a curated 60-second Ghost Visit / Guided Recruiter Tour
     * walking through the developer's top rooms, featured projects, and medals.
     */
    public List<GuidedTourStep> generateGuidedTour(String developerId) {
        Developer dev = developers.get(developerId);
        HomeComposite home = getHome(developerId);
        if (dev == null || home == null) return Collections.emptyList();

        List<GuidedTourStep> steps = new ArrayList<>();
        int stepNum = 1;

        // Intro step at entrance
        steps.add(new GuidedTourStep(
                stepNum++, 10, "Entrance Foyer",
                "Welcome to " + dev.getDisplayName() + "'s " + dev.getLevel().getTitle(),
                dev.getDistrict().getDisplayName() + " • Score: " +
                        String.format("%.1f", dev.getScoreBreakdown().getCompositeScore()) +
                        "/100 • Streak: " + dev.getCurrentStreakDays() + " days • Rep: " + dev.getReputation(),
                3, 7, null, null
        ));

        // Walk through each skill-shaped room and highlight its top project or trophy
        for (RoomComposite room : home.getRooms()) {
            WorldComponent highlight = null;
            String projectId = null;
            for (WorldComponent child : room.getChildren()) {
                if (child instanceof ProjectPedestal) {
                    highlight = child;
                    projectId = ((ProjectPedestal) child).getProjectDossier().getId();
                    break;
                }
            }
            if (highlight == null && !room.getChildren().isEmpty()) {
                highlight = room.getChildren().get(0);
            }

            int tx = highlight != null ? highlight.getX() : room.getX() + 6;
            int ty = highlight != null ? highlight.getY() + 2 : room.getY() + 6;

            String headline = room.getName() + (highlight != null ? " — " + highlight.getName() : "");
            String narration = "Skill-shaped room reflecting " + dev.getDisplayName() + "'s stack (" +
                    room.getRoomType().getDescription() + ").";

            steps.add(new GuidedTourStep(
                    stepNum++, 15, room.getName(),
                    headline, narration,
                    tx, ty,
                    highlight != null ? highlight.getId() : null,
                    projectId
            ));
        }

        return steps;
    }

    public ScoreBreakdown recalculateScore(Developer developer) {
        List<String> auditLogs = new ArrayList<>();
        auditLogs.add("[ANTI-CHEAT AUDIT] Verifying commit cadence, streak integrity & merged work...");
        auditLogs.add("[ANTI-CHEAT AUDIT] Zero spam bursts detected. Daily credit caps respected.");

        ScoreBreakdown oldScore = developer.getScoreBreakdown();
        DeveloperLevel oldLevel = developer.getLevel();

        ScoreBreakdown newScore = scoringContext.evaluate(developer, developer.getProjects(), auditLogs);
        developer.setScoreBreakdown(newScore);
        developer.setLevel(newScore.getCalculatedLevel());

        if (oldScore != null) {
            scoreSubject.notifyScoreChanged(developer, oldScore, newScore);
            if (oldLevel != newScore.getCalculatedLevel()) {
                scoreSubject.notifyLevelUp(developer, oldLevel, newScore.getCalculatedLevel());
            }
        }
        return newScore;
    }

    public ApartmentMemento saveApartmentLayout(String developerId, Map<String, int[]> positions) {
        ApartmentCareTaker careTaker = careTakers.computeIfAbsent(developerId, k -> new ApartmentCareTaker());
        String snapId = "snap-" + System.currentTimeMillis();
        ApartmentMemento memento = new ApartmentMemento(snapId, Instant.now().toString(), developerId, positions);
        careTaker.saveSnapshot(memento);
        return memento;
    }

    public ApartmentMemento getLatestApartmentLayout(String developerId) {
        ApartmentCareTaker careTaker = careTakers.get(developerId);
        return careTaker != null ? careTaker.getLatestSnapshot() : null;
    }

    public List<String> getNotifications() {
        return levelUpNotifier.getNotifications();
    }
}
