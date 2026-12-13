package com.devcity.controller;

import com.devcity.domain.builder.ProjectDossierBuilder;
import com.devcity.domain.composite.HomeComposite;
import com.devcity.domain.memento.ApartmentMemento;
import com.devcity.domain.model.*;
import com.devcity.service.DeveloperHomeService;
import com.devcity.service.ProfileOnboardingService;
import com.devcity.service.ResidentPersistenceService;
import com.devcity.service.WorldStateService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.nio.charset.StandardCharsets;
import java.util.*;

@RestController
@RequestMapping("/api")
@CrossOrigin(origins = "*")
public class WorldApiController {
    private final WorldStateService worldStateService;
    private final DeveloperHomeService developerHomeService;
    private final ProfileOnboardingService onboardingService;
    private final ResidentPersistenceService persistenceService;

    public WorldApiController(WorldStateService worldStateService,
                              DeveloperHomeService developerHomeService,
                              ProfileOnboardingService onboardingService,
                              ResidentPersistenceService persistenceService) {
        this.worldStateService = worldStateService;
        this.developerHomeService = developerHomeService;
        this.onboardingService = onboardingService;
        this.persistenceService = persistenceService;
    }

    @GetMapping("/world/snapshot")
    public ResponseEntity<Map<String, Object>> getWorldSnapshot() {
        return ResponseEntity.ok(worldStateService.getWorldSnapshot());
    }

    @GetMapping("/neighborhoods")
    public ResponseEntity<List<Map<String, Object>>> getNeighborhoods() {
        return ResponseEntity.ok(worldStateService.getAllNeighborhoods());
    }

    @GetMapping("/neighborhoods/{districtId}")
    public ResponseEntity<Map<String, Object>> getNeighborhoodDetail(@PathVariable String districtId) {
        return ResponseEntity.ok(worldStateService.getNeighborhoodDetail(districtId));
    }

    @PostMapping("/world/chat")
    public ResponseEntity<Map<String, Object>> sendChat(@RequestBody Map<String, String> req) {
        String author = req.getOrDefault("author", "Visitor");
        String message = req.getOrDefault("message", "Hello DevCity!");
        worldStateService.addMessage(author, message);
        return ResponseEntity.ok(Map.of("status", "sent", "chat", worldStateService.getChatHistory()));
    }

    @GetMapping("/developers")
    public ResponseEntity<List<Developer>> getAllDevelopers() {
        return ResponseEntity.ok(developerHomeService.getAllDevelopers());
    }

    @GetMapping("/developers/{id}")
    public ResponseEntity<Developer> getDeveloper(@PathVariable String id) {
        Developer dev = developerHomeService.getDeveloper(id);
        if (dev == null) return ResponseEntity.notFound().build();
        return ResponseEntity.ok(dev);
    }

    @GetMapping("/homes/{developerId}")
    public ResponseEntity<Map<String, Object>> getDeveloperHome(@PathVariable String developerId) {
        HomeComposite home = developerHomeService.getHome(developerId);
        if (home == null) return ResponseEntity.notFound().build();
        return ResponseEntity.ok(home.toVisualMetadata());
    }

    @PostMapping("/auth/parse-cv")
    public ResponseEntity<Map<String, Object>> parseCvUpload(@RequestParam("file") MultipartFile file) {
        try {
            String fileName = file.getOriginalFilename() != null ? file.getOriginalFilename() : "cv";
            String extracted;
            if (fileName.toLowerCase().endsWith(".pdf")) {
                extracted = onboardingService.extractTextFromPdf(file.getBytes());
            } else {
                extracted = new String(file.getBytes(), StandardCharsets.UTF_8);
            }
            return ResponseEntity.ok(Map.of("fileName", fileName, "text", extracted));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", "Could not read CV file: " + e.getMessage()));
        }
    }

    @PostMapping("/auth/register")
    public ResponseEntity<Map<String, Object>> registerResident(@RequestBody ProfileOnboardingService.OnboardingRequest req) {
        ProfileOnboardingService.OnboardingResult result = onboardingService.registerNewResident(req);
        persistenceService.enqueueAuditEvent("REGISTER user=" + result.developer.getId()
                + " district=" + result.recommendedDistrict.name()
                + " rooms=" + result.roomsCreated);
        try {
            persistenceService.saveDeveloperBinary(result.developer);
        } catch (Exception ignored) {
        }
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("developer", result.developer);
        body.put("home", result.home.toVisualMetadata());
        body.put("recommendedDistrict", result.recommendedDistrict.name());
        body.put("recommendedDistrictName", result.recommendedDistrict.getDisplayName());
        body.put("recommendedDistrictIcon", result.recommendedDistrict.getIcon());
        body.put("recommendationReason", result.recommendationReason);
        body.put("githubReposDetected", result.githubReposDetected);
        body.put("cvItemsDetected", result.cvItemsDetected);
        body.put("roomsCreated", result.roomsCreated);
        body.put("projectsCreated", result.projectsCreated);
        return ResponseEntity.ok(body);
    }

    @PostMapping("/auth/login")
    public ResponseEntity<Map<String, Object>> loginResident(@RequestBody Map<String, String> req) {
        String key = req.getOrDefault("username", "").trim().toLowerCase();
        for (Developer dev : developerHomeService.getAllDevelopers()) {
            if (dev.getId().equalsIgnoreCase(key)
                    || dev.getUsername().equalsIgnoreCase(key)
                    || dev.getDisplayName().equalsIgnoreCase(key)) {
                return ResponseEntity.ok(Map.of(
                        "developer", dev,
                        "district", dev.getDistrict().name(),
                        "districtName", dev.getDistrict().getDisplayName()
                ));
            }
        }
        return ResponseEntity.notFound().build();
    }

