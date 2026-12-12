package com.devcity.service;

import com.devcity.domain.builder.ProjectDossierBuilder;
import com.devcity.domain.composite.HomeComposite;
import com.devcity.domain.model.*;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.text.PDFTextStripper;
import org.springframework.stereotype.Service;

import java.io.ByteArrayInputStream;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Automatically analyzes a user's GitHub profile, CV/Resume (PDF or text), and optional links
 * to recommend the best-suited DevCity neighborhood, build 1..N skill-shaped rooms, populate
 * 3-row project shelves, and leave live/demo video slots ready for owner customization.
 */
@Service
public class ProfileOnboardingService {

    private final DeveloperHomeService developerHomeService;
    private final HttpClient httpClient;

    public static class OnboardingRequest {
        public String username;
        public String displayName;
        public String githubUrl;
        public String cvText;
        public String linkedinUrl;
        public String portfolioUrl;
        public String primaryRole;
        public String bio;
        public String skillsCsv;
        public String researchFocus;
        public String avatarSprite;
    }

    public static class OnboardingResult {
        public Developer developer;
        public HomeComposite home;
        public CityDistrict recommendedDistrict;
        public String recommendationReason;
        public int githubReposDetected;
        public int cvItemsDetected;
        public int roomsCreated;
        public int projectsCreated;
    }

    public ProfileOnboardingService(DeveloperHomeService developerHomeService) {
        this.developerHomeService = developerHomeService;
        this.httpClient = HttpClient.newBuilder()
                .connectTimeout(Duration.ofSeconds(6))
                .followRedirects(HttpClient.Redirect.NORMAL)
                .build();
    }

    public String extractTextFromPdf(byte[] pdfBytes) throws Exception {
        try (PDDocument document = PDDocument.load(new ByteArrayInputStream(pdfBytes))) {
            PDFTextStripper stripper = new PDFTextStripper();
            return stripper.getText(document);
        }
    }

