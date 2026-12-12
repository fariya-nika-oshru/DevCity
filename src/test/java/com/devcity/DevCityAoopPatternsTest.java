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
}
