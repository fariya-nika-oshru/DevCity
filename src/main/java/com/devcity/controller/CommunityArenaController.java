package com.devcity.controller;

import com.devcity.service.EconomyAndCompetitionService;
import com.devcity.service.MentorService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/community")
@CrossOrigin(origins = "*")
public class CommunityArenaController {
    private final EconomyAndCompetitionService economyService;
    private final MentorService mentorService;

    public CommunityArenaController(EconomyAndCompetitionService economyService, MentorService mentorService) {
        this.economyService = economyService;
        this.mentorService = mentorService;
    }

    @GetMapping("/hub")
    public ResponseEntity<Map<String, Object>> getCommunityHub() {
        return ResponseEntity.ok(Map.of(
                "arenas", economyService.getArenaSpots(),
                "cosmetics", economyService.getCosmeticShop(),
                "duels", economyService.getDuels(),
                "events", economyService.getCommunityEvents(),
                "bounties", economyService.getBounties(),
                "helpRequests", mentorService.getAllRequests()
        ));
    }

    @PostMapping("/duels")
    public ResponseEntity<Map<String, Object>> createDuel(@RequestBody Map<String, Object> req) {
        return ResponseEntity.ok(economyService.createDuel(
                (String) req.getOrDefault("challengerId", "fariya_oshru"),
                (String) req.getOrDefault("title", "Algorithm Logic Duel"),
                (String) req.getOrDefault("category", "CP_ALGORITHM"),
                (String) req.getOrDefault("prompt", ""),
                ((Number) req.getOrDefault("entryFeeCoins", 25)).intValue()
        ));
    }

    @PostMapping("/duels/{duelId}/cheer")
    public ResponseEntity<Map<String, Object>> cheerDuel(@PathVariable String duelId, @RequestBody(required = false) Map<String, String> req) {
        String side = req != null ? req.getOrDefault("side", "CHALLENGER") : "CHALLENGER";
        return ResponseEntity.ok(economyService.cheerDuel(duelId, side));
    }

    @PostMapping("/events/{eventId}/teams")
    public ResponseEntity<Map<String, Object>> addTeamToEvent(@PathVariable String eventId, @RequestBody Map<String, String> req) {
        return ResponseEntity.ok(economyService.addTeamToEvent(
                eventId,
                req.getOrDefault("creatorId", "fariya_oshru"),
                req.getOrDefault("teamName", ""),
                req.getOrDefault("districtTag", "")
        ));
    }

    @PostMapping("/events/{eventId}/join")
    public ResponseEntity<Map<String, Object>> joinEventTeam(@PathVariable String eventId, @RequestBody Map<String, String> req) {
        return ResponseEntity.ok(economyService.joinEventTeam(
                eventId,
                req.getOrDefault("developerId", "fariya_oshru"),
                req.containsKey("teamId") ? req.get("teamId") : req.getOrDefault("teamSide", "A")
        ));
    }

    @PostMapping("/events/{eventId}/problems/{problemId}/solve")
    public ResponseEntity<Map<String, Object>> solveCompetitionProblem(
            @PathVariable String eventId,
            @PathVariable String problemId,
            @RequestBody Map<String, String> req) {
        return ResponseEntity.ok(economyService.solveCompetitionProblem(
                eventId,
                problemId,
                req.getOrDefault("developerId", "fariya_oshru"),
                req.getOrDefault("answer", ""),
                req.getOrDefault("explanation", "")
        ));
    }

    @PostMapping("/events/{eventId}/sprint")
    public ResponseEntity<Map<String, Object>> submitEventSprint(@PathVariable String eventId, @RequestBody Map<String, String> req) {
        return ResponseEntity.ok(economyService.submitEventSprint(
                eventId,
                req.getOrDefault("developerId", "fariya_oshru"),
                req.getOrDefault("teamSide", "A"),
                req.getOrDefault("solution", "")
        ));
    }

    @PostMapping("/cosmetics/buy")
    public ResponseEntity<Map<String, Object>> buyCosmetic(@RequestBody Map<String, String> req) {
        return ResponseEntity.ok(economyService.buyCosmetic(
                req.getOrDefault("developerId", "player"),
                req.get("cosmeticId")
        ));
    }

    @PostMapping("/duels/{duelId}/solve")
    public ResponseEntity<Map<String, Object>> solveDuel(@PathVariable String duelId, @RequestBody Map<String, String> req) {
        return ResponseEntity.ok(economyService.acceptAndResolveDuel(
                duelId,
                req.getOrDefault("playerId", "player"),
                req.getOrDefault("solution", "")
        ));
    }

    @PostMapping("/events/{eventId}/boost")
    public ResponseEntity<Map<String, Object>> unlockEventPerk(@PathVariable String eventId, @RequestBody Map<String, String> req) {
        return ResponseEntity.ok(economyService.unlockCommunityEventPerk(
                eventId,
                req.getOrDefault("developerId", "player"),
                req.getOrDefault("perkName", "District Neon Banner & Live Test Runner")
        ));
    }

    @PostMapping("/bounties")
    public ResponseEntity<Map<String, Object>> postBounty(@RequestBody Map<String, Object> req) {
        return ResponseEntity.ok(economyService.postBounty(
                (String) req.getOrDefault("authorId", "player"),
                (String) req.getOrDefault("title", "Need help debugging"),
                (String) req.getOrDefault("description", "Details"),
                (String) req.getOrDefault("domainTag", "Backend"),
                ((Number) req.getOrDefault("rewardCoins", 25)).intValue()
        ));
    }

    @PostMapping("/bounties/{bountyId}/solve")
    public ResponseEntity<Map<String, Object>> solveBounty(@PathVariable String bountyId, @RequestBody Map<String, String> req) {
        return ResponseEntity.ok(economyService.solveBounty(
                bountyId,
                req.getOrDefault("solverId", "player"),
                req.getOrDefault("solution", "")
        ));
    }

    @PostMapping("/mentor/knock")
    public ResponseEntity<Map<String, Object>> knockOnDoor(@RequestBody Map<String, String> req) {
        return ResponseEntity.ok(mentorService.knockOnNeighborDoor(
                req.getOrDefault("menteeId", "player"),
                req.getOrDefault("mentorId", "alice_ai"),
                req.getOrDefault("topic", "Architecture Question"),
                req.getOrDefault("question", "Could you review my approach?")
        ));
    }

    @PostMapping("/mentor/{requestId}/answer")
    public ResponseEntity<Map<String, Object>> answerKnock(@PathVariable String requestId, @RequestBody Map<String, String> req) {
        return ResponseEntity.ok(mentorService.answerHelpRequest(
                requestId,
                req.getOrDefault("mentorId", "player"),
                req.getOrDefault("reply", "")
        ));
    }
}