    public OnboardingResult registerNewResident(OnboardingRequest req) {
        String cleanHandle = extractGitHubUsername(req.githubUrl);
        String username = firstNonBlank(req.username, cleanHandle, "dev_" + (System.currentTimeMillis() % 10000));
        String displayName = firstNonBlank(req.displayName, cleanHandle != null ? cleanHandle : username);
        String normalizedId = username.toLowerCase().replaceAll("[^a-z0-9_]", "_");

        // Fetch live GitHub repositories if handle is given
        List<RepoInfo> fetchedRepos = cleanHandle != null ? fetchGitHubRepositories(cleanHandle) : Collections.emptyList();

        // Parse CV text for skills, projects, papers, awards, bio
        CvAnalysis cv = analyzeCvText(req.cvText, req.skillsCsv);

        // Merge projects from GitHub repos + CV items
        Map<String, ProjectDossier> mergedProjects = new LinkedHashMap<>();
        int cvCount = 0;

        for (CvProject cp : cv.projects) {
            String key = normalizeKey(cp.title);
            ProjectDossier d = new ProjectDossierBuilder()
                    .id(normalizedId + "-cv-" + (++cvCount))
                    .title(cp.title)
                    .summary(cp.details)
                    .readmeDetails(cp.details)
                    .purpose(cp.isResearch ? "Academic & empirical investigation documented in CV." : "Engineered project work highlighted in CV portfolio.")
                    .ownerContribution(cp.contribution != null ? cp.contribution : "Designed architecture, implemented system, and evaluated outcomes.")
                    .architectureNotes("Structured pipeline derived from CV & technical overview.")
                    .setupGuidelines(cp.isResearch
                            ? "1. Read paper abstract & benchmark methodology.\n2. Inspect evaluation metrics & findings.\n3. Add published paper/preprint URL in Project Settings."
                            : "1. Clone repository from GitHub.\n2. Configure dependencies.\n3. Add Live Demo URL & Walkthrough Video in Project Settings.")
                    .tools(cp.tools.isEmpty() ? inferTools(cp.title + " " + cp.details) : cp.tools)
                    .category(cp.roomType)
                    .repositoryUrl(cleanHandle != null ? "https://github.com/" + cleanHandle : "https://github.com")
                    .paperUrl(cp.paperUrl != null ? cp.paperUrl : "")
                    .highlights(cp.highlights)
                    .metrics(24, 5, 88)
                    .featured(cvCount <= 2)
                    .build();
            mergedProjects.put(key, d);
        }

        int repoIdx = 0;
        for (RepoInfo repo : fetchedRepos) {
            repoIdx++;
            String key = normalizeKey(repo.name);
            RoomType inferredRoom = classifyRoom(repo.name, repo.description + " " + repo.readme, repo.language);
            List<String> tools = inferTools(repo.name + " " + repo.language + " " + repo.description + " " + repo.readme);

            if (mergedProjects.containsKey(key)) {
                ProjectDossier existing = mergedProjects.get(key);
                existing.setRepositoryUrl(repo.htmlUrl);
                if (repo.readme != null && !repo.readme.isBlank() && existing.getReadmeDetails().length() < repo.readme.length()) {
                    existing.setReadmeDetails(trimSnippet(repo.readme, 900));
                }
                for (String t : tools) {
                    if (!existing.getToolsAndTech().contains(t)) existing.getToolsAndTech().add(t);
                }
            } else {
                String summaryText = firstNonBlank(repo.description, trimSnippet(repo.readme, 260),
                        "GitHub repository detected from @" + cleanHandle + " (" + inferredRoom.getDisplayName() + ").");
                String readmeText = firstNonBlank(trimSnippet(repo.readme, 900), summaryText);
                ProjectDossier d = new ProjectDossierBuilder()
                        .id(normalizedId + "-gh-" + repoIdx)
                        .title(repo.name)
                        .summary(summaryText)
                        .readmeDetails(readmeText)
                        .purpose("Open repository built in " + (repo.language != null && !repo.language.isBlank() ? repo.language : inferredRoom.getDisplayName()) + ".")
                        .ownerContribution("Authored and maintained source code in github.com/" + cleanHandle + "/" + repo.name + ". Customize contribution details anytime.")
                        .architectureNotes("Auto-categorized into " + inferredRoom.getDisplayName() + " from repository stack & README analysis.")
                        .setupGuidelines("1. Clone `" + repo.htmlUrl + "`\n2. Install dependencies (" + String.join(", ", tools) + ")\n3. Attach Live Website Link & Demo Video URL manually below.")
                        .tools(tools)
                        .category(inferredRoom)
                        .repositoryUrl(repo.htmlUrl)
                        .metrics(repo.stars, repo.forks, 85)
                        .featured(repoIdx <= 2)
                        .build();
                mergedProjects.put(key, d);
            }
        }

        // Ensure at least 1 starter project if neither GitHub repos nor CV listed explicit project blocks
        if (mergedProjects.isEmpty()) {
            RoomType fallbackRoom = classifyRoom(req.primaryRole, req.skillsCsv + " " + req.cvText, "");
            mergedProjects.put("starter", new ProjectDossierBuilder()
                    .id(normalizedId + "-starter-1")
                    .title(displayName + " Starter Showcase")
                    .summary(firstNonBlank(req.bio, "Personal workspace generated during DevCity onboarding."))
                    .readmeDetails("Add your GitHub repositories or manual project cards from your Profile Manager.")
                    .tools(cv.skills.isEmpty() ? Arrays.asList("Software Engineering", "Git") : cv.skills)
                    .category(fallbackRoom)
                    .repositoryUrl(cleanHandle != null ? "https://github.com/" + cleanHandle : "https://github.com")
                    .build());
        }

        List<ProjectDossier> finalProjects = new ArrayList<>(mergedProjects.values());
        DistrictMatch match = recommendDistrict(finalProjects, req.cvText, req.skillsCsv, req.researchFocus);

        Developer dev = new Developer(
                normalizedId,
                username,
                displayName,
                firstNonBlank(req.bio, cv.summary, match.summaryBio),
                firstNonBlank(req.avatarSprite, pickAvatarForDistrict(match.district)),
                firstNonBlank(req.primaryRole, match.suggestedRole),
                finalProjects.size() >= 6 ? DeveloperLevel.HOUSE : DeveloperLevel.TOWNHOUSE,
                match.district,
                ApartmentPrivacy.PUBLIC,
                "Plot " + (100 + Math.abs(normalizedId.hashCode() % 800)) + ", " + match.district.getDisplayName(),
                1, 1,
                "Joined " + match.district.getDisplayName() + " via GitHub & CV onboarding!",
                180, 140, 14, 65
        );
        dev.setGithubUrl(cleanHandle != null ? "https://github.com/" + cleanHandle : req.githubUrl);
        dev.setLinkedinUrl(req.linkedinUrl);
        dev.setPortfolioUrl(req.portfolioUrl);
        dev.setCvSummary(trimSnippet(req.cvText, 1200));
        dev.setAwards(cv.awards);
        dev.setSkills(cv.skills);
        dev.setStreakGrid(Arrays.asList(2,3,4,2,3,4,3, 3,4,3,4,4,2,3, 4,3,4,3,4,4,3, 3,4,4,3,4,4,4));
        dev.setProjects(finalProjects);

        // If user has Graphic Design / UI/UX work, create visual works for Creative Design Room
        boolean hasDesign = finalProjects.stream().anyMatch(p -> p.getRoomCategory() == RoomType.CREATIVE_ROOM)
                || (req.cvText + " " + req.skillsCsv).toLowerCase().contains("canva")
                || (req.cvText + " " + req.skillsCsv).toLowerCase().contains("photoshop")
                || (req.cvText + " " + req.skillsCsv).toLowerCase().contains("figma")
                || (req.cvText + " " + req.skillsCsv).toLowerCase().contains("graphic design");
        if (hasDesign) {
            dev.setVisualWorks(Arrays.asList(
                    new VisualWorkItem(normalizedId + "-vis-1", displayName + " Identity Poster", "POSTER", "Canva + Photoshop",
                            "Auto-generated studio poster celebrating visual design & branding contributions.",
                            Arrays.asList("#0f172a", "#ec4899", "#fbbf24"), "TYPOGRAPHY"),
                    new VisualWorkItem(normalizedId + "-vis-2", "Community Event Postcard", "POSTCARD", "Figma / Design Portfolio",
                            "Promotional postcard created for campus & technical community showcases.",
                            Arrays.asList("#1e293b", "#38bdf8", "#f8fafc"), "GEOMETRIC")
            ));
        }

        developerHomeService.recalculateScore(dev);
        developerHomeService.registerDeveloper(dev);
        HomeComposite home = developerHomeService.getHome(dev.getId());

        OnboardingResult res = new OnboardingResult();
        res.developer = dev;
        res.home = home;
        res.recommendedDistrict = match.district;
        res.recommendationReason = match.reason;
        res.githubReposDetected = fetchedRepos.size();
        res.cvItemsDetected = cvCount;
        res.roomsCreated = home.getRooms().size();
        res.projectsCreated = finalProjects.size();
        return res;
    }

