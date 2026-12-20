package com.devcity;

import com.devcity.domain.builder.ProjectDossierBuilder;
import com.devcity.domain.composite.HomeComposite;
import com.devcity.domain.composite.RoomComposite;
import com.devcity.domain.composite.ShelfComposite;
import com.devcity.domain.cor.AntiCheatPipeline;
import com.devcity.domain.cor.FilterResult;
import com.devcity.domain.factory.WorldEntityFactory;
import com.devcity.domain.model.*;
import com.devcity.domain.strategy.DeveloperScoringContext;
import com.devcity.service.DeveloperHomeService;
import com.devcity.service.EconomyAndCompetitionService;
import com.devcity.service.ProfileOnboardingService;
import com.devcity.service.ResidentPersistenceService;
import com.devcity.service.WorldStateService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

public class DevCityAoopPatternsTest {

    @Test
    @DisplayName("13 Neighborhoods & 5 Sample Residents populate WorldStateService")
    void testNeighborhoodsAndSampleResidents() {
        DeveloperHomeService homeService = new DeveloperHomeService();
        WorldStateService worldService = new WorldStateService(homeService);

        List<Map<String, Object>> neighborhoods = worldService.getAllNeighborhoods();
        assertEquals(13, neighborhoods.size(), "All 13 specified neighborhoods must exist");
        assertTrue(homeService.getAllDevelopers().size() >= 25, "All 13 neighborhoods should be populated with sample residents");
        assertTrue(neighborhoods.stream().allMatch(n -> ((Number) n.get("residentCount")).intValue() >= 2),
                "Every neighborhood should have at least 2 sample residents");
    }

    @Test
    @DisplayName("Multi-Shelf Rule: Room with >3 projects creates additional 3-row shelves")
    void testMultiShelfCreationAndThreeObjectsPerRow() {
        DeveloperHomeService homeService = new DeveloperHomeService();
        HomeComposite mayaHome = homeService.getHome("maya_ai");
        assertNotNull(mayaHome);

        RoomComposite lab = mayaHome.getRooms().stream()
                .filter(r -> r.getRoomType() == RoomType.LAB)
                .findFirst().orElse(null);
        assertNotNull(lab, "Dr. Maya Lin must have an ML Lab room");
        assertEquals(2, lab.getShelves().size(), "4 ML projects must create 2 shelves (3 rows + 1 row)");

        ShelfComposite firstShelf = lab.getShelves().get(0);
        assertEquals(3, firstShelf.getRows().size());

        Map<String, Object> rowMeta = firstShelf.getRows().get(0).toVisualMetadata();
        @SuppressWarnings("unchecked")
        List<Map<String, Object>> objects = (List<Map<String, Object>>) rowMeta.get("objects");
        assertEquals(3, objects.size(), "Each shelf row must have 3 clickable objects: Project Box, Demo Box, Owner's Notes");
    }

    @Test
    @DisplayName("Design Creative Room displays Visual Works (Posters & Postcards)")
    void testCreativeRoomVisualWorks() {
        DeveloperHomeService homeService = new DeveloperHomeService();
        HomeComposite lucasHome = homeService.getHome("lucas_design");
        assertNotNull(lucasHome);

        RoomComposite creative = lucasHome.getRooms().stream()
                .filter(r -> r.getRoomType() == RoomType.CREATIVE_ROOM)
                .findFirst().orElse(null);
        assertNotNull(creative, "Lucas Vega must have a Creative Design Room");
        assertFalse(creative.getVisualWorks().isEmpty(), "Creative Design Room must display posters & postcards");
    }

