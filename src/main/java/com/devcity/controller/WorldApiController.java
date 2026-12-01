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

    @PostMapping("/world/move")
    public ResponseEntity<Map<String, Object>> movePlayer(@RequestBody Map<String, Object> req) {
        String playerId = (String) req.getOrDefault("playerId", "player");
        int x = ((Number) req.getOrDefault("x", 26)).intValue();
        int y = ((Number) req.getOrDefault("y", 18)).intValue();
        worldStateService.updatePlayerPosition(playerId, x, y);
        return ResponseEntity.ok(Map.of("status", "success", "x", x, "y", y));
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

    @PostMapping("/developers/{id}/privacy")
    public ResponseEntity<Developer> updatePrivacy(@PathVariable String id, @RequestBody Map<String, String> req) {
        ApartmentPrivacy privacy = ApartmentPrivacy.valueOf(req.getOrDefault("privacy", "PUBLIC"));
        Developer updated = developerHomeService.updatePrivacy(id, privacy);
        if (updated == null) return ResponseEntity.notFound().build();
        return ResponseEntity.ok(updated);
    }

    @PostMapping("/developers/{id}/projects")
    public ResponseEntity<Developer> addProject(@PathVariable String id, @RequestBody Map<String, String> req) {
        RoomType category = RoomType.valueOf(req.getOrDefault("category", "SERVER_ROOM"));
        List<String> tools = Arrays.asList(req.getOrDefault("tools", "Java, Spring Boot").split(",\\s*"));
        ProjectDossier dossier = new ProjectDossierBuilder()
                .id("proj-" + System.currentTimeMillis())
                .title(req.getOrDefault("title", "New Portfolio Project"))
                .summary(req.getOrDefault("summary", "Interactive developer project"))
                .purpose(req.getOrDefault("purpose", "Solve real engineering challenges"))
                .architectureNotes(req.getOrDefault("architectureNotes", "Modular OOP design"))
                .repositoryUrl(req.getOrDefault("repositoryUrl", "https://github.com"))
                .demoUrl(req.getOrDefault("demoUrl", ""))
                .demoVideoUrl(req.getOrDefault("demoVideoUrl", ""))
                .prototypeUrl(req.getOrDefault("prototypeUrl", ""))
                .guidelinesUrl(req.getOrDefault("guidelinesUrl", ""))
                .sourceCodeSnippet(req.getOrDefault("sourceCodeSnippet", "// Source code preview"))
                .tools(tools)
                .category(category)
                .metrics(15, 3, 88)
                .featured(true)
                .build();
        Developer updated = developerHomeService.addProjectToDeveloper(id, dossier);
        if (updated == null) return ResponseEntity.notFound().build();
        return ResponseEntity.ok(updated);
    }

    @GetMapping("/homes/{developerId}")
    public ResponseEntity<Map<String, Object>> getDeveloperHome(@PathVariable String developerId) {
        HomeComposite home = developerHomeService.getHome(developerId);
        if (home == null) return ResponseEntity.notFound().build();
        return ResponseEntity.ok(home.toVisualMetadata());
    }

    @GetMapping("/homes/{developerId}/tour")
    public ResponseEntity<List<GuidedTourStep>> getGuidedTour(@PathVariable String developerId) {
        return ResponseEntity.ok(developerHomeService.generateGuidedTour(developerId));
    }

    @PostMapping("/scores/{developerId}/recalculate")
    public ResponseEntity<ScoreBreakdown> recalculateScore(@PathVariable String developerId) {
        Developer dev = developerHomeService.getDeveloper(developerId);
        if (dev == null) return ResponseEntity.notFound().build();
        ScoreBreakdown score = developerHomeService.recalculateScore(dev);
        return ResponseEntity.ok(score);
    }

    @PostMapping("/memento/{developerId}/save")
    public ResponseEntity<ApartmentMemento> saveLayout(@PathVariable String developerId, @RequestBody Map<String, int[]> positions) {
        ApartmentMemento memento = developerHomeService.saveApartmentLayout(developerId, positions);
        return ResponseEntity.ok(memento);
    }

    @GetMapping("/memento/{developerId}/latest")
    public ResponseEntity<ApartmentMemento> getLatestLayout(@PathVariable String developerId) {
        ApartmentMemento memento = developerHomeService.getLatestApartmentLayout(developerId);
        if (memento == null) return ResponseEntity.noContent().build();
        return ResponseEntity.ok(memento);
    }

    @GetMapping("/notifications")
    public ResponseEntity<List<String>> getNotifications() {
        return ResponseEntity.ok(developerHomeService.getNotifications());
    }
}
