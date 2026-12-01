package com.devcity.service;

import com.devcity.domain.model.CityDistrict;
import com.devcity.domain.model.Developer;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class WorldStateService {
    private final DeveloperHomeService developerHomeService;
    private final Map<String, int[]> playerPositions = new ConcurrentHashMap<>();
    private final List<Map<String, Object>> simulatedVisitors = new ArrayList<>();
    private final List<Map<String, String>> communityChat = new ArrayList<>();

    public WorldStateService(DeveloperHomeService developerHomeService) {
        this.developerHomeService = developerHomeService;
        initializeSimulatedVisitors();
        initializeCommunityChat();
    }

    private void initializeSimulatedVisitors() {
        simulatedVisitors.add(createNpc("npc-1", "Recruiter_Sarah", "visiting", 28, 18, "avatar_pink", "Testing 60s Ghost Tours on Web & Security Streets!"));
        simulatedVisitors.add(createNpc("npc-2", "CP_Challenger", "visiting", 44, 18, "avatar_yellow", "Anyone up for a 30-coin 1v1 DP duel on CP Street?"));
        simulatedVisitors.add(createNpc("npc-3", "AI_Researcher_Kai", "visiting", 12, 18, "avatar_cyan", "AI Street hackathon team needs a frontend boost!"));
    }

    private Map<String, Object> createNpc(String id, String name, String state, int x, int y, String sprite, String speech) {
        Map<String, Object> npc = new HashMap<>();
        npc.put("id", id);
        npc.put("name", name);
        npc.put("state", state);
        npc.put("x", x);
        npc.put("y", y);
        npc.put("sprite", sprite);
        npc.put("speech", speech);
        return npc;
    }

    private void initializeCommunityChat() {
        addMessage("DevCity Mayor", "Welcome to DevCity! Explore AI Street, CP Street, Web Street, Security Alley & Systems Ave.");
        addMessage("Fariya (Team Pixel City)", "Tip: Knock on any neighbor's door to ask for help — mentoring earns Reputation!");
        addMessage("Mira Knox", "My Security Vault is Private, but recruiters can launch my 60s Ghost Tour at the door!");
    }

    public synchronized void addMessage(String author, String text) {
        Map<String, String> msg = new HashMap<>();
        msg.put("author", author);
        msg.put("text", text);
        msg.put("time", String.format("%tT", new Date()));
        communityChat.add(msg);
        if (communityChat.size() > 50) {
            communityChat.remove(0);
        }
    }

    public List<Map<String, String>> getChatHistory() {
        return new ArrayList<>(communityChat);
    }

    public void updatePlayerPosition(String playerId, int x, int y) {
        playerPositions.put(playerId, new int[]{x, y});
    }

    public Map<String, Object> getWorldSnapshot() {
        Map<String, Object> snapshot = new HashMap<>();
        List<Map<String, Object>> developerBuildings = new ArrayList<>();

        for (Developer dev : developerHomeService.getAllDevelopers()) {
            Map<String, Object> b = new HashMap<>();
            b.put("id", dev.getId());
            b.put("name", dev.getDisplayName());
            b.put("username", dev.getUsername());
            b.put("role", dev.getPrimaryRole());
            b.put("level", dev.getLevel().getTitle());
            b.put("district", dev.getDistrict().name());
            b.put("districtName", dev.getDistrict().getDisplayName());
            b.put("privacy", dev.getPrivacy().name());
            b.put("privacyLabel", dev.getPrivacy().getLabel());
            b.put("x", dev.getX());
            b.put("y", dev.getY());
            b.put("address", dev.getHomeAddress());
            b.put("score", dev.getScoreBreakdown() != null ? dev.getScoreBreakdown().getCompositeScore() : 75.0);
            b.put("reputation", dev.getReputation());
            b.put("coins", dev.getCoins());
            b.put("streak", dev.getCurrentStreakDays());
            b.put("avatar", dev.getAvatarSprite());
            b.put("statusMessage", dev.getStatusMessage());
            b.put("buildingSprite", "building_" + dev.getLevel().name().toLowerCase());
            developerBuildings.add(b);
        }

        List<Map<String, Object>> districts = new ArrayList<>();
        for (CityDistrict d : CityDistrict.values()) {
            Map<String, Object> dm = new HashMap<>();
            dm.put("id", d.name());
            dm.put("name", d.getDisplayName());
            dm.put("description", d.getThemeDescription());
            dm.put("color", String.format("#%06X", d.getAccentColor()));
            dm.put("x", d.getAnchorX());
            dm.put("y", d.getAnchorY());
            districts.add(dm);
        }

        snapshot.put("buildings", developerBuildings);
        snapshot.put("districts", districts);
        snapshot.put("visitors", simulatedVisitors);
        snapshot.put("chat", communityChat);
        return snapshot;
    }
}