    public OnboardingResult syncExistingProfile(String developerId, OnboardingRequest req) {
        Developer existing = developerHomeService.getDeveloper(developerId);
        if (existing == null) return null;

        if (req.displayName != null && !req.displayName.isBlank()) existing.setDisplayName(req.displayName.trim());
        if (req.primaryRole != null && !req.primaryRole.isBlank()) existing.setPrimaryRole(req.primaryRole.trim());
        if (req.bio != null && !req.bio.isBlank()) existing.setBio(req.bio.trim());
        if (req.githubUrl != null && !req.githubUrl.isBlank()) existing.setGithubUrl(req.githubUrl.trim());
        if (req.linkedinUrl != null) existing.setLinkedinUrl(req.linkedinUrl.trim());
        if (req.portfolioUrl != null) existing.setPortfolioUrl(req.portfolioUrl.trim());
        if (req.cvText != null && !req.cvText.isBlank()) existing.setCvSummary(trimSnippet(req.cvText, 1200));

        String handle = extractGitHubUsername(firstNonBlank(req.githubUrl, existing.getGithubUrl()));
        List<RepoInfo> fetchedRepos = handle != null ? fetchGitHubRepositories(handle) : Collections.emptyList();
        CvAnalysis cv = analyzeCvText(req.cvText, req.skillsCsv);

        Map<String, ProjectDossier> existingByTitle = new LinkedHashMap<>();
        for (ProjectDossier p : existing.getProjects()) {
            existingByTitle.put(normalizeKey(p.getTitle()), p);
        }

        int added = 0;
        for (CvProject cp : cv.projects) {
            if (!existingByTitle.containsKey(normalizeKey(cp.title))) {
                ProjectDossier d = new ProjectDossierBuilder()
                        .id(developerId + "-sync-cv-" + System.currentTimeMillis() + "-" + added)
                        .title(cp.title)
                        .summary(cp.details)
                        .readmeDetails(cp.details)
                        .ownerContribution(cp.contribution != null ? cp.contribution : "Imported from updated CV.")
                        .tools(cp.tools.isEmpty() ? inferTools(cp.title + " " + cp.details) : cp.tools)
                        .category(cp.roomType)
                        .repositoryUrl(handle != null ? "https://github.com/" + handle : "https://github.com")
                        .paperUrl(cp.paperUrl != null ? cp.paperUrl : "")
                        .build();
                existingByTitle.put(normalizeKey(cp.title), d);
                added++;
            }
        }
        for (RepoInfo repo : fetchedRepos) {
            if (!existingByTitle.containsKey(normalizeKey(repo.name))) {
                RoomType rt = classifyRoom(repo.name, repo.description + " " + repo.readme, repo.language);
                List<String> tools = inferTools(repo.name + " " + repo.language + " " + repo.description + " " + repo.readme);
                ProjectDossier d = new ProjectDossierBuilder()
                        .id(developerId + "-sync-gh-" + System.currentTimeMillis() + "-" + added)
                        .title(repo.name)
                        .summary(firstNonBlank(repo.description, trimSnippet(repo.readme, 260), "Synced from GitHub repository."))
                        .readmeDetails(firstNonBlank(trimSnippet(repo.readme, 900), repo.description, "Repository synced from GitHub."))
                        .tools(tools)
                        .category(rt)
                        .repositoryUrl(repo.htmlUrl)
                        .metrics(repo.stars, repo.forks, 85)
                        .build();
                existingByTitle.put(normalizeKey(repo.name), d);
                added++;
            }
        }

        if (!cv.awards.isEmpty()) {
            LinkedHashSet<String> awardsSet = new LinkedHashSet<>(existing.getAwards());
            awardsSet.addAll(cv.awards);
            existing.setAwards(new ArrayList<>(awardsSet));
        }
        if (!cv.skills.isEmpty()) {
            LinkedHashSet<String> skillsSet = new LinkedHashSet<>(existing.getSkills());
            skillsSet.addAll(cv.skills);
            existing.setSkills(new ArrayList<>(skillsSet));
        }

        existing.setProjects(new ArrayList<>(existingByTitle.values()));
        developerHomeService.recalculateScore(existing);
        developerHomeService.registerDeveloper(existing);
        HomeComposite home = developerHomeService.getHome(existing.getId());

        OnboardingResult res = new OnboardingResult();
        res.developer = existing;
        res.home = home;
        res.recommendedDistrict = existing.getDistrict();
        res.recommendationReason = "Synced " + fetchedRepos.size() + " GitHub repo(s) and added " + added + " new project(s) across " + home.getRooms().size() + " skill room(s).";
        res.githubReposDetected = fetchedRepos.size();
        res.cvItemsDetected = cv.projects.size();
        res.roomsCreated = home.getRooms().size();
        res.projectsCreated = existing.getProjects().size();
        return res;
    }