    @Test
    @DisplayName("Editable Project Box Description & Repurposable Owner's Notes Slot")
    void testEditableProjectBoxAndOwnerNotesSlot() {
        DeveloperHomeService homeService = new DeveloperHomeService();
        ProjectDossier updatedDesc = homeService.updateProjectDescription(
                "maya-ml-1",
                "Updated description by owner.",
                "Owned full TensorRT optimization."
        );
        assertNotNull(updatedDesc);
        assertEquals("Updated description by owner.", updatedDesc.getSummary());

        ProjectDossier updatedNotes = homeService.updateProjectNotes(
                "maya-ml-1",
                "Latency dropped from 32ms to 14ms.",
                "BENCHMARKS"
        );
        assertEquals("BENCHMARKS", updatedNotes.getNoteSlotType());
        assertEquals("Latency dropped from 32ms to 14ms.", updatedNotes.getOwnerNotes());
    }

    @Test
    @DisplayName("Anti-Cheat Chain & Scoring Strategy still pass cleanly")
    void testAntiCheatAndScoring() {
        AntiCheatPipeline pipeline = new AntiCheatPipeline();
        List<String> logs = new ArrayList<>();
        List<FilterResult> results = pipeline.evaluateActivities(Arrays.asList(
                new CommitActivity("c1", "maya", "Real feature", 120, 10, 3, false, false, "2026-12-10T10:00:00Z", List.of(".py")),
                new CommitActivity("c2", "bot", "autocommit", 5, 0, 1, false, true, "2026-12-10T11:00:00Z", List.of(".txt"))
        ), logs);
        assertTrue(results.get(0).isPassed());
        assertFalse(results.get(1).isPassed());

        Developer dev = new Developer("t", "t", "T", "B", "a", "R", DeveloperLevel.HOUSE, CityDistrict.AI_ML, ApartmentPrivacy.PUBLIC, "Addr", 0, 0, "Hi", 10, 10, 10, 10);
        ScoreBreakdown sb = new DeveloperScoringContext().evaluate(dev, List.of(
                new ProjectDossierBuilder().id("p1").title("P1").category(RoomType.LAB).metrics(10, 2, 88).build()
        ), logs);
        assertTrue(sb.getCompositeScore() > 30.0);
        assertEquals(DeveloperLevel.STUDIO, sb.getCalculatedLevel());
    }

    @Test
    @DisplayName("Dynamic Skill-Shaped Rooms (2 to 7 Rooms) & Fariya CV+GitHub Showcase")
    void testVariedRoomCountsAndFariyaShowcase() {
        DeveloperHomeService homeService = new DeveloperHomeService();

        HomeComposite fariyaHome = homeService.getHome("fariya_oshru");
        assertNotNull(fariyaHome);
        assertEquals(7, fariyaHome.getRooms().size(), "Fariya Nika Oshru must dynamically own 7 skill-shaped rooms (> 4)");

        HomeComposite rohanHome = homeService.getHome("rohan_cp");
        assertEquals(2, rohanHome.getRooms().size(), "Rohan Das owns 2 skill rooms (< 4)");

        HomeComposite nadiaHome = homeService.getHome("nadia_backend");
        assertEquals(5, nadiaHome.getRooms().size(), "Nadia Karim owns 5 skill rooms (> 4)");

        ProjectDossier updated = homeService.updateFullProject("fariya-ml-1", Map.of(
                "demoUrl", "https://homelander-ai.demo.dev",
                "demoVideoUrl", "https://www.youtube.com/watch?v=dQw4w9WgXcQ",
                "readmeDetails", "Customized README details for HomelanderAI."
        ));
        assertNotNull(updated);
        assertEquals("https://homelander-ai.demo.dev", updated.getDemoUrl());
        assertEquals("Customized README details for HomelanderAI.", updated.getReadmeDetails());
    }

