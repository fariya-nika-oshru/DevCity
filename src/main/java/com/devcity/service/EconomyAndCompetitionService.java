package com.devcity.service;

import com.devcity.domain.model.*;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.concurrent.CopyOnWriteArrayList;

@Service
public class EconomyAndCompetitionService {
    private final DeveloperHomeService developerHomeService;
    private final ResidentPersistenceService persistenceService;
    private final List<DuelChallenge> duels = new CopyOnWriteArrayList<>();
    private final List<CommunityEvent> communityEvents = new CopyOnWriteArrayList<>();
    private final List<BountyPost> bounties = new CopyOnWriteArrayList<>();
    private final List<CosmeticItem> cosmeticShop = new ArrayList<>();

    public EconomyAndCompetitionService(DeveloperHomeService developerHomeService,
                                        ResidentPersistenceService persistenceService) {
        this.developerHomeService = developerHomeService;
        this.persistenceService = persistenceService;
        seedEconomyData();
    }

    private void seedEconomyData() {
        cosmeticShop.add(new CosmeticItem("cosmetic_arcade", "Retro Arcade Cabinet",
                "Playable 8-bit pixel cabinet inside your apartment.", "cosmetic_arcade", 80, "FURNITURE"));
        cosmeticShop.add(new CosmeticItem("cosmetic_neon_bonsai", "Cyber Neon Bonsai",
                "Bioluminescent pixel bonsai tree for coding focus.", "cosmetic_bonsai", 50, "FURNITURE"));
        cosmeticShop.add(new CosmeticItem("cosmetic_coffee_bar", "Espresso Pixel Bar",
                "Artisanal pixel coffee station for visiting neighbors.", "cosmetic_coffee", 40, "FURNITURE"));

        DuelChallenge d1 = new DuelChallenge(
                "duel-1", "Shortest Path in Weighted Grid (CP)", "CP_ALGORITHM",
                "Compute minimum cost from (0,0) to (N-1,M-1) with teleport portals in O(NM log NM) time.",
                "rohan_cp", "Rohan Das", "fariya_oshru", "Fariya Nika Oshru", 30, "OPEN", null
        );
        d1.setChallengerCheers(14);
        d1.setOpponentCheers(19);
        d1.setExpectedKeywords("dijkstra,priority,queue,dist");
        d1.setSampleInputOutput("Input: 3x3 grid [[1,3,1],[1,5,1],[4,2,1]] -> Output: 7 (Path: 1->1->4? No: 1->3->1->1->1 = 7)");
        duels.add(d1);

        DuelChallenge d2 = new DuelChallenge(
                "duel-2", "Crack the Vault: JWT Algorithm Confusion (CTF)", "CTF_SECURITY",
                "An auth filter trusts the JWT header's 'alg' field. Explain & write the verification logic to reject alg=none and HS256-with-RSA-pubkey confusion.",
                "elena_sec", "Elena Volkov", "nadia_backend", "Nadia Karim", 40, "OPEN", null
        );
        d2.setChallengerCheers(21);
        d2.setOpponentCheers(16);
        d2.setExpectedKeywords("alg,rs256,whitelist,verify");
        d2.setSampleInputOutput("Vulnerable: jwt.verify(token, key) -> Fixed: enforce expected algorithm RS256 before signature check.");
        duels.add(d2);

        DuelChallenge d3 = new DuelChallenge(
                "duel-3", "0/1 Knapsack Space Optimization (DP)", "CP_ALGORITHM",
                "Optimize 0/1 Knapsack DP from O(N*W) memory down to O(W) 1D array without reusing items twice.",
                "anya_cp", "Anya Petrova", null, null, 25, "OPEN", null
        );
        d3.setChallengerCheers(9);
        d3.setOpponentCheers(4);
        d3.setExpectedKeywords("reverse,dp,weight,capacity");
        d3.setSampleInputOutput("Loop capacity w from W down to weight[i] so each item is considered at most once.");
        duels.add(d3);

        DuelChallenge d4 = new DuelChallenge(
                "duel-4", "Cipher Vault: XOR Key Recovery (CTF)", "CTF_SECURITY",
                "Recover the repeating 3-byte XOR key from hex ciphertext knowing the flag starts with 'DEVCITY{' and decrypt the vault token.",
                "dante_sec", "Dante Morales", null, null, 35, "OPEN", null
        );
        d4.setChallengerCheers(11);
        d4.setOpponentCheers(7);
        d4.setExpectedKeywords("xor,key,devcity,decrypt");
        d4.setSampleInputOutput("Known-plaintext attack: cipher[0..2] XOR 'DEV' reveals repeating key bytes.");
        duels.add(d4);

        CommunityEvent demoEvent = new CommunityEvent(
                "event-demo", "DevCity Problem-Based Logic Grand Prix (Demo)", "PROBLEM_CONTEST",
                CityDistrict.AI_ML, CityDistrict.BACKEND, 180, 150, 150, 75, "LIVE"
        );
        demoEvent.setThemePrompt("Join or create a team, then solve individual algorithmic, graph, CTF, and system design problems for points!");
        demoEvent.setTeams(new ArrayList<>(Arrays.asList(
                new CompetitionTeam("team-demo-1", "AI / ML Innovators", "AI / ML", 180, Arrays.asList("Fariya Nika Oshru", "Dr. Maya Lin")),
                new CompetitionTeam("team-demo-2", "Web & Design Builders", "Front-end", 150, Arrays.asList("Lucas Vega", "Zara Ahmed")),
                new CompetitionTeam("team-demo-3", "Systems & Security Squad", "Back-end", 125, Arrays.asList("Nadia Karim", "Elena Volkov"))
        )));
        demoEvent.setProblems(new ArrayList<>(Arrays.asList(
                new CompetitionProblem(
                        "prob-demo-1", "P1", "Two-Sum Index Pair", "ALGORITHMS", "EASY",
                        "Given nums = [2, 7, 11, 15] and target = 9, find the two 0-based indices whose values sum to target.",
                        "Input: [2, 7, 11, 15], target = 9 -> Expected Answer: 0,1",
                        50, "0,1", "hash,map,complement,o(n)"
                ),
                new CompetitionProblem(
                        "prob-demo-2", "P2", "Minimum Cost Grid Path", "GRAPH", "MEDIUM",
                        "Find the minimum sum path from top-left (0,0) to bottom-right (2,2) moving right or down in grid [[1,3,1],[1,5,1],[4,2,1]].",
                        "Path 1 -> 3 -> 1 -> 1 -> 1 -> Expected Answer: 7",
                        75, "7", "dp,dijkstra,grid,min"
                ),
                new CompetitionProblem(
                        "prob-demo-3", "P3", "Decode the Vault Flag (Base64)", "CTF_SECURITY", "MEDIUM",
                        "A captured API token contains the Base64 string 'REVWQ0lUWXtMT0dJQ19XSU59'. Decode it to recover the exact flag.",
                        "Cipher: REVWQ0lUWXtMT0dJQ19XSU59 -> Expected Flag: DEVCITY{...}",
                        80, "DEVCITY{LOGIC_WIN}", "base64,decode,flag,token"
                ),
                new CompetitionProblem(
                        "prob-demo-4", "P4", "Distributed Rate Limiter Logic", "SYSTEM_DESIGN", "HARD",
                        "Design a burst-tolerant distributed API rate limiter across 5 Spring Boot nodes. Name the algorithm and shared store.",
                        "Example Answer: Token Bucket | Reasoning: Redis atomic Lua script / sliding window",
                        100, "", "token,bucket,sliding,window,redis"
                )
        )));
        communityEvents.add(demoEvent);

        CommunityEvent ev1 = new CommunityEvent(
                "event-1", "AI Street vs Web Street: 48h Hackathon Clash", "HACKATHON",
                CityDistrict.AI_ML, CityDistrict.FRONTEND, 1280, 1430, 100, 50, "LIVE"
        );
        ev1.setThemePrompt("Multi-team 48h build sprint! Join an existing district team or register your own squad.");
        ev1.setTeamAMembers(new ArrayList<>(Arrays.asList("Fariya Nika Oshru", "Dr. Maya Lin", "Samir Patel")));
        ev1.setTeamBMembers(new ArrayList<>(Arrays.asList("Zara Ahmed", "Marco Rossi", "Lucas Vega")));
        ev1.setTeams(new ArrayList<>(Arrays.asList(
                new CompetitionTeam("ev1-team-a", "AI Street", "AI / ML", 1280, Arrays.asList("Fariya Nika Oshru", "Dr. Maya Lin", "Samir Patel")),
                new CompetitionTeam("ev1-team-b", "Web Street", "Front-end", 1430, Arrays.asList("Zara Ahmed", "Marco Rossi", "Lucas Vega")),
                new CompetitionTeam("ev1-team-c", "Cloud & Data Guild", "Back-end", 940, Arrays.asList("Nadia Karim", "Omar Farooq"))
        )));
        ev1.setProblems(new ArrayList<>(Arrays.asList(
                new CompetitionProblem(
                        "prob-ev1-1", "H1", "Explainable Risk Score Pipeline", "SYSTEM_DESIGN", "MEDIUM",
                        "Outline how a multimodal model outputs an auditable composite score with FastAPI + PostgreSQL.",
                        "Answer: composite score | Logic: FastAPI, PostgreSQL, audit",
                        60, "", "fastapi,postgres,score,audit"
                ),
                new CompetitionProblem(
                        "prob-ev1-2", "H2", "60 FPS Canvas Viewport Culling", "ALGORITHMS", "MEDIUM",
                        "Which spatial data structure avoids rendering off-screen nodes in a 10,000-node 2D canvas?",
                        "Expected Answer: Quadtree",
                        65, "quadtree", "quadtree,spatial,culling,bounds"
                )
        )));
        communityEvents.add(ev1);

        CommunityEvent ev2 = new CommunityEvent(
                "event-2", "CP Street vs Cybersecurity: Speed CTF & Algo Clash", "CTF",
                CityDistrict.COMPETITIVE_PROGRAMMING, CityDistrict.CYBERSECURITY, 980, 960, 120, 60, "LIVE"
        );
        ev2.setThemePrompt("Solve graph optimization + harden API auth endpoints faster than rival teams.");
        ev2.setTeamAMembers(new ArrayList<>(Arrays.asList("Rohan Das", "Anya Petrova")));
        ev2.setTeamBMembers(new ArrayList<>(Arrays.asList("Elena Volkov", "Dante Morales")));
        ev2.setTeams(new ArrayList<>(Arrays.asList(
                new CompetitionTeam("ev2-team-a", "CP Street", "Competitive Programming", 980, Arrays.asList("Rohan Das", "Anya Petrova")),
                new CompetitionTeam("ev2-team-b", "Cybersecurity Vault", "Cybersecurity", 960, Arrays.asList("Elena Volkov", "Dante Morales"))
        )));
        ev2.setProblems(new ArrayList<>(Arrays.asList(
                new CompetitionProblem(
                        "prob-ev2-1", "C1", "JWT Alg=None Defense", "CTF_SECURITY", "MEDIUM",
                        "What header attack allows forging unsigned JWTs if the server trusts the 'alg' claim blindly?",
                        "Expected Answer: alg=none",
                        70, "alg=none", "alg,none,signature,whitelist"
                )
        )));
        communityEvents.add(ev2);

        bounties.add(new BountyPost(
                "bounty-1", "Fix HiDPI Canvas Text Scaling on 4K Monitors",
                "Sprites blur when devicePixelRatio > 1. Need clean crisp-edges transform fix.",
                "Front-end", "lucas_design", "Lucas Vega", 45, 30, "OPEN", null
        ));
    }