    @PostMapping("/developers/{id}/sync")
    public ResponseEntity<Map<String, Object>> syncProfile(@PathVariable String id, @RequestBody ProfileOnboardingService.OnboardingRequest req) {
        ProfileOnboardingService.OnboardingResult result = onboardingService.syncExistingProfile(id, req);
        if (result == null) return ResponseEntity.notFound().build();
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("developer", result.developer);
        body.put("home", result.home.toVisualMetadata());
        body.put("recommendationReason", result.recommendationReason);
        body.put("githubReposDetected", result.githubReposDetected);
        body.put("roomsCreated", result.roomsCreated);
        body.put("projectsCreated", result.projectsCreated);
        return ResponseEntity.ok(body);
    }

    @PutMapping("/developers/{id}/profile")
    public ResponseEntity<Developer> updateProfile(@PathVariable String id, @RequestBody Map<String, Object> req) {
        Developer updated = developerHomeService.updateDeveloperProfile(id, req);
        if (updated == null) return ResponseEntity.notFound().build();
        return ResponseEntity.ok(updated);
    }

    @PutMapping("/projects/{projectId}")
    public ResponseEntity<ProjectDossier> updateProjectFull(
            @PathVariable String projectId,
            @RequestBody Map<String, Object> req) {
        ProjectDossier updated = developerHomeService.updateFullProject(projectId, req);
        if (updated == null) return ResponseEntity.notFound().build();
        return ResponseEntity.ok(updated);
    }

    @PutMapping("/projects/{projectId}/description")
    public ResponseEntity<ProjectDossier> updateProjectDescription(
            @PathVariable String projectId,
            @RequestBody Map<String, String> req) {
        ProjectDossier updated = developerHomeService.updateProjectDescription(
                projectId,
                req.get("summary"),
                req.get("ownerContribution")
        );
        if (updated == null) return ResponseEntity.notFound().build();
        return ResponseEntity.ok(updated);
    }

    @PutMapping("/projects/{projectId}/notes")
    public ResponseEntity<ProjectDossier> updateProjectNotes(
            @PathVariable String projectId,
            @RequestBody Map<String, String> req) {
        ProjectDossier updated = developerHomeService.updateProjectNotes(
                projectId,
                req.get("ownerNotes"),
                req.get("noteSlotType")
        );
        if (updated == null) return ResponseEntity.notFound().build();
        return ResponseEntity.ok(updated);
    }

    @PostMapping("/developers/{id}/projects")
    public ResponseEntity<Developer> addProject(@PathVariable String id, @RequestBody Map<String, String> req) {
        RoomType category = RoomType.valueOf(req.getOrDefault("category", "SERVER_ROOM"));
        List<String> tools = Arrays.asList(req.getOrDefault("tools", "Java, Spring Boot").split(",\\s*"));
        String summary = req.getOrDefault("summary", "Platform generated project overview.");
        ProjectDossier dossier = new ProjectDossierBuilder()
                .id("proj-" + System.currentTimeMillis())
                .title(req.getOrDefault("title", "New Project"))
                .summary(summary)
                .readmeDetails(req.getOrDefault("readmeDetails", summary))
                .purpose(req.getOrDefault("purpose", "Built to showcase hands-on skill execution."))
                .ownerContribution(req.getOrDefault("ownerContribution", "Built end-to-end architecture and implementation."))
                .architectureNotes(req.getOrDefault("architectureNotes", "Modular architecture with clean component separation."))
                .setupGuidelines(req.getOrDefault("setupGuidelines", "1. Clone repository\n2. Install dependencies\n3. Run or explore live link"))
                .repositoryUrl(req.getOrDefault("repositoryUrl", "https://github.com"))
                .demoUrl(req.getOrDefault("demoUrl", ""))
                .paperUrl(req.getOrDefault("paperUrl", ""))
                .demoVideoUrl(req.getOrDefault("demoVideoUrl", ""))
                .ownerNotes(req.getOrDefault("ownerNotes", "Added to showcase work in DevCity."))
                .tools(tools)
                .category(category)
                .metrics(15, 3, 88)
                .build();
        Developer updated = developerHomeService.addProjectToDeveloper(id, dossier);
        if (updated == null) return ResponseEntity.notFound().build();
        return ResponseEntity.ok(updated);
    }

    @GetMapping("/homes/{developerId}/tour")
    public ResponseEntity<List<GuidedTourStep>> getGuidedTour(@PathVariable String developerId) {
        return ResponseEntity.ok(developerHomeService.generateGuidedTour(developerId));
    }

    @PostMapping("/scores/{developerId}/recalculate")
    public ResponseEntity<ScoreBreakdown> recalculateScore(@PathVariable String developerId) {
        Developer dev = developerHomeService.getDeveloper(developerId);
        if (dev == null) return ResponseEntity.notFound().build();
        return ResponseEntity.ok(developerHomeService.recalculateScore(dev));
    }

    @PostMapping("/memento/{developerId}/save")
    public ResponseEntity<ApartmentMemento> saveLayout(@PathVariable String developerId, @RequestBody Map<String, int[]> positions) {
        return ResponseEntity.ok(developerHomeService.saveApartmentLayout(developerId, positions));
    }

    @GetMapping("/memento/{developerId}/latest")
    public ResponseEntity<ApartmentMemento> getLatestLayout(@PathVariable String developerId) {
        ApartmentMemento memento = developerHomeService.getLatestApartmentLayout(developerId);
        if (memento == null) return ResponseEntity.noContent().build();
        return ResponseEntity.ok(memento);
    }
}
