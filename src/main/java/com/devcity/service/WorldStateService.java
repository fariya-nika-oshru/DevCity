package com.devcity.service;

import com.devcity.domain.model.CityDistrict;
import com.devcity.domain.model.Developer;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

@Service
public class WorldStateService {
    private final DeveloperHomeService developerHomeService;
    private final List<Map<String, String>> communityChat = new ArrayList<>();

    public WorldStateService(DeveloperHomeService developerHomeService) {
        this.developerHomeService = developerHomeService;
        addMessage("DevCity Guide", "Welcome! Click any neighborhood block in City View to zoom in, then enter any resident's apartment.");
        addMessage("Dr. Maya Lin", "Check out my ML Lab in AI / ML — 4 projects across 2 shelves!");
        addMessage("Lucas Vega", "Visit my Creative Design Room in UI/UX & Graphic Design to inspect posters & postcards.");
    }

    public synchronized void addMessage(String author, String text) {
        Map<String, String> msg = new HashMap<>();
        msg.put("author", author);
        msg.put("text", text);
        msg.put("time", String.format("%tT", new Date()));
        communityChat.add(msg);
        if (communityChat.size() > 50) communityChat.remove(0);
    }

    public List<Map<String, String>> getChatHistory() {
        return new ArrayList<>(communityChat);
    }

    public List<Map<String, Object>> getAllNeighborhoods() {
        List<Developer> allDevs = developerHomeService.getAllDevelopers();
        List<Map<String, Object>> list = new ArrayList<>();

        for (CityDistrict d : CityDistrict.values()) {
            List<Developer> residents = allDevs.stream()
                    .filter(dev -> dev.getDistrict() == d)
                    .collect(Collectors.toList());

            Map<String, Object> dm = new LinkedHashMap<>();
            dm.put("id", d.name());
            dm.put("name", d.getDisplayName());
            dm.put("description", d.getThemeDescription());
            dm.put("icon", d.getIcon());
            dm.put("color", String.format("#%06X", d.getAccentColor()));
            dm.put("blockCol", d.getBlockCol());
            dm.put("blockRow", d.getBlockRow());
            dm.put("residentCount", residents.size());
            dm.put("residents", residents.stream().map(this::toBuildingSummary).collect(Collectors.toList()));
            list.add(dm);
        }
        return list;
    }

    public Map<String, Object> getNeighborhoodDetail(String districtId) {
        CityDistrict district = CityDistrict.valueOf(districtId);
        List<Developer> residents = developerHomeService.getAllDevelopers().stream()
                .filter(dev -> dev.getDistrict() == district)
                .collect(Collectors.toList());

        Map<String, Object> dm = new LinkedHashMap<>();
        dm.put("id", district.name());
        dm.put("name", district.getDisplayName());
        dm.put("description", district.getThemeDescription());
        dm.put("icon", district.getIcon());
        dm.put("color", String.format("#%06X", district.getAccentColor()));
        dm.put("blockCol", district.getBlockCol());
        dm.put("blockRow", district.getBlockRow());
        dm.put("residentCount", residents.size());
        dm.put("residents", residents.stream().map(this::toBuildingSummary).collect(Collectors.toList()));
        return dm;
    }

    private Map<String, Object> toBuildingSummary(Developer dev) {
        Map<String, Object> b = new LinkedHashMap<>();
        b.put("id", dev.getId());
        b.put("name", dev.getDisplayName());
        b.put("username", dev.getUsername());
        b.put("role", dev.getPrimaryRole());
        b.put("bio", dev.getBio());
        b.put("level", dev.getLevel().getTitle());
        b.put("district", dev.getDistrict().name());
        b.put("districtName", dev.getDistrict().getDisplayName());
        b.put("privacy", dev.getPrivacy().name());
        b.put("address", dev.getHomeAddress());
        b.put("projectCount", dev.getProjects().size());
        b.put("roomCount", developerHomeService.getHome(dev.getId()).getRooms().size());
        b.put("rooms", developerHomeService.getHome(dev.getId()).getRooms().stream()
                .map(r -> r.getRoomType().getIcon() + " " + r.getName())
                .collect(Collectors.toList()));
        b.put("score", dev.getScoreBreakdown() != null ? dev.getScoreBreakdown().getCompositeScore() : 75.0);
        b.put("reputation", dev.getReputation());
        b.put("coins", dev.getCoins());
        b.put("streak", dev.getCurrentStreakDays());
        b.put("x", dev.getX());
        b.put("y", dev.getY());
        b.put("statusMessage", dev.getStatusMessage());
        b.put("githubUrl", dev.getGithubUrl());
        b.put("linkedinUrl", dev.getLinkedinUrl());
        b.put("portfolioUrl", dev.getPortfolioUrl());
        return b;
    }

    public Map<String, Object> getWorldSnapshot() {
        Map<String, Object> snapshot = new LinkedHashMap<>();
        snapshot.put("neighborhoods", getAllNeighborhoods());
        snapshot.put("residents", developerHomeService.getAllDevelopers().stream()
                .map(this::toBuildingSummary)
                .collect(Collectors.toList()));
        snapshot.put("chat", communityChat);
        return snapshot;
    }
}