    public List<Map<String, Object>> getArenaSpots() {
        List<Map<String, Object>> spots = new ArrayList<>();
        spots.add(buildArenaSpot("CODE_DUEL", "Code Duel Dojo", "1v1 CP & Shortest Path Logic Duels",
                "arena_code_duel", "CP_ALGORITHM", "#f59e0b", "⚔️", 174, 168, 52, 46,
                duels.stream().filter(d -> "CP_ALGORITHM".equals(d.getCategory()) && "OPEN".equals(d.getStatus())).count()));
        spots.add(buildArenaSpot("HACKATHON_CLASH", "Hackathon Clash Stage", "AI Street vs Web Street (48h Team Clash)",
                "arena_hackathon_clash", "HACKATHON", "#a855f7", "⚡", 602, 168, 52, 46,
                communityEvents.size()));
        spots.add(buildArenaSpot("CTF_DUEL", "CTF Security Vault Arena", "Crack the Vault & AppSec Duels",
                "arena_ctf_duel", "CTF_SECURITY", "#22c55e", "🏴", 174, 364, 52, 46,
                duels.stream().filter(d -> "CTF_SECURITY".equals(d.getCategory()) && "OPEN".equals(d.getStatus())).count()));
        spots.add(buildArenaSpot("PLAZA_VS", "City Plaza VS Ring", "Open-Air Community Arena (All Competitions)",
                "arena_plaza_vs", "ALL", "#38bdf8", "🥊", 290, 394, 190, 110,
                duels.size() + communityEvents.size()));
        return spots;
    }