    // =========================================================================
    // GitHub Scraper (Web HTML + Raw README fallback, avoids rate limits!)
    // =========================================================================
    public List<RepoInfo> fetchGitHubRepositories(String handle) {
        List<RepoInfo> list = new ArrayList<>();
        try {
            HttpRequest req = HttpRequest.newBuilder()
                    .uri(URI.create("https://github.com/" + handle + "?tab=repositories"))
                    .timeout(Duration.ofSeconds(6))
                    .header("User-Agent", "DevCity-SpringBoot")
                    .GET().build();
            HttpResponse<String> resp = httpClient.send(req, HttpResponse.BodyHandlers.ofString());
            if (resp.statusCode() != 200) return list;

            String html = resp.body();
            Pattern p = Pattern.compile("href=\"/" + Pattern.quote(handle) + "/([^\"?/#]+)\"[^>]*itemprop=\"name codeRepository\"[^>]*>");
            Matcher m = p.matcher(html);
            LinkedHashSet<String> names = new LinkedHashSet<>();
            while (m.find() && names.size() < 16) {
                names.add(m.group(1));
            }
            for (String repoName : names) {
                RepoInfo r = new RepoInfo();
                r.name = repoName;
                r.htmlUrl = "https://github.com/" + handle + "/" + repoName;
                r.readme = fetchRawReadme(handle, repoName);
                r.description = extractDescriptionFromReadme(r.readme);
                r.language = inferLanguageFromNameAndReadme(repoName, r.readme);
                list.add(r);
            }
        } catch (Exception ignored) {
            // Graceful fallback when offline or blocked
        }
        return list;
    }