    @Test
    @DisplayName("Auto-Onboarding Service Categorizes CV Projects & Recommends Best Neighborhood")
    void testCvAndGithubOnboardingRecommendation() {
        DeveloperHomeService homeService = new DeveloperHomeService();
        ProfileOnboardingService onboarding = new ProfileOnboardingService(homeService);

        ProfileOnboardingService.OnboardingRequest req = new ProfileOnboardingService.OnboardingRequest();
        req.displayName = "Test Researcher";
        req.username = "test_researcher_cv";
        req.skillsCsv = "Python, PyTorch, RAG, React, ESP32";
        req.cvText = "RESEARCH & ACADEMIC PROJECTS\n"
                + "Maternal RAG Hallucination Checker\n"
                + "• Built claim verification for RAG healthcare outputs\n"
                + "TECHNICAL PROJECTS\n"
                + "Campus Portal Website\n"
                + "• Idea: Interactive React web dashboard\n"
                + "Smart Irrigation Node\n"
                + "• ESP32 microcontroller sensor array\n";

        ProfileOnboardingService.OnboardingResult result = onboarding.registerNewResident(req);
        assertNotNull(result.developer);
        assertEquals(CityDistrict.AI_ML, result.recommendedDistrict);
        assertTrue(result.roomsCreated >= 3, "CV projects across AI/ML, Web, Hardware must auto-create >= 3 distinct rooms");
    }

    @Test
    @DisplayName("Competition Spots, Logic Duel Verification, Cheering & Hackathon Team Joining")
    void testCompetitionArenasAndLogicVerification() {
        DeveloperHomeService homeService = new DeveloperHomeService();
        ResidentPersistenceService persistence = new ResidentPersistenceService();
        EconomyAndCompetitionService arenaService = new EconomyAndCompetitionService(homeService, persistence);

        // 4 arena spots placed between neighborhoods
        assertEquals(4, arenaService.getArenaSpots().size());

        // Cheer boosts crowd counter
        Map<String, Object> cheerRes = arenaService.cheerDuel("duel-1", "CHALLENGER");
        assertTrue((Boolean) cheerRes.get("success"));

        // Invalid short logic fails verification
        Map<String, Object> badSolve = arenaService.acceptAndResolveDuel("duel-1", "maya_ai", "idk");
        assertFalse((Boolean) badSolve.get("success"));

        // Valid Dijkstra / priority queue logic wins the duel pot
        int beforeCoins = homeService.getDeveloper("maya_ai").getCoins();
        Map<String, Object> goodSolve = arenaService.acceptAndResolveDuel(
                "duel-1",
                "maya_ai",
                "Use Dijkstra shortest path with a min-heap priority queue tracking dist[r][c] and portal edges."
        );
        assertTrue((Boolean) goodSolve.get("success"));
        assertTrue(homeService.getDeveloper("maya_ai").getCoins() > beforeCoins);

        // Join Hackathon Team A as Rohan (not yet on Team A) & submit sprint
        Map<String, Object> joinRes = arenaService.joinEventTeam("event-1", "rohan_cp", "A");
        assertTrue((Boolean) joinRes.get("success"));
        assertFalse((Boolean) arenaService.joinEventTeam("event-1", "rohan_cp", "A").get("success"),
                "Cannot double-join the same team");
        Map<String, Object> sprintRes = arenaService.submitEventSprint("event-1", "rohan_cp", "A", "Built explainable RAG risk dashboard in Next.js");
        assertTrue((Boolean) sprintRes.get("success"));

        // Multi-team support: add a 4th team to event-demo + participate in problem-based contest
        Map<String, Object> addTeam = arenaService.addTeamToEvent("event-demo", "rohan_cp", "Algo Strikers", "CP");
        assertTrue((Boolean) addTeam.get("success"));
        assertFalse((Boolean) arenaService.addTeamToEvent("event-demo", "rohan_cp", "Algo Strikers", "CP").get("success"),
                "Duplicate team name must be rejected");

        // Wrong answer rejected, right answer accepted once, second solve rejected
        assertFalse((Boolean) arenaService.solveCompetitionProblem("event-demo", "prob-demo-1", "rohan_cp", "99", "wrong").get("success"));
        assertTrue((Boolean) arenaService.solveCompetitionProblem("event-demo", "prob-demo-1", "rohan_cp", "[0, 1]", "Hash map O(N) complement lookup").get("success"));
        assertFalse((Boolean) arenaService.solveCompetitionProblem("event-demo", "prob-demo-1", "rohan_cp", "0,1", "repeat").get("success"),
                "Same user cannot farm points twice for the same problem");
    }
}