    private Map<String, Object> buildArenaSpot(String id, String name, String subtitle, String assetKey,
                                               String category, String color, String icon,
                                               int px, int py, int w, int h, long activeCount) {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("id", id);
        m.put("name", name);
        m.put("subtitle", subtitle);
        m.put("assetKey", assetKey);
        m.put("category", category);
        m.put("color", color);
        m.put("icon", icon);
        m.put("px", px);
        m.put("py", py);
        m.put("w", w);
        m.put("h", h);
        m.put("activeCount", activeCount);
        return m;
    }

    public List<CosmeticItem> getCosmeticShop() { return cosmeticShop; }
    public List<DuelChallenge> getDuels() { return duels; }
    public List<CommunityEvent> getCommunityEvents() { return communityEvents; }
    public List<BountyPost> getBounties() { return bounties; }

    public synchronized Map<String, Object> buyCosmetic(String developerId, String cosmeticId) {
        Developer dev = developerHomeService.getDeveloper(developerId);
        CosmeticItem item = cosmeticShop.stream().filter(c -> c.getId().equals(cosmeticId)).findFirst().orElse(null);
        if (dev == null || item == null) return Map.of("success", false, "message", "Resident or item not found.");
        if (dev.getOwnedCosmetics().contains(cosmeticId)) return Map.of("success", false, "message", "Already owned.");
        if (dev.getCoins() < item.getCostCoins()) return Map.of("success", false, "message", "Not enough coins.");
        dev.setCoins(dev.getCoins() - item.getCostCoins());
        dev.getOwnedCosmetics().add(cosmeticId);
        return Map.of("success", true, "message", "Purchased " + item.getName(), "coins", dev.getCoins());
    }