    private String fetchRawReadme(String handle, String repo) {
        for (String branch : Arrays.asList("main", "master")) {
            try {
                HttpRequest req = HttpRequest.newBuilder()
                        .uri(URI.create("https://raw.githubusercontent.com/" + handle + "/" + repo + "/" + branch + "/README.md"))
                        .timeout(Duration.ofSeconds(3))
                        .header("User-Agent", "DevCity-SpringBoot")
                        .GET().build();
                HttpResponse<String> resp = httpClient.send(req, HttpResponse.BodyHandlers.ofString());
                if (resp.statusCode() == 200 && resp.body() != null && !resp.body().isBlank()) {
                    return resp.body();
                }
            } catch (Exception ignored) {}
        }
        return "";
    }

    private String extractDescriptionFromReadme(String readme) {
        if (readme == null || readme.isBlank()) return "";
        for (String line : readme.split("\\r?\\n")) {
            String cleaned = line.replaceAll("<[^>]+>", " ").replaceAll("[#`*\\[\\]()]", "").trim();
            if (cleaned.length() >= 18 && !cleaned.toLowerCase().startsWith("http")) {
                return trimSnippet(cleaned, 210);
            }
        }
        return "";
    }

    // =========================================================================
    // CV Parser & Room / District Classification
    // =========================================================================
    private CvAnalysis analyzeCvText(String rawCv, String skillsCsv) {
        CvAnalysis out = new CvAnalysis();
        if (skillsCsv != null && !skillsCsv.isBlank()) {
            for (String s : skillsCsv.split("[,;|]+")) {
                if (!s.isBlank()) out.skills.add(s.trim());
            }
        }
        if (rawCv == null || rawCv.isBlank()) return out;

        String[] lines = rawCv.split("\\r?\\n");
        String section = "GENERAL";
        CvProject activeProject = null;

        for (String rawLine : lines) {
            String line = rawLine.trim();
            if (line.isEmpty()) continue;
            String upper = line.toUpperCase(Locale.ROOT);

            if (upper.startsWith("RESEARCH") || upper.contains("ACADEMIC PROJECTS")) {
                section = "RESEARCH";
                activeProject = null;
                continue;
            } else if (upper.startsWith("TECHNICAL PROJECTS") || upper.equals("PROJECTS")) {
                section = "PROJECTS";
                activeProject = null;
                continue;
            } else if (upper.startsWith("AWARDS") || upper.startsWith("HONORS") || upper.startsWith("ACHIEVEMENTS")) {
                section = "AWARDS";
                activeProject = null;
                continue;
            } else if (upper.startsWith("TECHNICAL SKILLS") || upper.startsWith("SKILLS")) {
                section = "SKILLS";
                activeProject = null;
                continue;
            } else if (upper.startsWith("PROFESSIONAL SUMMARY") || upper.startsWith("SUMMARY")) {
                section = "SUMMARY";
                activeProject = null;
                continue;
            } else if (upper.startsWith("EDUCATION") || upper.startsWith("LEADERSHIP") || upper.startsWith("PUBLIC SPEAKING") || upper.startsWith("ADDITIONAL")) {
                section = upper;
                activeProject = null;
                continue;
            }

            if ("SUMMARY".equals(section) && out.summary.isBlank()) {
                out.summary = line;
            } else if ("AWARDS".equals(section)) {
                out.awards.add(line.replaceFirst("^[•\\-*]\\s*", ""));
            } else if ("SKILLS".equals(section)) {
                String rhs = line.contains(":") ? line.substring(line.indexOf(':') + 1) : line;
                for (String token : rhs.split("[,;]+")) {
                    String t = token.replaceAll("^[•\\-*\\s]+", "").trim();
                    if (!t.isBlank() && t.length() <= 36) out.skills.add(t);
                }
            } else if ("RESEARCH".equals(section) || "PROJECTS".equals(section)) {
                boolean isBullet = line.startsWith("•") || line.startsWith("-") || line.startsWith("*");
                if (!isBullet && line.length() >= 5 && line.length() <= 115 && !line.toLowerCase().startsWith("idea:") && !line.toLowerCase().startsWith("tech stack:")) {
                    activeProject = new CvProject();
                    activeProject.title = line.replaceAll("\\s+(Machine Learning|Microprocessor|Undergraduate|AI Lab|Sociology|SE Capstone|Independent Project).*$", "").trim();
                    if (activeProject.title.isEmpty()) activeProject.title = line;
                    activeProject.isResearch = "RESEARCH".equals(section) || line.toLowerCase().contains("paper") || line.toLowerCase().contains("research");
                    activeProject.roomType = classifyRoom(activeProject.title, line + " " + section, "");
                    out.projects.add(activeProject);
                } else if (activeProject != null) {
                    String body = line.replaceFirst("^[•\\-*]\\s*", "");
                    if (body.toLowerCase().startsWith("tech stack:")) {
                        for (String t : body.substring(body.indexOf(':') + 1).split(",")) {
                            if (!t.isBlank()) activeProject.tools.add(t.trim());
                        }
                    } else if (body.toLowerCase().startsWith("idea:")) {
                        activeProject.details = body.substring(5).trim() + (activeProject.details.isEmpty() ? "" : "\n" + activeProject.details);
                    } else {
                        activeProject.highlights.add(body);
                        activeProject.details = activeProject.details.isEmpty() ? body : activeProject.details + "\n" + body;
                    }
                    activeProject.roomType = classifyRoom(activeProject.title, activeProject.details + " " + String.join(" ", activeProject.tools), "");
                }
            }
        }
        return out;
    }

