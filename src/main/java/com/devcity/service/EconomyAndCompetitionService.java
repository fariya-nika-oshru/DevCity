package com.devcity.service;

import com.devcity.domain.model.*;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.concurrent.CopyOnWriteArrayList;

@Service
public class EconomyAndCompetitionService {
    private final DeveloperHomeService developerHomeService;
    private final List<DuelChallenge> duels = new CopyOnWriteArrayList<>();
    private final List<CommunityEvent> communityEvents = new CopyOnWriteArrayList<>();
    private final List<BountyPost> bounties = new CopyOnWriteArrayList<>();
    private final List<CosmeticItem> cosmeticShop = new ArrayList<>();

    public EconomyAndCompetitionService(DeveloperHomeService developerHomeService) {
        this.developerHomeService = developerHomeService;
        seedEconomyData();
    }

    private void seedEconomyData() {
        cosmeticShop.add(new CosmeticItem("cosmetic_arcade", "Retro Arcade Cabinet",
                "Playable 8-bit pixel cabinet inside your apartment.", "cosmetic_arcade", 80, "FURNITURE"));
        cosmeticShop.add(new CosmeticItem("cosmetic_neon_bonsai", "Cyber Neon Bonsai",
                "Bioluminescent pixel bonsai tree for coding focus.", "cosmetic_bonsai", 50, "FURNITURE"));
        cosmeticShop.add(new CosmeticItem("cosmetic_coffee_bar", "Espresso Pixel Bar",
                "Artisanal pixel coffee station for visiting neighbors.", "cosmetic_coffee", 40, "FURNITURE"));

        duels.add(new DuelChallenge(
                "duel-1", "Shortest Path in Weighted Grid (CP)", "CP_ALGORITHM",
                "Compute minimum cost from (0,0) to (N-1,M-1) with portals in O(NM log NM).",
                "rohan_cp", "Rohan Das", null, null, 30, "OPEN", null
        ));
        duels.add(new DuelChallenge(
                "duel-2", "JWT Algorithm Confusion Patch (CTF)", "CTF_SECURITY",
                "Patch an RS256/HS256 key confusion flaw in auth middleware.",
                "elena_sec", "Elena Volkov", null, null, 40, "OPEN", null
        ));

        communityEvents.add(new CommunityEvent(
                "event-1", "AI / ML vs Back-end Development: 48h Architecture Clash", "HACKATHON",
                CityDistrict.AI_ML, CityDistrict.BACKEND, 1420, 1485, 100, 50, "LIVE"
        ));
        communityEvents.add(new CommunityEvent(
                "event-2", "CP Street vs Cybersecurity: Speed CTF & Algo Clash", "CTF",
                CityDistrict.COMPETITIVE_PROGRAMMING, CityDistrict.CYBERSECURITY, 980, 960, 120, 60, "LIVE"
        ));

        bounties.add(new BountyPost(
                "bounty-1", "Fix HiDPI Canvas Text Scaling on 4K Monitors",
                "Sprites blur when devicePixelRatio > 1. Need clean crisp-edges transform fix.",
                "Front-end", "lucas_design", "Lucas Vega", 45, 30, "OPEN", null
        ));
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

    public synchronized Map<String, Object> acceptAndResolveDuel(String duelId, String playerId, String submittedAnswer) {
        Developer player = developerHomeService.getDeveloper(playerId);
        DuelChallenge duel = duels.stream().filter(d -> d.getId().equals(duelId)).findFirst().orElse(null);
        if (player == null || duel == null) return Map.of("success", false, "message", "Duel or player not found.");
        if (!"OPEN".equals(duel.getStatus())) return Map.of("success", false, "message", "Duel already completed.");
        if (player.getCoins() < duel.getEntryFeeCoins()) return Map.of("success", false, "message", "Insufficient coins.");
        if (submittedAnswer == null || submittedAnswer.trim().length() < 8) return Map.of("success", false, "message", "Solution too short.");

        player.setCoins(player.getCoins() - duel.getEntryFeeCoins() + duel.getPrizePotCoins());
        duel.setOpponentId(player.getId());
        duel.setOpponentName(player.getDisplayName());
        duel.setStatus("COMPLETED");
        duel.setWinnerId(player.getId());
        player.setProblemsSolved(player.getProblemsSolved() + 1);
        player.setReputation(player.getReputation() + 15);
        developerHomeService.recalculateScore(player);

        return Map.of("success", true, "message", "Victory! Won " + duel.getPrizePotCoins() + " coins.", "duel", duel);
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