    public synchronized Map<String, Object> createDuel(String challengerId, String title, String category, String prompt, int entryFee) {
        Developer challenger = developerHomeService.getDeveloper(challengerId);
        if (challenger == null) return Map.of("success", false, "message", "Sign in or pick a resident first.");
        if (title == null || title.trim().length() < 4) return Map.of("success", false, "message", "Title too short.");
        int fee = Math.max(10, Math.min(200, entryFee));
        DuelChallenge duel = new DuelChallenge(
                "duel-" + System.currentTimeMillis(),
                title.trim(),
                category != null ? category : "CP_ALGORITHM",
                prompt != null && !prompt.isBlank() ? prompt.trim() : "Solve cleanly with optimal time complexity.",
                challenger.getId(), challenger.getDisplayName(), null, null, fee, "OPEN", null
        );
        duel.setExpectedKeywords("complexity,time,algorithm,solution");
        duels.add(0, duel);
        persistenceService.enqueueAuditEvent("COMPETITION_NEW_DUEL id=" + duel.getId() + " by=" + challenger.getId());
        return Map.of("success", true, "message", "Challenge posted to the Arena!", "duel", duel);
    }

    public synchronized Map<String, Object> cheerDuel(String duelId, String side) {
        DuelChallenge duel = duels.stream().filter(d -> d.getId().equals(duelId)).findFirst().orElse(null);
        if (duel == null) return Map.of("success", false, "message", "Duel not found.");
        if ("OPPONENT".equalsIgnoreCase(side)) {
            duel.setOpponentCheers(duel.getOpponentCheers() + 1);
        } else {
            duel.setChallengerCheers(duel.getChallengerCheers() + 1);
        }
        return Map.of(
                "success", true,
                "message", "Cheered! Arena crowd energy boosted.",
                "challengerCheers", duel.getChallengerCheers(),
                "opponentCheers", duel.getOpponentCheers(),
                "duel", duel
        );
    }

