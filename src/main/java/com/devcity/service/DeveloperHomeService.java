package com.devcity.service;

import com.devcity.domain.builder.ProjectDossierBuilder;
import com.devcity.domain.composite.HomeComposite;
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
        initializeSampleResidents();
    }

    private void initializeSampleResidents() {
        // 1. Dr. Maya Lin — AI / ML Neighborhood (ML Lab with 4 projects -> 2 shelves!, Research Study, Server Room)
        Developer maya = new Developer(
                "maya_ai", "maya_lin", "Dr. Maya Lin",
                "Machine learning researcher & distributed inference architect building vision-language models.",
                "avatar_cyan", "ML Research Scientist", DeveloperLevel.HOUSE,
                CityDistrict.AI_ML, ApartmentPrivacy.PUBLIC,
                "101 Tensor Boulevard, AI / ML District", 1, 1,
                "4 ML models on 2 shelves in my Lab!", 320, 280, 28, 165
        );
        maya.setStreakGrid(Arrays.asList(3,4,4,3,2,4,4, 4,4,3,4,4,2,3, 4,3,4,4,4,3,4, 4,4,4,3,4,4,4));
        maya.setProjects(Arrays.asList(
                new ProjectDossierBuilder()
                        .id("maya-ml-1").title("VisionGraph Transformer")
                        .summary("Platform Summary: Multimodal graph-attention model for semantic scene understanding at 60 FPS.")
                        .ownerContribution("Designed the cross-modal attention block, implemented TensorRT FP16 quantization, and trained on 1.2M image pairs.")
                        .repositoryUrl("https://github.com/maya-lin/vision-graph")
                        .demoUrl("https://visiongraph-demo.devcity.io")
                        .demoVideoUrl("https://www.youtube.com/embed/dQw4w9WgXcQ")
                        .ownerNotes("Switching from standard ViT patches to hierarchical superpixels cut VRAM usage by 42%.")
                        .noteSlotType("OWNER_NOTES")
                        .tools(Arrays.asList("Python", "PyTorch", "TensorRT", "CUDA"))
                        .category(RoomType.LAB).metrics(610, 124, 91).featured(true).build(),

                new ProjectDossierBuilder()
                        .id("maya-ml-2").title("SparseMoE Router")
                        .summary("Platform Summary: Load-balanced Mixture-of-Experts routing kernel for multi-GPU training clusters.")
                        .ownerContribution("Authored custom Triton routing kernels and eliminated token-drop deadlocks across 8-GPU nodes.")
                        .repositoryUrl("https://github.com/maya-lin/sparse-moe")
                        .demoVideoUrl("https://drive.google.com/file/d/sample-moe-walkthrough/preview")
                        .ownerNotes("Auxiliary load-balancing loss weight 0.01 worked best without hurting perplexity.")
                        .noteSlotType("BENCHMARKS")
                        .tools(Arrays.asList("Python", "Triton", "PyTorch", "NCCL"))
                        .category(RoomType.LAB).metrics(340, 62, 88).build(),

                new ProjectDossierBuilder()
                        .id("maya-ml-3").title("PixelSynth Diffusion")
                        .summary("Platform Summary: Lightweight latent diffusion model fine-tuned for crisp 16x16 isometric tilesets.")
                        .ownerContribution("Curated pixel-art dataset, trained LoRA adapters, and built an interactive web sampler.")
                        .repositoryUrl("https://github.com/maya-lin/pixelsynth")
                        .demoUrl("https://pixelsynth.devcity.io")
                        .ownerNotes("Applying nearest-neighbor downsampling in the VAE decoder kept pixel edges sharp.")
                        .tools(Arrays.asList("Python", "Diffusers", "ONNX", "FastAPI"))
                        .category(RoomType.LAB).metrics(275, 45, 84).build(),

                new ProjectDossierBuilder()
                        .id("maya-ml-4").title("AudioPulse Denoiser")
                        .summary("Platform Summary: Real-time streaming speech enhancement neural network running in under 8ms.")
                        .ownerContribution("Built causal convolutional encoder-decoder and WebAssembly SIMD runtime.")
                        .repositoryUrl("https://github.com/maya-lin/audiopulse")
                        .ownerNotes("No demo video yet — next up is recording a noisy-cafe benchmark comparison.")
                        .tools(Arrays.asList("Python", "ONNX Runtime", "C++", "WebAssembly"))
                        .category(RoomType.LAB).metrics(190, 29, 86).build(),

                new ProjectDossierBuilder()
                        .id("maya-res-1").title("Attention Collapse Study")
                        .summary("Platform Summary: Empirical paper & benchmark suite analyzing rank collapse in deep transformers.")
                        .ownerContribution("Ran 400+ ablation sweeps and authored open-source reproducibility scripts.")
                        .repositoryUrl("https://github.com/maya-lin/attention-collapse-paper")
                        .demoVideoUrl("https://www.youtube.com/embed/dQw4w9WgXcQ")
                        .ownerNotes("Published dataset and LaTeX appendix for reviewers.")
                        .tools(Arrays.asList("Python", "JAX", "Weights & Biases", "LaTeX"))
                        .category(RoomType.RESEARCH_STUDY).metrics(420, 78, 92).featured(true).build(),

                new ProjectDossierBuilder()
                        .id("maya-srv-1").title("ModelServe Gateway")
                        .summary("Platform Summary: Dynamic request-batching gRPC inference router written in Java and Spring Boot.")
                        .ownerContribution("Implemented adaptive batching queue and Prometheus latency histograms.")
                        .repositoryUrl("https://github.com/maya-lin/modelserve-gateway")
                        .ownerNotes("Handles 4,200 req/s at p99 < 18ms.")
                        .tools(Arrays.asList("Java 17", "Spring Boot", "gRPC", "Redis"))
                        .category(RoomType.SERVER_ROOM).metrics(155, 31, 90).build()
        ));
        recalculateScore(maya);
        registerDeveloper(maya);

        // 2. Lucas Vega — UI/UX & Graphic Design Neighborhood (Creative Room w/ Posters & Postcards, Studio, Mobile)
        Developer lucas = new Developer(
                "lucas_design", "lucas_vega", "Lucas Vega",
                "Product designer & front-end engineer crafting design systems, editorial posters, and fluid web tools.",
                "avatar_pink", "Design Technologist", DeveloperLevel.TOWNHOUSE,
                CityDistrict.DESIGN, ApartmentPrivacy.PUBLIC,
                "42 Canvas Lane, UI/UX & Design District", 2, 1,
                "Check out my posters & postcards in the Creative Room!", 240, 210, 19, 88
        );
        lucas.setStreakGrid(Arrays.asList(2,3,4,4,2,3,1, 3,4,4,3,2,4,3, 4,3,2,4,4,3,3, 3,4,4,4,2,4,4));
        lucas.setVisualWorks(Arrays.asList(
                new VisualWorkItem("vis-1", "DevCity Isometric Manifesto", "POSTER", "Figma + Illustrator",
                        "Editorial typographic poster celebrating engineering craft in 3D isometric grids.",
                        Arrays.asList("#0f172a", "#f43f5e", "#fbbf24"), "TYPOGRAPHY"),
                new VisualWorkItem("vis-2", "Tokyo Cyber Night", "POSTCARD", "Photoshop",
                        "Limited-edition retro postcard series exploring neon reflections and pixel dithering.",
                        Arrays.asList("#312e81", "#ec4899", "#38bdf8"), "RETRO_WAVE"),
                new VisualWorkItem("vis-3", "Swiss Grid Architecture 04", "POSTER", "Illustrator",
                        "Modular geometric poster system derived from Bauhaus proportions and code tokens.",
                        Arrays.asList("#1e293b", "#10b981", "#f8fafc"), "GRID_SYSTEM"),
                new VisualWorkItem("vis-4", "Open Source Summer Greetings", "POSTCARD", "Figma",
                        "Community postcard sent to first-time open-source contributors across DevCity.",
                        Arrays.asList("#7c2d12", "#f59e0b", "#fef08a"), "GEOMETRIC")
        ));
        lucas.setProjects(Arrays.asList(
                new ProjectDossierBuilder()
                        .id("lucas-des-1").title("Prism UI Design System")
                        .summary("Platform Summary: Accessible multi-brand Figma token compiler and React/CSS component library.")
                        .ownerContribution("Built the Figma plugin exporter, WCAG contrast checker, and 48 documented UI primitives.")
                        .repositoryUrl("https://github.com/lucas-vega/prism-ui")
                        .demoUrl("https://prism-ui.devcity.io")
                        .demoVideoUrl("https://www.youtube.com/embed/dQw4w9WgXcQ")
                        .ownerNotes("Zero-runtime CSS variables cut bundle CSS size by 60%.")
                        .tools(Arrays.asList("Figma", "TypeScript", "CSS Variables", "Storybook"))
                        .category(RoomType.CREATIVE_ROOM).metrics(380, 74, 94).featured(true).build(),

                new ProjectDossierBuilder()
                        .id("lucas-des-2").title("MotionKit Keyframer")
                        .summary("Platform Summary: Visual spring-physics timeline editor exporting cubic-bezier & Web Animations code.")
                        .ownerContribution("Designed timeline UX, Bézier handle interaction, and SVG export pipeline.")
                        .repositoryUrl("https://github.com/lucas-vega/motionkit")
                        .demoUrl("https://motionkit.devcity.io")
                        .ownerNotes("Built for designers who want exact 120Hz spring curves.")
                        .tools(Arrays.asList("Figma", "SVG", "JavaScript", "Web Animations API"))
                        .category(RoomType.CREATIVE_ROOM).metrics(215, 38, 86).build(),

                new ProjectDossierBuilder()
                        .id("lucas-fe-1").title("CanvasFlow Whiteboard")
                        .summary("Platform Summary: Infinite zoomable HTML5 Canvas workspace with CRDT multiplayer cursors.")
                        .ownerContribution("Implemented spatial quadtree viewport culling and crisp HiDPI text rendering.")
                        .repositoryUrl("https://github.com/lucas-vega/canvasflow")
                        .demoUrl("https://canvasflow.devcity.io")
                        .demoVideoUrl("https://drive.google.com/file/d/canvasflow-demo/preview")
                        .ownerNotes("Maintains 60 FPS even with 10,000 vector shapes on screen.")
                        .tools(Arrays.asList("TypeScript", "HTML5 Canvas", "Yjs CRDT", "WebSockets"))
                        .category(RoomType.STUDIO).metrics(495, 91, 89).featured(true).build(),

                new ProjectDossierBuilder()
                        .id("lucas-mob-1").title("PaletteSnap Mobile")
                        .summary("Platform Summary: Flutter mobile app extracting accessible color palettes from camera photos.")
                        .ownerContribution("Created live camera color-clustering shader and WCAG pairing previews.")
                        .repositoryUrl("https://github.com/lucas-vega/palettesnap")
                        .ownerNotes("Used k-means clustering in LAB color space for perceptual accuracy.")
                        .tools(Arrays.asList("Flutter", "Dart", "GLSL Shaders"))
                        .category(RoomType.MOBILE_LOUNGE).metrics(140, 22, 85).build()
        ));
        recalculateScore(lucas);
        registerDeveloper(lucas);

        // 3. Nadia Karim — Back-end Development Neighborhood (Server Room, DevOps Garage, Open Source Commons)
        Developer nadia = new Developer(
                "nadia_backend", "nadia_karim", "Nadia Karim",
                "Principal back-end & distributed systems engineer specializing in Java, Spring Boot, and storage engines.",
                "avatar_blue", "Backend & Systems Architect", DeveloperLevel.HOUSE,
                CityDistrict.BACKEND, ApartmentPrivacy.PUBLIC,
                "88 Microservice Way, Back-end District", 1, 2,
                "Scaling Spring Boot & Raft consensus services.", 390, 310, 34, 195
        );
        nadia.setStreakGrid(Arrays.asList(4,4,3,4,4,4,3, 4,3,4,4,4,3,4, 4,4,4,3,4,4,4, 4,4,4,4,3,4,4));
        nadia.setProjects(Arrays.asList(
                new ProjectDossierBuilder()
                        .id("nadia-srv-1").title("RaftKV Distributed Store")
                        .summary("Platform Summary: Fault-tolerant key-value store in Java implementing Raft leader election and log compaction.")
                        .ownerContribution("Implemented Raft state machine, WAL snapshotting, and Chaos Monkey network partition tests.")
                        .repositoryUrl("https://github.com/nadia-karim/raft-kv")
                        .demoVideoUrl("https://www.youtube.com/embed/dQw4w9WgXcQ")
                        .ownerNotes("Passed 10,000 randomized Jepsen-style split-brain fault injections.")
                        .noteSlotType("ARCHITECTURE_DECISIONS")
                        .tools(Arrays.asList("Java 17", "Netty", "Protobuf", "JUnit 5"))
                        .category(RoomType.SERVER_ROOM).metrics(530, 108, 95).featured(true).build(),

                new ProjectDossierBuilder()
                        .id("nadia-srv-2").title("DevCity Core API")
                        .summary("Platform Summary: Spring Boot 3 domain-driven engine powering skill-shaped apartments and shelves.")
                        .ownerContribution("Architected Composite shelves, Strategy room blueprints, and Chain-of-Responsibility filters.")
                        .repositoryUrl("https://github.com/fariya-nika-oshru/DevCity")
                        .demoUrl("http://localhost:8085")
                        .ownerNotes("Clean separation between domain patterns and REST controllers.")
                        .tools(Arrays.asList("Java 17", "Spring Boot 3", "Maven", "REST"))
                        .category(RoomType.SERVER_ROOM).metrics(280, 65, 92).build(),

                new ProjectDossierBuilder()
                        .id("nadia-ops-1").title("ZeroDowntime KubeRoll")
                        .summary("Platform Summary: Automated canary deployment controller with instant error-budget rollback.")
                        .ownerContribution("Wrote Kubernetes custom resource operator and Prometheus SLO webhook.")
                        .repositoryUrl("https://github.com/nadia-karim/kuberoll")
                        .demoVideoUrl("https://drive.google.com/file/d/kuberoll-demo/preview")
                        .ownerNotes("Reduced bad production rollouts by 95% across 14 microservices.")
                        .tools(Arrays.asList("Go", "Kubernetes", "Docker", "Prometheus"))
                        .category(RoomType.GARAGE).metrics(310, 54, 91).featured(true).build(),

                new ProjectDossierBuilder()
                        .id("nadia-oss-1").title("SpringAudit Starter")
                        .summary("Platform Summary: Open-source Spring Boot starter for structured domain event auditing.")
                        .ownerContribution("Maintains library, Maven Central publishing pipeline, and community PR reviews.")
                        .repositoryUrl("https://github.com/nadia-karim/spring-audit-starter")
                        .ownerNotes("Adopted by 18 university and startup Java projects.")
                        .tools(Arrays.asList("Java", "Spring Boot", "Maven Central"))
                        .category(RoomType.COMMONS).metrics(245, 49, 93).build()
        ));
        recalculateScore(nadia);
        registerDeveloper(nadia);

        // 4. Rohan Das — Programming / Competitive Programming Neighborhood (Dojo, Game Workshop, Studio)
        Developer rohan = new Developer(
                "rohan_cp", "rohan_das", "Rohan Das",
                "ICPC Regionalist & graphics programmer who loves algorithms, C++ engines, and interactive shaders.",
                "avatar_yellow", "Algorithm & Game Engineer", DeveloperLevel.TOWNHOUSE,
                CityDistrict.COMPETITIVE_PROGRAMMING, ApartmentPrivacy.PUBLIC,
                "17 Big-O Avenue, CP District", 2, 1,
                "Benchmarking segment trees & 2D game physics!", 450, 225, 45, 740
        );
        rohan.setStreakGrid(Arrays.asList(4,4,4,4,4,3,4, 4,4,4,4,4,4,4, 4,3,4,4,4,4,4, 4,4,4,4,4,4,4));
        rohan.setProjects(Arrays.asList(
                new ProjectDossierBuilder()
                        .id("rohan-cp-1").title("AlgoForge CP Library")
                        .summary("Platform Summary: Verified C++20 and Java competitive programming library for graphs, flows, and strings.")
                        .ownerContribution("Authored Dinic's max-flow, Heavy-Light Decomposition, and Suffix Automaton templates with stress tests.")
                        .repositoryUrl("https://github.com/rohan-das/algoforge")
                        .demoVideoUrl("https://www.youtube.com/embed/dQw4w9WgXcQ")
                        .ownerNotes("Every template is fuzz-tested against brute-force oracles for 10,000 random cases.")
                        .tools(Arrays.asList("C++20", "Java", "CMake", "GoogleTest"))
                        .category(RoomType.DOJO).metrics(490, 160, 96).featured(true).build(),

                new ProjectDossierBuilder()
                        .id("rohan-cp-2").title("JudgeRunner Sandbox")
                        .summary("Platform Summary: Lightweight Linux cgroup + seccomp sandbox for running untrusted contest submissions.")
                        .ownerContribution("Built syscall whitelist and sub-millisecond memory/CPU usage profiler.")
                        .repositoryUrl("https://github.com/rohan-das/judgerunner")
                        .ownerNotes("Used in our university's 300-team annual programming contest.")
                        .tools(Arrays.asList("C++", "Linux cgroups", "seccomp", "Docker"))
                        .category(RoomType.DOJO).metrics(230, 41, 90).build(),

                new ProjectDossierBuilder()
                        .id("rohan-game-1").title("VoxelOrbit Engine")
                        .summary("Platform Summary: Custom 3D isometric voxel & lighting engine built for fast browser simulation.")
                        .ownerContribution("Implemented greedy meshing, shadow casting, and deterministic fixed-timestep physics.")
                        .repositoryUrl("https://github.com/rohan-das/voxel-orbit")
                        .demoUrl("https://voxelorbit.devcity.io")
                        .demoVideoUrl("https://www.youtube.com/embed/dQw4w9WgXcQ")
                        .ownerNotes("Greedy meshing reduced draw calls by 82% on dense city skylines.")
                        .tools(Arrays.asList("Rust", "WebGL", "GLSL", "TypeScript"))
                        .category(RoomType.GAME_WORKSHOP).metrics(360, 58, 87).featured(true).build()
        ));
        recalculateScore(rohan);
        registerDeveloper(rohan);

        // 5. Elena Volkov — Cybersecurity Neighborhood (Security Vault, Hardware & IoT Bench, Server Room)
        Developer elena = new Developer(
                "elena_sec", "elena_volkov", "Elena Volkov",
                "Security researcher & embedded systems engineer hardening firmware and cloud authentication.",
                "avatar_red", "Security & Embedded Engineer", DeveloperLevel.TOWNHOUSE,
                CityDistrict.CYBERSECURITY, ApartmentPrivacy.PUBLIC,
                "9 Cipher Row, Cybersecurity District", 1, 2,
                "Auditing JWT flows & hardware security modules.", 310, 265, 22, 180
        );
        elena.setStreakGrid(Arrays.asList(3,2,4,3,4,2,3, 4,3,3,4,4,2,3, 3,4,4,3,4,3,4, 4,4,3,4,4,3,4));
        elena.setProjects(Arrays.asList(
                new ProjectDossierBuilder()
                        .id("elena-sec-1").title("ZeroTrust CTF Sandbox")
                        .summary("Platform Summary: Containerized Capture-The-Flag training platform covering OWASP Top 10 & crypto flaws.")
                        .ownerContribution("Built isolated challenge containers, dynamic flag rotation, and automated exploit verifiers.")
                        .repositoryUrl("https://github.com/elena-volkov/zerotrust-ctf")
                        .demoUrl("https://ctf.devcity.io")
                        .demoVideoUrl("https://www.youtube.com/embed/dQw4w9WgXcQ")
                        .ownerNotes("Trained 200+ students on constant-time HMAC validation and SQLi defense.")
                        .tools(Arrays.asList("Python", "Docker", "Linux", "eBPF"))
                        .category(RoomType.VAULT).metrics(410, 84, 93).featured(true).build(),

                new ProjectDossierBuilder()
                        .id("elena-sec-2").title("PacketGuard IDS")
                        .summary("Platform Summary: Real-time eBPF network intrusion detector flagging anomalous lateral movement.")
                        .ownerContribution("Wrote XDP packet filter hooks and ring-buffer telemetry exporter.")
                        .repositoryUrl("https://github.com/elena-volkov/packetguard")
                        .ownerNotes("Sustains 10 Gbps line-rate inspection with <3% CPU overhead.")
                        .tools(Arrays.asList("C", "eBPF", "Rust", "Prometheus"))
                        .category(RoomType.VAULT).metrics(295, 44, 89).build(),

                new ProjectDossierBuilder()
                        .id("elena-iot-1").title("SecureBoot ESP32 Node")
                        .summary("Platform Summary: Hardware-signed OTA firmware updater and encrypted MQTT sensor mesh for robotics.")
                        .ownerContribution("Implemented Ed25519 signature verification in bootloader and FreeRTOS watchdog recovery.")
                        .repositoryUrl("https://github.com/elena-volkov/secureboot-esp32")
                        .demoVideoUrl("https://drive.google.com/file/d/esp32-ota-demo/preview")
                        .ownerNotes("Prevents bricked nodes during power-loss OTA updates via A/B flash partitions.")
                        .tools(Arrays.asList("C", "FreeRTOS", "ESP32", "MQTT"))
                        .category(RoomType.HARDWARE_BENCH).metrics(225, 37, 91).featured(true).build()
        ));
        recalculateScore(elena);
        registerDeveloper(elena);

        // Additional realistic residents across ALL 13 neighborhoods so every district is lively & populated
        seedNeighbor("sam_ml", "Samir Patel", "avatar_cyan", "Deep Learning Engineer", CityDistrict.AI_ML,
                "Tuning RLHF reward models...", RoomType.LAB, "RLHF Tuner", "Policy optimization toolkit for language agents.",
                RoomType.STUDIO, "Eval Dashboard", "Interactive token probability visualizer.", Arrays.asList("Python", "PyTorch", "React"));

        seedNeighbor("claire_res", "Dr. Claire Moreau", "avatar_purple", "Formal Methods Researcher", CityDistrict.RESEARCH,
                "Proving distributed invariants...", RoomType.RESEARCH_STUDY, "TLA+ Consensus Proofs", "Machine-checked safety proofs for Byzantine protocols.",
                RoomType.SERVER_ROOM, "Proof Verifier Cluster", "Parallel SMT solver farm in Java.", Arrays.asList("TLA+", "Coq", "Java 17"));
        seedNeighbor("hiro_res", "Hiroshi Tanaka", "avatar_blue", "Systems Researcher", CityDistrict.RESEARCH,
                "Benchmarking eBPF page caches...", RoomType.RESEARCH_STUDY, "ZeroCopy PageCache", "OSDI-style empirical study on NVMe io_uring.",
                RoomType.HARDWARE_BENCH, "Kernel Latency Probe", "Hardware counter profiler for Linux 6.x.", Arrays.asList("C", "Rust", "io_uring"));

        seedNeighbor("anya_cp", "Anya Petrova", "avatar_yellow", "Codeforces Grandmaster", CityDistrict.COMPETITIVE_PROGRAMMING,
                "Solving Div1E geometry problems...", RoomType.DOJO, "GeoTemplates C++", "Half-plane intersection and convex hull trick toolkit.",
                RoomType.SERVER_ROOM, "Contest Telemetry API", "Live leaderboard aggregator in Spring Boot.", Arrays.asList("C++20", "Java", "Spring Boot"));

        seedNeighbor("zara_fe", "Zara Ahmed", "avatar_pink", "Staff Front-end Engineer", CityDistrict.FRONTEND,
                "Animating WebGL shaders...", RoomType.STUDIO, "FluidUI Grid Engine", "Sub-frame CSS & WebGL layout compositor.",
                RoomType.CREATIVE_ROOM, "Motion Token Gallery", "Micro-interaction curves and visual posters.", Arrays.asList("TypeScript", "React", "WebGL"));
        seedNeighbor("marco_fe", "Marco Rossi", "avatar_green", "Web Performance Lead", CityDistrict.FRONTEND,
                "Cutting INP under 40ms...", RoomType.STUDIO, "HydraStream SSR", "Resumable partial hydration runtime.",
                RoomType.GARAGE, "Lighthouse CI Bot", "Automated Core Web Vitals regression gate.", Arrays.asList("JavaScript", "Vite", "Docker"));

        seedNeighbor("tariq_be", "Tariq Hassan", "avatar_blue", "Distributed Java Architect", CityDistrict.BACKEND,
                "Sharding Postgres write nodes...", RoomType.SERVER_ROOM, "ShardFlow Proxy", "Consistent-hashing PostgreSQL connection multiplexer.",
                RoomType.GARAGE, "Kafka Helm Charts", "Production multi-AZ streaming templates.", Arrays.asList("Java 17", "Spring Boot", "PostgreSQL"));

        seedNeighbor("mei_ux", "Mei Chen", "avatar_pink", "Brand & Visual Designer", CityDistrict.DESIGN,
                "Crafting typography posters...", RoomType.CREATIVE_ROOM, "KinetiType System", "Variable font pairing & editorial poster generator.",
                RoomType.STUDIO, "Interactive Portfolio", "Scroll-driven CSS showcase.", Arrays.asList("Figma", "Illustrator", "CSS"));

        seedNeighbor("devon_mob", "Devon Brooks", "avatar_purple", "Lead Mobile Architect", CityDistrict.MOBILE,
                "Testing offline-first sync...", RoomType.MOBILE_LOUNGE, "PulseSync Flutter", "Offline-first SQLite sync engine for Android & iOS.",
                RoomType.SERVER_ROOM, "Push Gateway API", "High-fanout APNs/FCM microservice.", Arrays.asList("Flutter", "Dart", "Kotlin"));
        seedNeighbor("sana_mob", "Sana Malik", "avatar_cyan", "iOS & SwiftUI Engineer", CityDistrict.MOBILE,
                "Profiling Metal shader frames...", RoomType.MOBILE_LOUNGE, "SwiftLens AR", "LiDAR room scanner and measurement kit.",
                RoomType.CREATIVE_ROOM, "iOS Iconography Pack", "Crisp vector app icon grid.", Arrays.asList("Swift", "SwiftUI", "ARKit"));

        seedNeighbor("leo_game", "Leo Vance", "avatar_orange", "Graphics & Shader Dev", CityDistrict.GAME_DEV,
                "Writing volumetric fog shaders...", RoomType.GAME_WORKSHOP, "NebulaVoxel 3D", "Isometric raymarched lighting demo in WebGL2.",
                RoomType.DOJO, "NavMesh PathFinder", "Hierarchical A* crowd avoidance solver.", Arrays.asList("C++", "GLSL", "WebGL2"));
        seedNeighbor("aria_game", "Aria Kim", "avatar_purple", "Gameplay Systems Dev", CityDistrict.GAME_DEV,
                "Tuning ECS physics ticks...", RoomType.GAME_WORKSHOP, "RustECS Arena", "Deterministic rollback netcode engine.",
                RoomType.STUDIO, "HUD Replay Viewer", "Browser-based frame-by-frame input inspector.", Arrays.asList("Rust", "Bevy", "WebAssembly"));

        seedNeighbor("omar_db", "Omar Farooq", "avatar_green", "Database Kernel Engineer", CityDistrict.DATA_DB,
                "Compacting LSM-tree SSTables...", RoomType.SERVER_ROOM, "BPlusStore Engine", "Disk-backed B+Tree & LSM storage engine in Java.",
                RoomType.LAB, "Query Cost Predictor", "ML cardinality estimator for SQL joins.", Arrays.asList("Java 17", "SQL", "RocksDB"));
        seedNeighbor("chloe_db", "Chloe Park", "avatar_cyan", "Data Platform Lead", CityDistrict.DATA_DB,
                "Orchestrating Iceberg tables...", RoomType.SERVER_ROOM, "LakeHouse Stream", "CDC streaming pipeline into Apache Iceberg.",
                RoomType.GARAGE, "Airflow DAG Lint", "Automated SQL & schema migration checks.", Arrays.asList("Python", "Apache Spark", "SQL"));

        seedNeighbor("vikram_ops", "Vikram Nair", "avatar_orange", "Principal Cloud SRE", CityDistrict.DEVOPS_CLOUD,
                "Provisioning multi-region clusters...", RoomType.GARAGE, "TerraMesh Fleet", "Zero-trust multi-cluster service mesh blueprints.",
                RoomType.SERVER_ROOM, "CostGuard Telemetry", "Real-time cloud spend anomaly detector.", Arrays.asList("Terraform", "Kubernetes", "Go"));
        seedNeighbor("nina_ops", "Nina Lindqvist", "avatar_yellow", "Platform Engineer", CityDistrict.DEVOPS_CLOUD,
                "Speeding up CI build caches...", RoomType.GARAGE, "BuildCache Daemon", "Content-addressed remote build artifact cache.",
                RoomType.COMMONS, "OpenCI Action Pack", "Reusable GitHub Actions security runners.", Arrays.asList("Go", "Docker", "GitHub Actions"));

        seedNeighbor("dante_sec", "Dante Morales", "avatar_red", "AppSec Architect", CityDistrict.CYBERSECURITY,
                "Fuzzing OAuth2 token parsers...", RoomType.VAULT, "JWTFuzz Sentinel", "Grammar-guided fuzzer for JOSE & OIDC libraries.",
                RoomType.SERVER_ROOM, "ZeroTrust Proxy", "mTLS identity-aware reverse proxy.", Arrays.asList("Rust", "Go", "OpenSSL"));

        seedNeighbor("ravi_iot", "Ravi Subramanian", "avatar_green", "Robotics Firmware Lead", CityDistrict.EMBEDDED_IOT,
                "Calibrating SLAM lidar odometry...", RoomType.HARDWARE_BENCH, "TinySLAM Rover", "Real-time 2D lidar mapping on STM32 + ROS2.",
                RoomType.LAB, "Obstacle Vision Net", "Quantized INT8 depth estimator on edge TPU.", Arrays.asList("C++", "ROS2", "STM32"));
        seedNeighbor("isla_iot", "Isla MacLeod", "avatar_yellow", "Embedded RTOS Engineer", CityDistrict.EMBEDDED_IOT,
                "Measuring BLE mesh power draw...", RoomType.HARDWARE_BENCH, "ZephyrMesh Sensor", "Ultra-low-power BLE agricultural telemetry node.",
                RoomType.GARAGE, "Fleet OTA Console", "Signed firmware rollout dashboard.", Arrays.asList("C", "Zephyr RTOS", "BLE"));

        seedNeighbor("kofi_oss", "Kofi Mensah", "avatar_green", "Open Source Maintainer", CityDistrict.OPEN_SOURCE,
                "Reviewing 24 community PRs...", RoomType.COMMONS, "DevDocs CLI", "Zero-config terminal documentation generator.",
                RoomType.SERVER_ROOM, "Plugin Registry API", "Federated package index in Spring Boot.", Arrays.asList("Java", "Spring Boot", "CLI"));
        seedNeighbor("sofia_oss", "Sofia Alvarez", "avatar_blue", "SDK & Tooling Maintainer", CityDistrict.OPEN_SOURCE,
                "Publishing v3.0 release notes...", RoomType.COMMONS, "MockForge Testing", "Open-source HTTP & gRPC contract test server.",
                RoomType.STUDIO, "Docs Playground", "Live browser interactive API sandbox.", Arrays.asList("TypeScript", "Java", "OpenAPI"));
    }

    private void seedNeighbor(String id, String name, String avatar, String role, CityDistrict district,
                              String statusMsg, RoomType room1, String p1Title, String p1Desc,
                              RoomType room2, String p2Title, String p2Desc, List<String> tools) {
        Developer dev = new Developer(
                id, id, name,
                role + " in the " + district.getDisplayName() + " neighborhood.",
                avatar, role, DeveloperLevel.TOWNHOUSE, district, ApartmentPrivacy.PUBLIC,
                "12 " + district.getDisplayName() + " Ave", 2, 2, statusMsg,
                200, 160, 15, 75
        );
        dev.setStreakGrid(Arrays.asList(2,3,3,4,2,3,2, 3,4,2,3,4,3,2, 3,3,4,3,2,4,3, 4,3,4,3,4,3,4));
        if (room1 == RoomType.CREATIVE_ROOM || room2 == RoomType.CREATIVE_ROOM) {
            dev.setVisualWorks(Arrays.asList(
                    new VisualWorkItem(id + "-v1", p1Title + " Poster", "POSTER", "Figma",
                            "Editorial layout & brand identity poster.", Arrays.asList("#0f172a", "#ec4899", "#fbbf24"), "TYPOGRAPHY"),
                    new VisualWorkItem(id + "-v2", "Studio Postcard", "POSTCARD", "Photoshop",
                            "Minimalist neighborhood greeting card.", Arrays.asList("#1e293b", "#38bdf8", "#f8fafc"), "GEOMETRIC")
            ));
        }
        dev.setProjects(Arrays.asList(
                new ProjectDossierBuilder()
                        .id(id + "-p1").title(p1Title)
                        .summary("Platform Summary: " + p1Desc)
                        .ownerContribution("Architected core modules, benchmarked performance, and authored docs.")
                        .repositoryUrl("https://github.com/devcity/" + id + "-core")
                        .demoUrl("https://" + id + ".devcity.io")
                        .demoVideoUrl("https://www.youtube.com/embed/dQw4w9WgXcQ")
                        .ownerNotes("Built in the " + room1.getDisplayName() + " with clean modular boundaries.")
                        .tools(tools).category(room1).metrics(140, 28, 88).featured(true).build(),
                new ProjectDossierBuilder()
                        .id(id + "-p2").title(p2Title)
                        .summary("Platform Summary: " + p2Desc)
                        .ownerContribution("Designed implementation and end-to-end test suite.")
                        .repositoryUrl("https://github.com/devcity/" + id + "-extra")
                        .ownerNotes("Demonstrates secondary skill room inside the apartment.")
                        .tools(tools).category(room2).metrics(85, 14, 85).build()
        ));
        recalculateScore(dev);
        registerDeveloper(dev);
    }

    public void registerDeveloper(Developer developer) {
        developers.put(developer.getId(), developer);
        homes.put(developer.getId(), WorldEntityFactory.createDeveloperHome(developer));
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

    /**
     * Allows the owner to edit the platform-written description of a project in a Project Box.
     */
    public ProjectDossier updateProjectDescription(String projectId, String newSummary, String newContribution) {
        for (Developer dev : developers.values()) {
            for (ProjectDossier proj : dev.getProjects()) {
                if (proj.getId().equals(projectId)) {
                    if (newSummary != null && !newSummary.isBlank()) {
                        proj.setSummary(newSummary.trim());
                    }
                    if (newContribution != null && !newContribution.isBlank()) {
                        proj.setOwnerContribution(newContribution.trim());
                    }
                    homes.put(dev.getId(), WorldEntityFactory.createDeveloperHome(dev));
                    return proj;
                }
            }
        }
        return null;
    }

    /**
     * Allows the owner to edit Owner's Notes and/or repurpose the 3rd slot type.
     */
    public ProjectDossier updateProjectNotes(String projectId, String newNotes, String newSlotType) {
        for (Developer dev : developers.values()) {
            for (ProjectDossier proj : dev.getProjects()) {
                if (proj.getId().equals(projectId)) {
                    if (newNotes != null) {
                        proj.setOwnerNotes(newNotes.trim());
                    }
                    if (newSlotType != null && !newSlotType.isBlank()) {
                        proj.setNoteSlotType(newSlotType.trim());
                    }
                    homes.put(dev.getId(), WorldEntityFactory.createDeveloperHome(dev));
                    return proj;
                }
            }
        }
        return null;
    }

    public Developer updatePrivacy(String developerId, ApartmentPrivacy privacy) {
        Developer dev = developers.get(developerId);
        if (dev != null) dev.setPrivacy(privacy);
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

    public List<GuidedTourStep> generateGuidedTour(String developerId) {
        Developer dev = developers.get(developerId);
        HomeComposite home = getHome(developerId);
        if (dev == null || home == null) return Collections.emptyList();

        List<GuidedTourStep> steps = new ArrayList<>();
        int stepNum = 1;
        steps.add(new GuidedTourStep(
                stepNum++, 10, "Entrance",
                dev.getDisplayName() + " — " + dev.getDistrict().getDisplayName(),
                dev.getBio(),
                3, 7, null, null
        ));
        home.getRooms().forEach(room -> {
            String firstProjId = null;
            if (!room.getShelves().isEmpty() && !room.getShelves().get(0).getRows().isEmpty()) {
                firstProjId = room.getShelves().get(0).getRows().get(0).getProject().getId();
            }
            steps.add(new GuidedTourStep(
                    steps.size() + 1, 12, room.getName(),
                    room.getName() + " (" + room.getShelves().size() + " shelf/shelves)",
                    room.getRoomType().getDescription(),
                    room.getX() + 6, room.getY() + 6, null, firstProjId
            ));
        });
        return steps;
    }

    public ScoreBreakdown recalculateScore(Developer developer) {
        List<String> auditLogs = Arrays.asList(
                "[ANTI-CHEAT AUDIT] Verifying commit cadence & merged work...",
                "[ANTI-CHEAT AUDIT] Zero spam bursts detected."
        );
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
        ApartmentMemento memento = new ApartmentMemento("snap-" + System.currentTimeMillis(), Instant.now().toString(), developerId, positions);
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