    public RoomType classifyRoom(String title, String details, String language) {
        String text = ((title != null ? title : "") + " " + (details != null ? details : "") + " " + (language != null ? language : "")).toLowerCase(Locale.ROOT);
        if (containsAny(text, "paper", "review paper", "term paper", "research", "fydp", "deception", "sycophancy", "hallucination", "citation", "sociology")) {
            if (containsAny(text, "esp", "iot", "microcontroller", "microprocessor")) {
                return RoomType.HARDWARE_BENCH;
            }
            return RoomType.RESEARCH_STUDY;
        }
        if (containsAny(text, "esp32", "esp8266", "arduino", "stm32", "microcontroller", "microprocessor", "gesture", "robotics", "iot", "proteus", "sensor")) {
            return RoomType.HARDWARE_BENCH;
        }
        if (containsAny(text, "homelanderai", "machine learning", "deep learning", "pytorch", "onnx", "scikit", "sentiment", "tf-idf", "lstm", "distilbert", "neural", "cnn", "rag", "llm", "ai/ml")) {
            return RoomType.LAB;
        }
        if (containsAny(text, "design_portfolio", "figma", "canva", "photoshop", "illustrator", "graphic design", "poster", "postcard", "ui/ux")) {
            return RoomType.CREATIVE_ROOM;
        }
        if (containsAny(text, "data-structure", "algorithm", "dsa", "codeforces", "leetcode", "competitive", "graph", "segment tree")) {
            return RoomType.DOJO;
        }
        if (containsAny(text, "ctf", "cybersecurity", "crypt", "vault", "security", "owasp")) {
            return RoomType.VAULT;
        }
        if (containsAny(text, "docker", "kubernetes", "devops", "cloud", "terraform", "ci/cd")) {
            return RoomType.GARAGE;
        }
        if (containsAny(text, "flutter", "android", "ios", "swift", "kotlin", "mobile")) {
            return RoomType.MOBILE_LOUNGE;
        }
        if (containsAny(text, "unity", "godot", "unreal", "shader", "voxel", "game engine")) {
            return RoomType.GAME_WORKSHOP;
        }
        if (containsAny(text, "spring boot", "backend", "postgres", "postgresql", "mysql", "fastapi", "api", "database", "karasuno", "webapp", "java", "php", "devcity")) {
            return RoomType.SERVER_ROOM;
        }
        if (containsAny(text, "react", "vite", "next.js", "tailwind", "html", "css", "javascript", "typescript", "website", "bottle", "hotline", "flower", "architects", "webflow", "bongoland", "customer-support", "frontend")) {
            return RoomType.STUDIO;
        }
        return RoomType.SERVER_ROOM;
    }