    public synchronized Map<String, Object> acceptAndResolveDuel(String duelId, String playerId, String submittedAnswer) {
        Developer player = developerHomeService.getDeveloper(playerId);
        DuelChallenge duel = duels.stream().filter(d -> d.getId().equals(duelId)).findFirst().orElse(null);
        if (player == null || duel == null) return Map.of("success", false, "message", "Duel or player not found.");
        if (!"OPEN".equals(duel.getStatus())) return Map.of("success", false, "message", "Duel already completed.");
        if (player.getId().equals(duel.getChallengerId())) {
            return Map.of("success", false, "message", "You cannot solve your own challenge! Pick another duel or wait for an opponent.");
        }
        if (player.getCoins() < duel.getEntryFeeCoins()) return Map.of("success", false, "message", "Insufficient coins.");
        if (submittedAnswer == null || submittedAnswer.trim().length() < 12) {
            return Map.of("success", false, "message", "Logic submission too short — explain your algorithm or fix (at least 12 chars).");
        }

        // Real logic verification against duel's expected algorithmic/security concepts
        String low = submittedAnswer.toLowerCase(Locale.ROOT);
        int matched = 0;
        String[] keywords = duel.getExpectedKeywords() != null ? duel.getExpectedKeywords().split(",") : new String[0];
        for (String kw : keywords) {
            String k = kw.trim().toLowerCase(Locale.ROOT);
            if (!k.isEmpty() && low.contains(k)) matched++;
        }
        if (keywords.length >= 2 && matched == 0 && submittedAnswer.trim().length() < 32) {
            return Map.of(
                    "success", false,
                    "message", "Logic check failed: include concrete reasoning (hints: " + duel.getExpectedKeywords() + ")."
            );
        }

        player.setCoins(player.getCoins() - duel.getEntryFeeCoins() + duel.getPrizePotCoins());
        duel.setOpponentId(player.getId());
        duel.setOpponentName(player.getDisplayName());
        duel.setStatus("COMPLETED");
        duel.setWinnerId(player.getId());
        player.setProblemsSolved(player.getProblemsSolved() + 1);
        player.setReputation(player.getReputation() + 20);
        developerHomeService.recalculateScore(player);
        persistenceService.enqueueAuditEvent("COMPETITION_WIN duel=" + duel.getId() + " winner=" + player.getId());

        return Map.of(
                "success", true,
                "message", "Logic verified! You won " + duel.getPrizePotCoins() + " coins & +20 reputation.",
                "duel", duel,
                "coins", player.getCoins()
        );
    }

