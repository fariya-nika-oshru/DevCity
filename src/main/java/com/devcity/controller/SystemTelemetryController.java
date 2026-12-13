package com.devcity.controller;

import com.devcity.domain.model.Developer;
import com.devcity.domain.model.ProjectDossier;
import com.devcity.net.CitySyncSocketClient;
import com.devcity.net.CitySyncSocketServer;
import com.devcity.service.DeveloperHomeService;
import com.devcity.service.ResidentPersistenceService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.*;
import java.util.stream.Collectors;

/**
 * Exposes live diagnostics & operations for Collections, File I/O, Object Serialization,
 * Background Worker Threads, and TCP Socket Client-Server round-trips.
 */
@RestController
@RequestMapping("/api/system")
@CrossOrigin(origins = "*")
public class SystemTelemetryController {

    private final DeveloperHomeService developerHomeService;
    private final ResidentPersistenceService persistenceService;
    private final CitySyncSocketServer socketServer;

    public SystemTelemetryController(
            DeveloperHomeService developerHomeService,
            ResidentPersistenceService persistenceService,
            CitySyncSocketServer socketServer) {
        this.developerHomeService = developerHomeService;
        this.persistenceService = persistenceService;
        this.socketServer = socketServer;
    }

    @GetMapping("/collections")
    public ResponseEntity<Map<String, Object>> inspectCollections() {
        List<Developer> sortedNatural = persistenceService.rankDevelopersNatural(developerHomeService.getAllDevelopers());
        List<ProjectDossier> allProjects = developerHomeService.getAllDevelopers().stream()
                .flatMap(d -> d.getProjects().stream())
                .collect(Collectors.toList());
        List<ProjectDossier> topProjects = persistenceService.rankProjectsByStarsAndCoverage(allProjects);
        Set<String> uniqueSkills = persistenceService.collectAllUniqueSkills(developerHomeService.getAllDevelopers());

        Map<String, Object> resp = new LinkedHashMap<>();
        resp.put("topDevelopersNaturalComparable", sortedNatural.stream().limit(6)
                .map(d -> Map.of(
                        "id", d.getId(),
                        "name", d.getDisplayName(),
                        "score", d.getScoreBreakdown() != null ? d.getScoreBreakdown().getCompositeScore() : 0.0
                )).collect(Collectors.toList()));
        resp.put("topProjectsComparator", topProjects.stream().limit(6)
                .map(p -> Map.of("id", p.getId(), "title", p.getTitle(), "stars", p.getStars(), "coverage", p.getTestCoveragePercent()))
                .collect(Collectors.toList()));
        resp.put("uniqueSkillsTreeSetCount", uniqueSkills.size());
        resp.put("uniqueSkillsSample", uniqueSkills.stream().limit(25).collect(Collectors.toList()));
        resp.put("auditQueuePending", persistenceService.getAuditEventQueue().size());
        return ResponseEntity.ok(resp);
    }

    @PostMapping("/persist/{developerId}")
    public ResponseEntity<Map<String, Object>> persistResidentSnapshot(@PathVariable String developerId) throws Exception {
        Developer dev = developerHomeService.getDeveloper(developerId);
        if (dev == null) return ResponseEntity.notFound().build();

        var file = persistenceService.saveDeveloperBinary(dev);
        persistenceService.writeAuditLogEntry("MANUAL_BINARY_SAVE id=" + developerId + " file=" + file.getFileName());
        Developer restored = persistenceService.loadDeveloperBinary(developerId);

        return ResponseEntity.ok(Map.of(
                "savedPath", file.toAbsolutePath().toString(),
                "restoredDisplayName", restored != null ? restored.getDisplayName() : "",
                "restoredProjectCount", restored != null && restored.getProjects() != null ? restored.getProjects().size() : 0
        ));
    }

    @GetMapping("/audit-logs")
    public ResponseEntity<List<String>> readAuditLogs() throws Exception {
        return ResponseEntity.ok(persistenceService.readAuditLogEntries());
    }

    @GetMapping("/socket/status")
    public ResponseEntity<Map<String, Object>> socketStatus() {
        return ResponseEntity.ok(Map.of(
                "running", socketServer.isRunning(),
                "port", socketServer.getBoundPort(),
                "clientsSpawned", socketServer.getConnectedClientsSpawned(),
                "requestsHandled", socketServer.getRequestsHandled()
        ));
    }

    @PostMapping("/socket/send")
    public ResponseEntity<Map<String, Object>> sendSocketCommand(@RequestBody(required = false) Map<String, String> req) throws Exception {
        String cmd = (req != null && req.get("command") != null && !req.get("command").isBlank())
                ? req.get("command").trim()
                : "STATS";
        String reply = CitySyncSocketClient.sendCommand("localhost", socketServer.getBoundPort(), cmd);
        return ResponseEntity.ok(Map.of(
                "port", socketServer.getBoundPort(),
                "command", cmd,
                "response", reply
        ));
    }
}