    private DistrictMatch recommendDistrict(List<ProjectDossier> projects, String cvText, String skillsCsv, String researchFocus) {
        Map<CityDistrict, Integer> weights = new EnumMap<>(CityDistrict.class);
        for (CityDistrict d : CityDistrict.values()) weights.put(d, 0);

        for (ProjectDossier p : projects) {
            CityDistrict mapped = mapRoomToDistrict(p.getRoomCategory());
            weights.put(mapped, weights.get(mapped) + 12);
            String pText = ((p.getTitle() != null ? p.getTitle() : "") + " " + (p.getSummary() != null ? p.getSummary() : "")).toLowerCase(Locale.ROOT);
            if (p.getRoomCategory() == RoomType.RESEARCH_STUDY && containsAny(pText, "rag", "llm", "machine learning", "ai", "neural", "hallucination", "deception")) {
                weights.put(CityDistrict.AI_ML, weights.get(CityDistrict.AI_ML) + 14);
            }
        }
        String corpus = ((cvText != null ? cvText : "") + " " + (skillsCsv != null ? skillsCsv : "") + " " + (researchFocus != null ? researchFocus : "")).toLowerCase(Locale.ROOT);
        weights.put(CityDistrict.AI_ML, weights.get(CityDistrict.AI_ML) + 9 * countMatches(corpus, "artificial intelligence", "machine learning", "data science", "rag", "llm", "pytorch", "deep learning", "scikit", "tensorflow"));
        weights.put(CityDistrict.FRONTEND, weights.get(CityDistrict.FRONTEND) + 8 * countMatches(corpus, "react", "next.js", "tailwind", "frontend", "html", "css", "vite"));
        weights.put(CityDistrict.BACKEND, weights.get(CityDistrict.BACKEND) + 8 * countMatches(corpus, "spring boot", "postgresql", "fastapi", "backend", "microservice", "rest api", "mysql"));
        weights.put(CityDistrict.EMBEDDED_IOT, weights.get(CityDistrict.EMBEDDED_IOT) + 8 * countMatches(corpus, "esp32", "esp8266", "arduino", "robotics", "iot", "microcontroller"));
        weights.put(CityDistrict.RESEARCH, weights.get(CityDistrict.RESEARCH) + 6 * countMatches(corpus, "research", "paper", "publication", "ieee", "journal"));
        weights.put(CityDistrict.DESIGN, weights.get(CityDistrict.DESIGN) + 8 * countMatches(corpus, "graphic design", "figma", "canva", "photoshop", "illustrator"));
        weights.put(CityDistrict.CYBERSECURITY, weights.get(CityDistrict.CYBERSECURITY) + 9 * countMatches(corpus, "ctf", "cybersecurity", "cryptography", "owasp", "pentest"));
        weights.put(CityDistrict.COMPETITIVE_PROGRAMMING, weights.get(CityDistrict.COMPETITIVE_PROGRAMMING) + 9 * countMatches(corpus, "codeforces", "leetcode", "hackerrank", "competitive programming", "icpc"));

        CityDistrict best = CityDistrict.AI_ML;
        int bestScore = -1;
        for (Map.Entry<CityDistrict, Integer> e : weights.entrySet()) {
            if (e.getValue() > bestScore) {
                bestScore = e.getValue();
                best = e.getKey();
            }
        }

        DistrictMatch m = new DistrictMatch();
        m.district = best;
        m.suggestedRole = best.getDisplayName() + " Builder & Researcher";
        m.summaryBio = "Multi-disciplinary builder categorized into " + best.getDisplayName() + " from GitHub & CV analysis.";
        m.reason = "Your strongest project depth, technical skills, and academic/engineering work align closest with the **"
                + best.getDisplayName() + "** neighborhood (" + best.getIcon() + ").";
        return m;
    }

    private int countMatches(String haystack, String... needles) {
        int c = 0;
        for (String n : needles) {
            if (haystack.contains(n)) c++;
        }
        return c;
    }

    private CityDistrict mapRoomToDistrict(RoomType rt) {
        if (rt == null) return CityDistrict.BACKEND;
        switch (rt) {
            case LAB: return CityDistrict.AI_ML;
            case RESEARCH_STUDY: return CityDistrict.RESEARCH;
            case DOJO: return CityDistrict.COMPETITIVE_PROGRAMMING;
            case STUDIO: return CityDistrict.FRONTEND;
            case CREATIVE_ROOM: return CityDistrict.DESIGN;
            case MOBILE_LOUNGE: return CityDistrict.MOBILE;
            case GAME_WORKSHOP: return CityDistrict.GAME_DEV;
            case GARAGE: return CityDistrict.DEVOPS_CLOUD;
            case VAULT: return CityDistrict.CYBERSECURITY;
            case HARDWARE_BENCH: return CityDistrict.EMBEDDED_IOT;
            case COMMONS: return CityDistrict.OPEN_SOURCE;
            case SERVER_ROOM:
            default: return CityDistrict.BACKEND;
        }
    }