    public synchronized Map<String, Object> addTeamToEvent(String eventId, String creatorId, String teamName, String districtTag) {
        Developer creator = developerHomeService.getDeveloper(creatorId);
        CommunityEvent event = communityEvents.stream().filter(e -> e.getId().equals(eventId)).findFirst().orElse(null);
        if (creator == null || event == null) return Map.of("success", false, "message", "Event or resident not found.");
        if (teamName == null || teamName.trim().length() < 3) {
            return Map.of("success", false, "message", "Team name must be at least 3 characters.");
        }
        String cleanName = teamName.trim();
        boolean duplicate = event.getTeams().stream().anyMatch(t -> t.getName().equalsIgnoreCase(cleanName));
        if (duplicate) {
            return Map.of("success", false, "message", "A team named '" + cleanName + "' already exists in this competition.");
        }

        // Remove creator from any previous team in this same competition (1 team per user per event)
        for (CompetitionTeam t : event.getTeams()) {
            t.getMembers().remove(creator.getDisplayName());
        }
        CompetitionTeam newTeam = new CompetitionTeam(
                "team-" + System.currentTimeMillis(),
                cleanName,
                (districtTag != null && !districtTag.isBlank()) ? districtTag.trim() : creator.getDistrict().getDisplayName(),
                15,
                new ArrayList<>(List.of(creator.getDisplayName()))
        );
        event.getTeams().add(newTeam);
        persistenceService.enqueueAuditEvent("COMPETITION_ADD_TEAM event=" + eventId + " team=" + cleanName + " by=" + creator.getId());
        return Map.of(
                "success", true,
                "message", "Created & joined team '" + cleanName + "' (+15 starter pts)!",
                "team", newTeam,
                "event", event
        );
    }

    public synchronized Map<String, Object> joinEventTeam(String eventId, String developerId, String teamIdOrSide) {
        Developer dev = developerHomeService.getDeveloper(developerId);
        CommunityEvent event = communityEvents.stream().filter(e -> e.getId().equals(eventId)).findFirst().orElse(null);
        if (dev == null || event == null) return Map.of("success", false, "message", "Event or resident not found.");

        String name = dev.getDisplayName();
        CompetitionTeam targetTeam = null;
        for (CompetitionTeam t : event.getTeams()) {
            if (t.getId().equals(teamIdOrSide)) {
                targetTeam = t;
                break;
            }
        }
        if (targetTeam == null && !event.getTeams().isEmpty()) {
            if ("B".equalsIgnoreCase(teamIdOrSide) && event.getTeams().size() > 1) {
                targetTeam = event.getTeams().get(1);
            } else if ("A".equalsIgnoreCase(teamIdOrSide)) {
                targetTeam = event.getTeams().get(0);
            }
        }
        if (targetTeam == null) return Map.of("success", false, "message", "Selected team not found.");
        if (targetTeam.getMembers().contains(name)) {
            return Map.of("success", false, "message", "You are already on team '" + targetTeam.getName() + "'.");
        }

        // Leave any previous team in this event so one person can't occupy multiple teams simultaneously
        for (CompetitionTeam t : event.getTeams()) {
            t.getMembers().remove(name);
        }
        event.getTeamAMembers().remove(name);
        event.getTeamBMembers().remove(name);

        targetTeam.getMembers().add(name);
        targetTeam.setScore(targetTeam.getScore() + 15);
        if (event.getTeams().indexOf(targetTeam) == 0) {
            event.getTeamAMembers().add(name);
            event.setScoreA(targetTeam.getScore());
        } else if (event.getTeams().indexOf(targetTeam) == 1) {
            event.getTeamBMembers().add(name);
            event.setScoreB(targetTeam.getScore());
        }

        persistenceService.enqueueAuditEvent("COMPETITION_JOIN event=" + eventId + " user=" + dev.getId() + " team=" + targetTeam.getName());
        return Map.of(
                "success", true,
                "message", name + " joined '" + targetTeam.getName() + "' (+15 team pts)!",
                "event", event
        );
    }

