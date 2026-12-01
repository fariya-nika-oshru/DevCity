package com.devcity;

import com.devcity.domain.builder.ProjectDossierBuilder;
import com.devcity.domain.composite.HomeComposite;
import com.devcity.domain.composite.RoomComposite;
import com.devcity.domain.cor.AntiCheatPipeline;
import com.devcity.domain.cor.FilterResult;
import com.devcity.domain.factory.WorldEntityFactory;
import com.devcity.domain.model.*;
import com.devcity.domain.strategy.DeveloperScoringContext;
import com.devcity.service.DeveloperHomeService;
import com.devcity.service.EconomyAndCompetitionService;
import com.devcity.service.MentorService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

public class DevCityAoopPatternsTest {

    @Test
    @DisplayName("Builder Pattern: Builds full ProjectDossier with source snippet, video, prototype & guidelines")
    void testProjectDossierBuilder() {
        ProjectDossier dossier = new ProjectDossierBuilder()
                .id("proj-test")
                .title("Distributed Mesh Engine")
                .summary("P2P consensus engine in Java")
                .purpose("Decentralized synchronization")
                .architectureNotes("Layered event-driven architecture")
                .demoVideoUrl("https://youtu.be/demo")
                .prototypeUrl("https://figma.com/proto")
                .guidelinesUrl("https://docs.devcity.dev")
                .sourceCodeSnippet("public void sync() {}")
                .category(RoomType.SERVER_ROOM)
                .metrics(50, 10, 90)
                .addTool("Java")
                .addPattern("Composite")
                .build();

        assertNotNull(dossier);
        assertEquals("Distributed Mesh Engine", dossier.getTitle());
        assertEquals(RoomType.SERVER_ROOM, dossier.getRoomCategory());
        assertEquals("https://youtu.be/demo", dossier.getDemoVideoUrl());
        assertEquals("public void sync() {}", dossier.getSourceCodeSnippet());
    }

    @Test
    @DisplayName("Skill-Shaped Home Strategy + Composite: Heavy ML stack builds LAB room")
    void testSkillShapedHomeComposite() {
        Developer mlDev = new Developer(
                "ml-dev", "ml_user", "ML Researcher", "Bio", "avatar_cyan",
                "ML Engineer", DeveloperLevel.APARTMENT, CityDistrict.AI_STREET,
                ApartmentPrivacy.PUBLIC, "10 AI Street", 10, 12, "Training",
                100, 50, 15, 40
        );
        mlDev.setProjects(Arrays.asList(
                new ProjectDossierBuilder().id("ml1").title("Transformer").category(RoomType.LAB).featured(true).build(),
                new ProjectDossierBuilder().id("ml2").title("VisionNet").category(RoomType.LAB).build()
        ));

        HomeComposite home = WorldEntityFactory.createDeveloperHome(mlDev);
        assertEquals("HOME", home.getComponentType());
        assertTrue(home.getRooms().stream().anyMatch(r -> r.getRoomType() == RoomType.LAB),
                "ML-heavy developer must receive an AI & ML Lab room");
    }

    @Test
    @DisplayName("Strategy Pattern: Evaluates Consistency (with Streak), Breadth, Depth, Teamwork")
    void testScoringStrategy() {
        Developer dev = new Developer(
                "dev1", "dev_user", "Tester", "Bio", "avatar_blue",
                "Engineer", DeveloperLevel.STUDIO, CityDistrict.CP_STREET,
                ApartmentPrivacy.PUBLIC, "46 CP Street", 45, 12, "Test",
                100, 20, 25, 120
        );
        List<ProjectDossier> projects = Arrays.asList(
                new ProjectDossierBuilder().id("p1").title("Backend API").category(RoomType.SERVER_ROOM).metrics(10, 2, 85).build(),
                new ProjectDossierBuilder().id("p2").title("Frontend UI").category(RoomType.STUDIO).metrics(20, 5, 80).build(),
                new ProjectDossierBuilder().id("p3").title("AI Model").category(RoomType.LAB).metrics(15, 3, 75).build(),
                new ProjectDossierBuilder().id("p4").title("CTF Vault").category(RoomType.VAULT).metrics(30, 8, 90).build()
        );

        DeveloperScoringContext context = new DeveloperScoringContext();
        ScoreBreakdown breakdown = context.evaluate(dev, projects, new ArrayList<>());

        assertNotNull(breakdown);
        assertTrue(breakdown.getCompositeScore() > 50.0);
        assertTrue(breakdown.getBreadthScore() >= 60.0);
    }

    @Test
    @DisplayName("Chain of Responsibility: Rejects spam commits and deflates lockfile vendor code")
    void testAntiCheatFilterChain() {
        AntiCheatPipeline pipeline = new AntiCheatPipeline();
        List<String> auditLogs = new ArrayList<>();

        List<CommitActivity> commits = Arrays.asList(
                new CommitActivity("c1", "user", "Normal feature implementation", 150, 10, 3, false, false, "2026-11-20T10:00:00Z", Arrays.asList(".java")),
                new CommitActivity("c2", "bot", "autocommit loop tick", 2, 0, 1, false, true, "2026-11-21T02:00:00Z", Arrays.asList(".txt")),
                new CommitActivity("c3", "user", "Add dependencies lockfile", 18000, 0, 1, false, false, "2026-11-22T12:00:00Z", Arrays.asList(".lock"))
        );

        List<FilterResult> results = pipeline.evaluateActivities(commits, auditLogs);
        assertEquals(3, results.size());
        assertTrue(results.get(0).isPassed());
        assertFalse(results.get(1).isPassed());
        assertTrue(commits.get(2).getLinesAdded() <= 300);
    }

    @Test
    @DisplayName("Economy & Mentor Services: Cosmetic coins, 1v1 duels, bounties & mentor reputation")
    void testEconomyAndMentorSystems() {
        DeveloperHomeService homeService = new DeveloperHomeService();
        EconomyAndCompetitionService economyService = new EconomyAndCompetitionService(homeService);
        MentorService mentorService = new MentorService(homeService);

        Developer player = homeService.getDeveloper("player");
        int startCoins = player.getCoins();
        int startRep = player.getReputation();

        // Buy cosmetic item
        Map<String, Object> buyRes = economyService.buyCosmetic("player", "cosmetic_neon_bonsai");
        assertTrue((Boolean) buyRes.get("success"));
        assertEquals(startCoins - 50, player.getCoins());

        // Answer neighbor knock to earn Reputation
        Map<String, Object> mentorRes = mentorService.answerHelpRequest("help-1", "player", "Run GeneratedCodeFilter before DailyCreditCapFilter!");
        assertTrue((Boolean) mentorRes.get("success"));
        assertTrue(player.getReputation() > startRep);

        // Generate 60-second Ghost Tour
        List<GuidedTourStep> tour = homeService.generateGuidedTour("mira_ctf");
        assertFalse(tour.isEmpty());
    }
}