    private List<String> inferTools(String text) {
        String low = (text != null ? text : "").toLowerCase(Locale.ROOT);
        LinkedHashSet<String> tools = new LinkedHashSet<>();
        Map<String, String> catalog = new LinkedHashMap<>();
        catalog.put("pytorch", "PyTorch");
        catalog.put("onnx", "ONNX Runtime");
        catalog.put("fastapi", "FastAPI");
        catalog.put("scikit", "Scikit-learn");
        catalog.put("python", "Python");
        catalog.put("react", "React");
        catalog.put("next.js", "Next.js");
        catalog.put("vite", "Vite");
        catalog.put("tailwind", "Tailwind CSS");
        catalog.put("spring boot", "Spring Boot");
        catalog.put("java", "Java");
        catalog.put("postgres", "PostgreSQL");
        catalog.put("mysql", "MySQL");
        catalog.put("esp32", "ESP32");
        catalog.put("esp8266", "ESP8266");
        catalog.put("arduino", "Arduino");
        catalog.put("figma", "Figma");
        catalog.put("canva", "Canva");
        catalog.put("photoshop", "Photoshop");
        catalog.put("c++", "C++");
        catalog.put("javascript", "JavaScript");
        catalog.put("html", "HTML & CSS");
        for (Map.Entry<String, String> e : catalog.entrySet()) {
            if (low.contains(e.getKey())) tools.add(e.getValue());
        }
        if (tools.isEmpty()) tools.add("GitHub");
        return new ArrayList<>(tools);
    }

    private String inferLanguageFromNameAndReadme(String name, String readme) {
        String text = (name + " " + readme).toLowerCase(Locale.ROOT);
        if (text.contains("pytorch") || text.contains("fastapi") || text.contains("python")) return "Python";
        if (text.contains("spring boot") || text.contains("maven") || text.contains("devcity")) return "Java";
        if (text.contains("react") || text.contains("vite") || text.contains("tailwind") || text.contains("bottle") || text.contains("hotline")) return "JavaScript";
        if (text.contains("algorithm") || text.contains("data-structure")) return "C++";
        return "Web / Full-Stack";
    }

    private String pickAvatarForDistrict(CityDistrict d) {
        switch (d) {
            case AI_ML:
            case DATA_DB: return "avatar_cyan";
            case DESIGN:
            case FRONTEND: return "avatar_pink";
            case CYBERSECURITY: return "avatar_red";
            case EMBEDDED_IOT:
            case OPEN_SOURCE: return "avatar_green";
            case COMPETITIVE_PROGRAMMING: return "avatar_yellow";
            default: return "avatar_blue";
        }
    }

    public String extractGitHubUsername(String input) {
        if (input == null || input.isBlank()) return null;
        String cleaned = input.trim().replaceAll("/+$", "");
        Matcher m = Pattern.compile("github\\.com/([A-Za-z0-9-]+)").matcher(cleaned);
        if (m.find()) return m.group(1);
        if (cleaned.matches("[A-Za-z0-9-]+")) return cleaned;
        return null;
    }

    private boolean containsAny(String haystack, String... needles) {
        for (String n : needles) {
            if (haystack.contains(n)) return true;
        }
        return false;
    }

    private String normalizeKey(String s) {
        return s == null ? "" : s.toLowerCase(Locale.ROOT).replaceAll("[^a-z0-9]", "");
    }

    private String firstNonBlank(String... values) {
        for (String v : values) {
            if (v != null && !v.isBlank()) return v.trim();
        }
        return "";
    }

    private String trimSnippet(String s, int max) {
        if (s == null) return "";
        String t = s.trim();
        return t.length() > max ? t.substring(0, max - 1) + "…" : t;
    }

    public static class RepoInfo {
        public String name;
        public String htmlUrl;
        public String description = "";
        public String readme = "";
        public String language = "";
        public int stars = 2;
        public int forks = 1;
    }

    private static class CvAnalysis {
        String summary = "";
        List<CvProject> projects = new ArrayList<>();
        List<String> awards = new ArrayList<>();
        List<String> skills = new ArrayList<>();
    }

    private static class CvProject {
        String title = "";
        String details = "";
        String contribution;
        String paperUrl;
        boolean isResearch;
        RoomType roomType = RoomType.SERVER_ROOM;
        List<String> tools = new ArrayList<>();
        List<String> highlights = new ArrayList<>();
    }

    private static class DistrictMatch {
        CityDistrict district;
        String suggestedRole;
        String summaryBio;
        String reason;
    }
}