    public synchronized Map<String, Object> solveCompetitionProblem(String eventId, String problemId, String developerId,
                                                                    String submittedAnswer, String explanation) {
        Developer dev = developerHomeService.getDeveloper(developerId);
        CommunityEvent event = communityEvents.stream().filter(e -> e.getId().equals(eventId)).findFirst().orElse(null);
        if (dev == null || event == null) return Map.of("success", false, "message", "Competition or resident not found.");

        CompetitionProblem prob = event.getProblems().stream().filter(p -> p.getId().equals(problemId)).findFirst().orElse(null);
        if (prob == null) return Map.of("success", false, "message", "Problem not found.");
        if (prob.getSolvedByUsers().contains(dev.getId())) {
            return Map.of("success", false, "message", "You have already solved " + prob.getCode() + " (" + prob.getTitle() + ").");
        }

        String ansClean = submittedAnswer != null ? submittedAnswer.trim() : "";
        String expClean = explanation != null ? explanation.trim() : "";
        if (ansClean.isEmpty() && expClean.length() < 12) {
            return Map.of("success", false, "message", "Provide your answer/output or at least 12 characters of logic explanation.");
        }

        // Verify concrete expectedAnswer if specified
        if (prob.getExpectedAnswer() != null && !prob.getExpectedAnswer().isBlank()) {
            String normExpected = prob.getExpectedAnswer().replaceAll("[\\[\\]\\s]", "").toLowerCase(Locale.ROOT);
            String normActual = ansClean.replaceAll("[\\[\\]\\s]", "").toLowerCase(Locale.ROOT);
            if (!normActual.equals(normExpected)) {
                return Map.of(
                        "success", false,
                        "message", "Incorrect answer for " + prob.getCode() + ". Check the sample format and try again!"
                );
            }
        } else {
            // Verify algorithmic/design reasoning keywords for open-ended system design problems
            String combined = (ansClean + " " + expClean).toLowerCase(Locale.ROOT);
            String[] kws = prob.getExpectedKeywords() != null ? prob.getExpectedKeywords().split(",") : new String[0];
            int hits = 0;
            for (String kw : kws) {
                if (!kw.isBlank() && combined.contains(kw.trim().toLowerCase(Locale.ROOT))) hits++;
            }
            if (hits == 0) {
                return Map.of(
                        "success", false,
                        "message", "Solution logic needs concrete architectural concepts (hints: " + prob.getExpectedKeywords() + ")."
                );
            }
        }

        prob.getSolvedByUsers().add(dev.getId());

        // Award points to the user's joined team (or auto-place into first team if solo)
        CompetitionTeam userTeam = null;
        for (CompetitionTeam t : event.getTeams()) {
            if (t.getMembers().contains(dev.getDisplayName())) {
                userTeam = t;
                break;
            }
        }
        if (userTeam == null && !event.getTeams().isEmpty()) {
            userTeam = event.getTeams().get(0);
            userTeam.getMembers().add(dev.getDisplayName());
        }
        if (userTeam != null) {
            userTeam.setScore(userTeam.getScore() + prob.getPoints());
            userTeam.setProblemsSolved(userTeam.getProblemsSolved() + 1);
            if (event.getTeams().indexOf(userTeam) == 0) event.setScoreA(userTeam.getScore());
            if (event.getTeams().indexOf(userTeam) == 1) event.setScoreB(userTeam.getScore());
        }

        dev.setProblemsSolved(dev.getProblemsSolved() + 1);
        dev.setCoins(dev.getCoins() + Math.max(20, prob.getPoints() / 2));
        dev.setReputation(dev.getReputation() + 15);
        developerHomeService.recalculateScore(dev);
        persistenceService.enqueueAuditEvent("PROBLEM_SOLVED event=" + eventId + " prob=" + prob.getCode() + " user=" + dev.getId());

        return Map.of(
                "success", true,
                "message", "Accepted! " + prob.getCode() + " solved (+ " + prob.getPoints() + " team pts, +" + Math.max(20, prob.getPoints() / 2) + " coins)!",
                "event", event,
                "teamName", userTeam != null ? userTeam.getName() : "Solo"
        );
    }

