package com.devcity.controller;

import com.devcity.domain.builder.ProjectDossierBuilder;
import com.devcity.domain.composite.HomeComposite;
import com.devcity.domain.memento.ApartmentMemento;
import com.devcity.domain.model.*;
import com.devcity.service.DeveloperHomeService;
import com.devcity.service.WorldStateService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Arrays;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api")
@CrossOrigin(origins = "*")
public class WorldApiController {
    private final WorldStateService worldStateService;
    private final DeveloperHomeService developerHomeService;

    public WorldApiController(WorldStateService worldStateService, DeveloperHomeService developerHomeService) {
        this.worldStateService = worldStateService;
        this.developerHomeService = developerHomeService;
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
        ProjectDossier dossier = new ProjectDossierBuilder()
                .id("proj-" + System.currentTimeMillis())
                .title(req.getOrDefault("title", "New Project"))
                .summary(req.getOrDefault("summary", "Platform generated project overview."))
                .ownerContribution(req.getOrDefault("ownerContribution", "Built end-to-end architecture and implementation."))
                .repositoryUrl(req.getOrDefault("repositoryUrl", "https://github.com"))
                .demoUrl(req.getOrDefault("demoUrl", ""))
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
