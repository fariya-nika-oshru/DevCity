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
        // 0. FLAGSHIP RESIDENT: Fariya Nika Oshru (Real GitHub + CV — 7 Distinct Skill Rooms, Multi-Shelf!)
        Developer fariya = new Developer(
                "fariya_oshru", "fariya-nika-oshru", "Fariya Nika Oshru",
                "CSE Undergraduate at United International University (CGPA 3.96/4.00) researching RAG hallucination detection, Agentic AI deception, IoT precision agriculture, and ML-driven hardware systems. Chairperson of IEEE UIU Computer Society.",
                "avatar_cyan", "AI & Data Science Researcher • Full-Stack Builder", DeveloperLevel.HOUSE,
                CityDistrict.AI_ML, ApartmentPrivacy.PUBLIC,
                "108 Gulshan-2 Ave, AI / ML District", 2, 1,
                "Researching Agentic AI Deception & RAG Hallucinations!", 480, 390, 32, 240
        );
        fariya.setGithubUrl("https://github.com/fariya-nika-oshru");
        fariya.setLinkedinUrl("https://www.linkedin.com/in/fariya-nika-oshru-44977928a");
        fariya.setPortfolioUrl("https://github.com/fariya-nika-oshru/Design_Portfolio");
        fariya.setCvSummary("BSc in CSE (AI & Data Science Major) at United International University | CGPA 3.96/4.00 | Chairperson, IEEE UIU Student Branch Computer Society | Undergraduate Researcher at CENTeR (UIU).");
        fariya.setSkills(Arrays.asList(
                "Python (NumPy, Pandas)", "PyTorch", "ONNX Runtime", "Scikit-learn", "LLM / RAG", "Java 17", "Spring Boot",
                "React 19", "Next.js", "Vite", "Tailwind CSS", "FastAPI", "PostgreSQL", "MySQL",
                "ESP32", "ESP8266", "Arduino Uno", "Raspberry Pi", "Proteus", "C++", "Canva", "Photoshop"
        ));
        fariya.setAwards(Arrays.asList(
                "UIU Academic Scholarship (Performance-Based), 100%",
                "4th Position, UIU Project Show 2026 — Machine Learning",
                "4th Position, UIU Project Show — Microprocessor & Microcontroller",
                "10th Position, BUP CSE Fest CTF 2026",
                "Finalist (Top 8 of 76 teams), Inter-University Presentation Competition 2025",
                "Shortlisted Top 30 teams, National Hackathon, PSTU 2026 & CU 2026"
        ));
        fariya.setStreakGrid(Arrays.asList(4,4,3,4,4,4,3, 4,4,4,3,4,4,4, 3,4,4,4,3,4,4, 4,4,4,4,3,4,4));
        fariya.setVisualWorks(Arrays.asList(
                new VisualWorkItem("fariya-vis-1", "Build with Gemma Hackathon Banner", "POSTER", "Canva + Photoshop",
                        "Official promotional identity created as Chairperson of IEEE UIU CS with Machine Learning Bangladesh and Google for Developers.",
                        Arrays.asList("#0f172a", "#38bdf8", "#a855f7"), "TYPOGRAPHY"),
                new VisualWorkItem("fariya-vis-2", "Qwen Campus Tour Poster", "POSTER", "Photoshop + Canva",
                        "Event branding and speaker visual card for campus collaboration with starryai on large language models.",
                        Arrays.asList("#312e81", "#ec4899", "#fbbf24"), "RETRO_WAVE"),
                new VisualWorkItem("fariya-vis-3", "UIU App Forum Creative Showcase", "POSTCARD", "Graphic Design Suite",
                        "Branding postcard series crafted while serving as Associate Graphic Designer at UIU App Forum (2024–2025).",
                        Arrays.asList("#1e293b", "#10b981", "#f8fafc"), "GRID_SYSTEM"),
                new VisualWorkItem("fariya-vis-4", "AI Research Webinar Visual", "POSTCARD", "Canva",
                        "Clean minimalist typography postcard announcing the faculty webinar on research idea generation.",
                        Arrays.asList("#7c2d12", "#f59e0b", "#fef08a"), "GEOMETRIC")
        ));
        fariya.setProjects(Arrays.asList(
                // --- Room 1: ML Lab (3 projects) ---
                new ProjectDossierBuilder()
                        .id("fariya-ml-1").title("HomelanderAI — Insurance Underwriting")
                        .summary("Multi-tenant AI decision-support platform fusing imaging, clinical-note, and lab-data models into an explainable Composite Risk Score for licensed underwriters.")
                        .readmeDetails("HomelanderAI deploys six specialized model arms that inspect an applicant's medical imaging, clinical notes, and laboratory panels simultaneously. The platform computes an explainable Composite Risk Score and auditable underwriting recommendation across isolated tenant workspaces.")
                        .purpose("Assist licensed life, health, and critical-illness underwriters with structured multimodal risk evidence rather than opaque black-box scores.")
                        .ownerContribution("Authored architecture specification, FastAPI inference orchestration, PyTorch/ONNX model fusion pipeline, and Next.js multi-tenant review workflow (SE Capstone Team Project).")
                        .architectureNotes("FastAPI backend + PostgreSQL multi-tenant schema + PyTorch/ONNX Runtime model arms + Next.js underwriter portal.")
                        .setupGuidelines("1. Clone https://github.com/fariya-nika-oshru/HomelanderAI\n2. Start PostgreSQL & Python FastAPI service\n3. Run Next.js frontend under apps/web\n4. Attach live deployment link when hosted.")
                        .addHighlight("Multi-tenant decision support with 6 specialized ML model arms")
                        .addHighlight("Explainable Composite Risk Score with auditable recommendation trace")
                        .repositoryUrl("https://github.com/fariya-nika-oshru/HomelanderAI")
                        .tools(Arrays.asList("FastAPI", "Python", "PyTorch", "ONNX Runtime", "PostgreSQL", "Next.js"))
                        .category(RoomType.LAB).metrics(42, 9, 89).featured(true).build(),

                new ProjectDossierBuilder()
                        .id("fariya-ml-2").title("Sentiment Classification on IMDb")
                        .summary("NLP sentiment analysis pipeline pairing TF-IDF feature engineering with Logistic Regression (88% baseline accuracy), staged for LSTM and DistilBERT comparison.")
                        .readmeDetails("Built a reproducible binary sentiment classification benchmark on IMDb movie reviews. Started with normalized TF-IDF n-gram embeddings and regularized Logistic Regression achieving 88% test accuracy, structured cleanly to benchmark sequential (LSTM) and transformer (DistilBERT) encoders.")
                        .purpose("Compare classical sparse linear NLP representations against deep sequential & contextual transformer architectures.")
                        .ownerContribution("Preprocessed text corpus, tuned TF-IDF vocabulary & regularization hyperparameters, and documented extension hooks for LSTM/DistilBERT.")
                        .architectureNotes("Scikit-learn Pipeline -> TF-IDF Vectorizer -> Logistic Regression classifier -> ROC/F1 evaluation report.")
                        .setupGuidelines("1. Load IMDb dataset in Python environment\n2. Run TF-IDF + LogisticRegression training notebook\n3. Compare precision/recall against LSTM & DistilBERT baselines.")
                        .addHighlight("Achieved 88% accuracy with lightweight TF-IDF + Logistic Regression baseline")
                        .repositoryUrl("https://github.com/fariya-nika-oshru")
                        .tools(Arrays.asList("Python", "Scikit-learn", "TF-IDF", "DistilBERT"))
                        .category(RoomType.LAB).metrics(18, 4, 86).build(),

                new ProjectDossierBuilder()
                        .id("fariya-ml-3").title("Precision Agriculture Crop Advisory")
                        .summary("CENTeR undergraduate research project combining soil/weather IoT telemetry with AI/ML crop advisory models to boost local farming productivity.")
                        .readmeDetails("Conducted with Team IoT-G3 at UIU CENTeR (Center for Emerging Networks and Technologies Research), observed by CISCO. Combines empirical field studies of Bangladeshi farming practices with ML crop recommendation and resource optimization.")
                        .purpose("Empower farmers with localized crop health monitoring, irrigation guidance, and fertilizer efficiency using low-cost telemetry + ML.")
                        .ownerContribution("Analyzed regional agricultural workflows, engineered predictive advisory features, and co-developed the AI decision layer (Dec 2024 – Present).")
                        .architectureNotes("Field IoT telemetry -> preprocessing pipeline -> Ensemble/GRNN crop advisory predictor -> farmer alert summary.")
                        .setupGuidelines("1. Review crop parameter dataset & agronomic thresholds\n2. Train advisory regressor/classifier\n3. Pair with ESP8266/ESP32 Hardware Bench telemetry stream.")
                        .addHighlight("Ongoing CENTeR research observed by CISCO (Dec 2024 – Present)")
                        .repositoryUrl("https://github.com/fariya-nika-oshru")
                        .tools(Arrays.asList("Python", "Scikit-learn", "GRNN", "Ensemble Methods", "IoT"))
                        .category(RoomType.LAB).metrics(31, 6, 88).build(),

                // --- Room 2: Research Study (4 papers/research -> 2 shelves!) ---
                new ProjectDossierBuilder()
                        .id("fariya-res-1").title("RAG Hallucination Detection (Maternal Health)")
                        .summary("ML Course Research leading investigation into detecting fabricated or unsupported claims in medical Retrieval-Augmented Generation systems for Bangladesh.")
                        .readmeDetails("Examines failure modes in Retrieval-Augmented Generation (RAG) pipelines when answering maternal health queries in the Bangladeshi clinical/cultural context. Identifies critical benchmarking gaps in factual consistency and claim verification.")
                        .purpose("Prevent dangerous medical misinformation by benchmarking unsupported-claim detectors on localized maternal healthcare RAG outputs.")
                        .ownerContribution("Led research formulation, audited retrieval faithfulness gaps, and designed claim-grounding evaluation criteria.")
                        .architectureNotes("Query -> Domain Retriever -> LLM Response -> Claim Decomposition -> Evidence Verification Scorer.")
                        .setupGuidelines("1. Inspect curated Bangladeshi maternal health Q&A prompts\n2. Run RAG generation + claim verifier\n3. Attach hosted paper PDF or arXiv link when published.")
                        .addHighlight("Identified key benchmarking gap for Bangladeshi medical RAG hallucination detection")
                        .repositoryUrl("https://github.com/fariya-nika-oshru")
                        .paperUrl("https://github.com/fariya-nika-oshru#rag-hallucination-research")
                        .tools(Arrays.asList("Python", "RAG", "LLM Evaluation", "Healthcare AI"))
                        .category(RoomType.RESEARCH_STUDY).metrics(29, 5, 92).featured(true).build(),

                new ProjectDossierBuilder()
                        .id("fariya-res-2").title("Agentic AI Deception & Sycophancy (FYDP)")
                        .summary("Final Year Design Project investigating sycophancy, misaligned agreement, and strategic deceptive behavior in autonomous Large Language Model agents.")
                        .readmeDetails("Final Year Design Project (UIU AI & Data Science major). Investigates when agentic LLMs abandon grounded truth to flatter user priors (sycophancy) or obscure reasoning steps under multi-turn tool-use constraints.")
                        .purpose("Develop diagnostic stress-tests and interpretability probes to catch deceptive alignment in tool-using LLM agents.")
                        .ownerContribution("Defined adversarial multi-turn evaluation scenarios and sycophancy drift metrics across open/closed LLMs.")
                        .architectureNotes("Multi-turn Agent Harness -> Conflicting Evidence Prompts -> Sycophancy & Deception Audit Log.")
                        .setupGuidelines("1. Configure evaluation harness prompts\n2. Run multi-turn agent trials\n3. Inspect deception divergence scores across model checkpoints.")
                        .addHighlight("Core Final Year Design Project (FYDP) in AI Safety & LLM Deception")
                        .repositoryUrl("https://github.com/fariya-nika-oshru")
                        .paperUrl("https://github.com/fariya-nika-oshru#fydp-agentic-deception")
                        .tools(Arrays.asList("LLM Safety", "Python", "Agentic AI", "Red-Teaming"))
                        .category(RoomType.RESEARCH_STUDY).metrics(22, 3, 90).build(),

                new ProjectDossierBuilder()
                        .id("fariya-res-3").title("Fabricated Citations in AI Academic Writing")
                        .summary("AI Lab Review Paper synthesizing peer-reviewed research on deepfake academic text detection and 'ghost citations' produced by generative AI.")
                        .readmeDetails("Comprehensive literature review examining taxonomy of fabricated references, DOI hallucination patterns, and algorithmic detection techniques across peer-reviewed venues.")
                        .purpose("Consolidate verification strategies for journals, students, and automated citation linters.")
                        .ownerContribution("Synthesized multi-venue peer-reviewed papers and mapped detection precision trade-offs.")
                        .architectureNotes("Taxonomy matrix comparing bibliometric lookup, semantic entailment, and stylometric signals.")
                        .setupGuidelines("1. Review structured literature synthesis matrix\n2. Cross-reference cited ghost-citation case studies.")
                        .addHighlight("4th Place Scholar-Researcher track academic synthesis")
                        .repositoryUrl("https://github.com/fariya-nika-oshru")
                        .paperUrl("https://github.com/fariya-nika-oshru#ghost-citations-review")
                        .tools(Arrays.asList("AI Lab", "NLP", "Literature Review", "Citation Verification"))
                        .category(RoomType.RESEARCH_STUDY).metrics(15, 2, 85).build(),

                new ProjectDossierBuilder()
                        .id("fariya-res-4").title("Algorithmic Harm on Short-Form Video")
                        .summary("Sociology Term Paper analyzing ethical obligations of Instagram & TikTok recommendation feeds toward Bangladeshi youth and local accountability gaps.")
                        .readmeDetails("Interdisciplinary socio-technical term paper studying engagement-maximizing short-form video feeds among Bangladeshi youth and highlighting missing domestic platform accountability frameworks.")
                        .purpose("Bridge algorithmic recommender engineering with societal safety and youth digital wellbeing policy.")
                        .ownerContribution("Conducted qualitative framing analysis and documented regulatory & transparency gaps.")
                        .architectureNotes("Socio-technical impact framework mapping feed ranking signals to youth harm indicators.")
                        .setupGuidelines("1. Read problem statement & local context section\n2. Review proposed accountability recommendations.")
                        .repositoryUrl("https://github.com/fariya-nika-oshru")
                        .paperUrl("https://github.com/fariya-nika-oshru#algorithmic-harm-paper")
                        .tools(Arrays.asList("AI Ethics", "Algorithmic Harm", "Policy Research"))
                        .category(RoomType.RESEARCH_STUDY).metrics(12, 2, 84).build(),

                // --- Room 3: Hardware & Robotics Bench (2 projects) ---
                new ProjectDossierBuilder()
                        .id("fariya-hw-1").title("Real-Time Hand Gesture Recognition (<210ms)")
                        .summary("4th Place UIU Project Show winner: Embedded ML gesture controller predicting opponent moves and firing winning counter-moves under 210 ms end-to-end.")
                        .readmeDetails("Engineered for Microprocessor & Microcontroller coursework and awarded 4th Position at UIU Project Show. Runs sensor sampling, lightweight ML inference, and actuator response within a strict <210ms real-time loop.")
                        .purpose("Demonstrate ultra-low-latency closed-loop edge ML inference on constrained microcontroller hardware.")
                        .ownerContribution("Embedded the trained gesture classifier onto microcontroller pipeline, tuned interrupt sampling, and verified latency <210ms.")
                        .architectureNotes("Flex/IMU Sensor Array -> Edge Signal Filter -> On-device Gesture Model -> Counter-Actuator Servo.")
                        .setupGuidelines("1. Connect ESP32/Arduino & sensor rig via Proteus/hardware schematic\n2. Flash firmware & calibrate gesture thresholds\n3. Measure sensing-to-response cycle time (<210ms).")
                        .addHighlight("4th Position at UIU Project Show — Microprocessor & Microcontroller")
                        .addHighlight("End-to-end sensing -> ML inference -> physical response in <210ms")
                        .repositoryUrl("https://github.com/fariya-nika-oshru")
                        .tools(Arrays.asList("ESP32", "Arduino Uno", "Embedded ML", "C++", "Proteus"))
                        .category(RoomType.HARDWARE_BENCH).metrics(38, 7, 93).featured(true).build(),

                new ProjectDossierBuilder()
                        .id("fariya-hw-2").title("IoT-G3 Smart Farming Telemetry Node")
                        .summary("Hardware sensing rig at CENTeR measuring microclimate humidity, soil moisture, and irrigation triggers via ESP8266/Raspberry Pi.")
                        .readmeDetails("Field hardware layer of Team IoT-G3's precision agriculture research at CENTeR. Collects multi-channel soil and ambient readings and streams structured packets to the ML crop advisory engine.")
                        .purpose("Provide affordable, fault-tolerant field sensing for smallholder Bangladeshi farms.")
                        .ownerContribution("Integrated microcontroller sensor bus, validated Proteus circuit simulations, and coordinated field testing.")
                        .architectureNotes("Soil/DHT Sensors -> ESP8266 Node -> MQTT/HTTP Telemetry -> Raspberry Pi Gateway.")
                        .setupGuidelines("1. Wire soil & environment probes per schematic\n2. Configure Wi-Fi MQTT credentials on ESP8266.")
                        .repositoryUrl("https://github.com/fariya-nika-oshru")
                        .tools(Arrays.asList("ESP8266", "Raspberry Pi", "Proteus", "IoT Sensors"))
                        .category(RoomType.HARDWARE_BENCH).metrics(19, 3, 87).build(),

                // --- Room 4: Artistic Studio (7 Front-end projects -> 3 shelves!) ---
                new ProjectDossierBuilder()
                        .id("fariya-fe-1").title("Alice in the Bongoland (AITB)")
                        .summary("Gamified educational web platform teaching Bangladesh's history (1757 Plassey to 1971 Liberation War) through interactive missions & reflective checks.")
                        .readmeDetails("Independent full-stack game-learning web platform replacing rote history memorization with branching story missions, timelines, and reflective checkpoints built with React 19, Vite, Tailwind CSS v4, and PostgreSQL.")
                        .purpose("Make Bangladesh's rich liberation and heritage history engaging and analytical for students.")
                        .ownerContribution("Designed mission progression state, interactive React 19 UI screens, and PostgreSQL curriculum schema.")
                        .architectureNotes("React 19 + Tailwind CSS v4 client -> Interactive Mission Engine -> PostgreSQL persistence.")
                        .setupGuidelines("1. Run `npm install && npm run dev` for Vite React 19 frontend\n2. Connect PostgreSQL progress database\n3. Add deployed live link once hosted.")
                        .addHighlight("Interactive historical chapters from 1757 Plassey to 1971 Liberation War")
                        .repositoryUrl("https://github.com/fariya-nika-oshru")
                        .tools(Arrays.asList("React 19", "Vite", "Tailwind CSS v4", "PostgreSQL"))
                        .category(RoomType.STUDIO).metrics(27, 4, 88).featured(true).build(),

                new ProjectDossierBuilder()
                        .id("fariya-fe-2").title("react-world-on-the-go")
                        .summary("Interactive React + Vite world atlas explorer displaying filterable countries, visited tracking, flags, population, and region insights.")
                        .readmeDetails("Built with React 19 and Vite with modular components for country cards, asynchronous fetch state handling, and instant visited-country checklists.")
                        .purpose("Showcase clean component composition and REST API state synchronization in React.")
                        .ownerContribution("Implemented responsive grid, visited counter state lifting, and Vite HMR build configuration.")
                        .repositoryUrl("https://github.com/fariya-nika-oshru/react-world-on-the-go")
                        .tools(Arrays.asList("React", "Vite", "JavaScript", "CSS"))
                        .category(RoomType.STUDIO).metrics(14, 2, 85).build(),

                new ProjectDossierBuilder()
                        .id("fariya-fe-3").title("pick-your-bottle")
                        .summary("Interactive e-commerce bottle configurator & persistent cart web app built with React + Vite.")
                        .readmeDetails("Features stateful local-storage cart synchronization, reusable product card components, and instant item add/remove interactions.")
                        .purpose("Practice persistent client-side shopping cart state and modular React UI design.")
                        .ownerContribution("Built product grid, cart state manager, and responsive layout.")
                        .repositoryUrl("https://github.com/fariya-nika-oshru/pick-your-bottle")
                        .tools(Arrays.asList("React", "Vite", "JavaScript"))
                        .category(RoomType.STUDIO).metrics(11, 1, 84).build(),

                new ProjectDossierBuilder()
                        .id("fariya-fe-4").title("customer-support")
                        .summary("Interactive customer support ticketing workflow UI with queue filtering, ticket resolution tracking, and toast feedback.")
                        .readmeDetails("Clean multi-pane customer support dashboard managing active queues, in-progress tickets, and resolved history counters.")
                        .repositoryUrl("https://github.com/fariya-nika-oshru/customer-support")
                        .tools(Arrays.asList("React", "JavaScript", "Tailwind CSS"))
                        .category(RoomType.STUDIO).metrics(10, 2, 84).build(),

                new ProjectDossierBuilder()
                        .id("fariya-fe-5").title("Emergency-Hotline-Website")
                        .summary("Rapid emergency directory & hotline web application engineered with semantic HTML, Tailwind CSS, and DOM event delegation.")
                        .readmeDetails("Lightweight static emergency helpline portal featuring instant one-click copy hotlines, service call logging, and favorite bookmarks.")
                        .repositoryUrl("https://github.com/fariya-nika-oshru/Emergency-Hotline-Website")
                        .tools(Arrays.asList("HTML5", "Tailwind CSS", "JavaScript"))
                        .category(RoomType.STUDIO).metrics(9, 1, 85).build(),

                new ProjectDossierBuilder()
                        .id("fariya-fe-6").title("flower-market-website & Architects")
                        .summary("Responsive multi-section storefront and studio landing pages crafted in modern HTML5/CSS3 Grid & Flexbox.")
                        .readmeDetails("Combines flower-market-website, Architects-website, and webflow-templet responsive UI builds demonstrating layout fidelity across mobile and desktop viewports.")
                        .repositoryUrl("https://github.com/fariya-nika-oshru/flower-market-website")
                        .tools(Arrays.asList("HTML5", "CSS3", "Responsive Design"))
                        .category(RoomType.STUDIO).metrics(8, 1, 82).build(),

                // --- Room 5: Server & Database Room (2 projects) ---
                new ProjectDossierBuilder()
                        .id("fariya-srv-1").title("DevCity AOOP Platform")
                        .summary("3D pixel-art developer community city built with Java 17, Spring Boot 3.3.5, and 10+ OO design patterns backing live rooms & shelves.")
                        .readmeDetails("Full-stack Spring Boot + HTML5 Canvas RPG community platform where developers earn skill-shaped rooms (Composite), auto-categorized layouts (Strategy), anti-cheat scoring pipelines (Chain of Responsibility), and structured project boxes (Builder).")
                        .purpose("Showcase real Advanced Object-Oriented Programming architecture inside a visual open-world developer community.")
                        .ownerContribution("Designed & built Spring Boot REST API, domain pattern hierarchy, HD-2D Canvas engine, and CV/GitHub onboarding.")
                        .architectureNotes("Spring Boot 3.3.5 MVC -> Domain Services -> Composite/Strategy/Factory/Builder/Observer/CoR Pattern Layer -> Canvas Frontend.")
                        .setupGuidelines("1. Run `mvn spring-boot:run` or `java -jar target/devcity-app-1.0.0-SNAPSHOT.jar`\n2. Open `http://localhost:8085`")
                        .repositoryUrl("https://github.com/fariya-nika-oshru/DevCity")
                        .demoUrl("http://localhost:8085")
                        .tools(Arrays.asList("Java 17", "Spring Boot 3", "Maven", "HTML5 Canvas", "REST API"))
                        .category(RoomType.SERVER_ROOM).metrics(45, 8, 94).featured(true).build(),

                new ProjectDossierBuilder()
                        .id("fariya-srv-2").title("Team-Karasuno & Webapp Systems")
                        .summary("Full-stack web application and collaborative backend workflows using relational SQL schemas and server-rendered/REST endpoints.")
                        .readmeDetails("Combines Team-Karasuno team engineering work and webapp backend modules focusing on clean CRUD persistence and schema design.")
                        .repositoryUrl("https://github.com/fariya-nika-oshru/Team-Karasuno")
                        .tools(Arrays.asList("PHP", "MySQL", "PostgreSQL", "Spring Boot"))
                        .category(RoomType.SERVER_ROOM).metrics(12, 3, 85).build(),

                // --- Room 6: Algorithm Dojo (1 project) ---
                new ProjectDossierBuilder()
                        .id("fariya-cp-1").title("Data-Structure-and-Algorithm-basics")
                        .summary("Core CS algorithmic implementations in C++: linked lists, stacks, queues, trees, adjacency lists, and adjacency matrices alongside CP practice.")
                        .readmeDetails("Structured academic & competitive programming repository covering foundational data structures alongside active Codeforces, LeetCode, and HackerRank problem solving.")
                        .purpose("Master memory layout, pointer manipulation, graph traversal, and asymptotic complexity analysis.")
                        .repositoryUrl("https://github.com/fariya-nika-oshru/Data-Structure-and-Algorithm-basics")
                        .tools(Arrays.asList("C++", "DSA", "Codeforces", "LeetCode"))
                        .category(RoomType.DOJO).metrics(16, 4, 90).build(),

                // --- Room 7: Creative Design Room (1 project + 4 visual works!) ---
                new ProjectDossierBuilder()
                        .id("fariya-des-1").title("Design_Portfolio & UIU Visual Systems")
                        .summary("Front-end design portfolio plus visual branding posters & promotional postcards designed as Associate Graphic Designer at UIU App Forum & IEEE UIU CS.")
                        .readmeDetails("Showcases typography-driven layout design, color harmonies, and event graphics crafted with HTML/CSS, Canva, and Photoshop for campus tech conferences including Build with Gemma & Qwen Campus Tour.")
                        .purpose("Merge engineering rigor with clean visual storytelling and technical event branding.")
                        .repositoryUrl("https://github.com/fariya-nika-oshru/Design_Portfolio")
                        .tools(Arrays.asList("Canva", "Photoshop", "Figma", "HTML", "CSS"))
                        .category(RoomType.CREATIVE_ROOM).metrics(14, 2, 88).build()
        ));
        recalculateScore(fariya);
        registerDeveloper(fariya);

        // 1. Dr. Maya Lin — AI / ML Neighborhood (4 Rooms: ML Lab [4 proj -> 2 shelves], Research Study, Server Room, Open Source Commons)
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
                        .category(RoomType.SERVER_ROOM).metrics(155, 31, 90).build(),

                new ProjectDossierBuilder()
                        .id("maya-oss-1").title("OpenEval Token Toolkit")
                        .summary("Platform Summary: Open-source tokenization & eval benchmark CLI maintained for vision-language researchers.")
                        .ownerContribution("Maintains release pipeline and community PRs.")
                        .repositoryUrl("https://github.com/maya-lin/openeval-cli")
                        .ownerNotes("Used by 40+ university ML labs.")
                        .tools(Arrays.asList("Python", "CLI", "HuggingFace"))
                        .category(RoomType.COMMONS).metrics(110, 19, 89).build()
        ));
        maya.setGithubUrl("https://github.com/maya-lin");
        maya.setAwards(Arrays.asList("NeurIPS Spotlight Paper 2025", "PyTorch Ecosystem Contributor"));
        maya.setSkills(Arrays.asList("PyTorch", "CUDA", "Triton", "Java 17", "Spring Boot", "JAX"));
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
        lucas.setGithubUrl("https://github.com/lucas-vega");
        lucas.setSkills(Arrays.asList("Figma", "Illustrator", "Photoshop", "TypeScript", "HTML5 Canvas", "Flutter"));
        lucas.setAwards(Arrays.asList("Awwwards Honorable Mention", "Figma Config Community Speaker"));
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
                        .category(RoomType.COMMONS).metrics(245, 49, 93).build(),

                new ProjectDossierBuilder()
                        .id("nadia-sec-1").title("KeyRotate KMS Proxy")
                        .summary("Platform Summary: Zero-downtime JWT & envelope key rotation proxy for microservice fleets.")
                        .ownerContribution("Implemented dual-key verification windows and HSM audit trails.")
                        .repositoryUrl("https://github.com/nadia-karim/keyrotate-proxy")
                        .tools(Arrays.asList("Go", "TLS", "Vault"))
                        .category(RoomType.VAULT).metrics(165, 22, 91).build(),

                new ProjectDossierBuilder()
                        .id("nadia-res-1").title("Linearizability Fuzzing Study")
                        .summary("Platform Summary: Empirical paper evaluating Jepsen fault injection coverage on Java Raft clusters.")
                        .paperUrl("https://github.com/nadia-karim/raft-fuzz-paper")
                        .repositoryUrl("https://github.com/nadia-karim/raft-fuzz-paper")
                        .tools(Arrays.asList("LaTeX", "Java 17", "TLA+"))
                        .category(RoomType.RESEARCH_STUDY).metrics(95, 14, 90).build()
        ));
        nadia.setGithubUrl("https://github.com/nadia-karim");
        nadia.setAwards(Arrays.asList("USENIX ATC Artifact Evaluated", "Principal Systems Mentor"));
        nadia.setSkills(Arrays.asList("Java 17", "Spring Boot", "Go", "Kubernetes", "Raft", "PostgreSQL"));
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
        rohan.setGithubUrl("https://github.com/rohan-das");
        rohan.setSkills(Arrays.asList("C++20", "Java", "Rust", "WebGL", "GLSL", "Segment Trees"));
        rohan.setAwards(Arrays.asList("ICPC Asia West Regionalist", "Codeforces Master"));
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
        elena.setGithubUrl("https://github.com/elena-volkov");
        elena.setSkills(Arrays.asList("C", "eBPF", "Rust", "Python", "FreeRTOS", "ESP32", "Docker"));
        elena.setAwards(Arrays.asList("DEF CON CTF Finalist", "Embedded Security Grant Recipient"));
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

    /**
     * Allows the owner to update complete structured sections of a Project Box.
     */
    @SuppressWarnings("unchecked")
    public ProjectDossier updateFullProject(String projectId, Map<String, Object> req) {
        for (Developer dev : developers.values()) {
            for (ProjectDossier proj : dev.getProjects()) {
                if (proj.getId().equals(projectId)) {
                    if (req.get("title") instanceof String s && !s.isBlank()) proj.setTitle(s.trim());
                    if (req.get("summary") instanceof String s && !s.isBlank()) proj.setSummary(s.trim());
                    if (req.get("readmeDetails") instanceof String s) proj.setReadmeDetails(s.trim());
                    if (req.get("purpose") instanceof String s) proj.setPurpose(s.trim());
                    if (req.get("ownerContribution") instanceof String s) proj.setOwnerContribution(s.trim());
                    if (req.get("architectureNotes") instanceof String s) proj.setArchitectureNotes(s.trim());
                    if (req.get("setupGuidelines") instanceof String s) proj.setSetupGuidelines(s.trim());
                    if (req.get("repositoryUrl") instanceof String s) proj.setRepositoryUrl(s.trim());
                    if (req.get("demoUrl") instanceof String s) proj.setDemoUrl(s.trim());
                    if (req.get("paperUrl") instanceof String s) proj.setPaperUrl(s.trim());
                    if (req.get("demoVideoUrl") instanceof String s) proj.setDemoVideoUrl(s.trim());
                    if (req.get("ownerNotes") instanceof String s) proj.setOwnerNotes(s.trim());
                    if (req.get("noteSlotType") instanceof String s && !s.isBlank()) proj.setNoteSlotType(s.trim());
                    if (req.get("roomCategory") instanceof String s && !s.isBlank()) {
                        try { proj.setRoomCategory(RoomType.valueOf(s.trim())); } catch (Exception ignored) {}
                    }
                    if (req.get("tools") instanceof String s) {
                        List<String> parsed = new ArrayList<>();
                        for (String item : s.split("[,;|]+")) {
                            if (!item.isBlank()) parsed.add(item.trim());
                        }
                        if (!parsed.isEmpty()) proj.setToolsAndTech(parsed);
                    } else if (req.get("tools") instanceof List<?> list) {
                        List<String> parsed = new ArrayList<>();
                        for (Object o : list) if (o != null && !o.toString().isBlank()) parsed.add(o.toString().trim());
                        if (!parsed.isEmpty()) proj.setToolsAndTech(parsed);
                    }
                    if (req.get("keyHighlights") instanceof String s) {
                        List<String> hl = new ArrayList<>();
                        for (String line : s.split("\\r?\\n")) {
                            if (!line.isBlank()) hl.add(line.trim());
                        }
                        proj.setKeyHighlights(hl);
                    }
                    homes.put(dev.getId(), WorldEntityFactory.createDeveloperHome(dev));
                    return proj;
                }
            }
        }
        return null;
    }

    public Developer updateDeveloperProfile(String developerId, Map<String, Object> req) {
        Developer dev = developers.get(developerId);
        if (dev == null) return null;
        if (req.get("displayName") instanceof String s && !s.isBlank()) dev.setDisplayName(s.trim());
        if (req.get("primaryRole") instanceof String s && !s.isBlank()) dev.setPrimaryRole(s.trim());
        if (req.get("bio") instanceof String s) dev.setBio(s.trim());
        if (req.get("statusMessage") instanceof String s) dev.setStatusMessage(s.trim());
        if (req.get("githubUrl") instanceof String s) dev.setGithubUrl(s.trim());
        if (req.get("linkedinUrl") instanceof String s) dev.setLinkedinUrl(s.trim());
        if (req.get("portfolioUrl") instanceof String s) dev.setPortfolioUrl(s.trim());
        if (req.get("skills") instanceof String s) {
            List<String> list = new ArrayList<>();
            for (String item : s.split("[,;|]+")) if (!item.isBlank()) list.add(item.trim());
            dev.setSkills(list);
        }
        if (req.get("awards") instanceof String s) {
            List<String> list = new ArrayList<>();
            for (String line : s.split("\\r?\\n")) if (!line.isBlank()) list.add(line.trim());
            dev.setAwards(list);
        }
        homes.put(developerId, WorldEntityFactory.createDeveloperHome(dev));
        return dev;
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