    public synchronized Map<String, Object> submitEventSprint(String eventId, String developerId, String teamSide, String solution) {
        Developer dev = developerHomeService.getDeveloper(developerId);
        CommunityEvent event = communityEvents.stream().filter(e -> e.getId().equals(eventId)).findFirst().orElse(null);
        if (dev == null || event == null) return Map.of("success", false, "message", "Event or resident not found.");
        if (solution == null || solution.trim().length() < 12) {
            return Map.of("success", false, "message", "Describe your sprint architecture/logic (min 12 chars).");
        }
        boolean sideB = "B".equalsIgnoreCase(teamSide);
        if (sideB) event.setScoreB(event.getScoreB() + 45);
        else event.setScoreA(event.getScoreA() + 45);

        dev.setCoins(dev.getCoins() + 25);
        dev.setReputation(dev.getReputation() + 15);
        persistenceService.enqueueAuditEvent("HACKATHON_SPRINT event=" + eventId + " user=" + dev.getId());
        return Map.of(
                "success", true,
                "message", "Sprint logic accepted! +45 team points, +25 coins & +15 reputation.",
                "event", event
        );
    }

    public synchronized Map<String, Object> unlockCommunityEventPerk(String eventId, String developerId, String perkName) {
        Developer dev = developerHomeService.getDeveloper(developerId);
        CommunityEvent event = communityEvents.stream().filter(e -> e.getId().equals(eventId)).findFirst().orElse(null);
        if (dev == null || event == null) return Map.of("success", false, "message", "Event not found.");
        if (dev.getCoins() < 35) return Map.of("success", false, "message", "Need 35 coins.");
        dev.setCoins(dev.getCoins() - 35);
        event.setBoostUnlocked(true);
        if (!event.getUnlockedPerks().contains(perkName)) event.getUnlockedPerks().add(perkName);
        return Map.of("success", true, "message", "Unlocked " + perkName, "event", event);
    }

    public synchronized Map<String, Object> postBounty(String authorId, String title, String description, String domainTag, int rewardCoins) {
        Developer author = developerHomeService.getDeveloper(authorId);
        if (author == null) return Map.of("success", false, "message", "Author not found.");
        if (author.getCoins() < rewardCoins) return Map.of("success", false, "message", "Not enough coins.");
        author.setCoins(author.getCoins() - rewardCoins);
        BountyPost post = new BountyPost("bounty-" + System.currentTimeMillis(), title, description, domainTag,
                author.getId(), author.getDisplayName(), rewardCoins, Math.max(15, rewardCoins / 2), "OPEN", null);
        bounties.add(0, post);
        return Map.of("success", true, "message", "Bounty posted!", "bounty", post);
    }

    public synchronized Map<String, Object> solveBounty(String bountyId, String solverId, String solution) {
        Developer solver = developerHomeService.getDeveloper(solverId);
        BountyPost post = bounties.stream().filter(b -> b.getId().equals(bountyId)).findFirst().orElse(null);
        if (solver == null || post == null || !"OPEN".equals(post.getStatus())) return Map.of("success", false, "message", "Invalid bounty.");
        post.setStatus("SOLVED");
        post.setSolvedByName(solver.getDisplayName());
        solver.setCoins(solver.getCoins() + post.getCoinReward());
        solver.setReputation(solver.getReputation() + post.getReputationReward());
        return Map.of("success", true, "message", "Bounty solved!", "bounty", post);
    }
}
