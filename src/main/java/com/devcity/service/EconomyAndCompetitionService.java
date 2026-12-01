package com.devcity.service;

import com.devcity.domain.model.*;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * Manages DevCity's social/cosmetic Coin Economy, 1v1 Duels, Community-vs-Community Battles,
 * and Community Problem Bounties.
 * Rule: Coins are strictly cosmetic & social — never pay-to-win power!
 */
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
        // Cosmetic Shop (Zero power advantage — apartment customization only)
        cosmeticShop.add(new CosmeticItem("cosmetic_arcade", "Retro Arcade Cabinet",
                "Playable 8-bit pixel cabinet inside your apartment lounge.", "cosmetic_arcade", 80, "FURNITURE"));
        cosmeticShop.add(new CosmeticItem("cosmetic_neon_bonsai", "Cyber Neon Bonsai",
                "Bioluminescent pixel bonsai tree for chill late-night coding.", "cosmetic_bonsai", 50, "FURNITURE"));
        cosmeticShop.add(new CosmeticItem("cosmetic_coffee_bar", "Espresso Pixel Bar",
                "Artisanal pixel coffee station for visiting neighbors.", "cosmetic_coffee", 40, "FURNITURE"));

        // 1v1 Duels (Stake coins, winner takes the pot!)
        duels.add(new DuelChallenge(
                "duel-1", "Shortest Path in Weighted Grid (CP)", "CP_ALGORITHM",
                "Given a 2D weighted grid with portals, compute minimum cost from (0,0) to (N-1,M-1) in O(NM log NM).",
                "kenji_cp", "Kenji Sato", null, null, 30, "OPEN", null
        ));
        duels.add(new DuelChallenge(
                "duel-2", "JWT Key Confusion Exploit (CTF)", "CTF_SECURITY",
                "Patch an RS256/HS256 algorithm confusion vulnerability in an auth middleware without breaking existing sessions.",
                "mira_ctf", "Mira Knox", null, null, 40, "OPEN", null
        ));
        duels.add(new DuelChallenge(
                "duel-3", "N+1 Query Elimination (Backend)", "SYSTEM_DESIGN",
                "Refactor a Spring Data JPA repository tree loader to execute in 2 queries instead of 101.",
                "pixelcity_team", "Team Pixel City (AOOP)", null, null, 25, "OPEN", null
        ));

        // Community vs Community Events
        communityEvents.add(new CommunityEvent(
                "event-1", "AI Street vs Web Street: 48h Builder Hackathon", "HACKATHON",
                CityDistrict.AI_STREET, CityDistrict.WEB_STREET, 1420, 1485, 100, 50, "LIVE"
        ));
        communityEvents.add(new CommunityEvent(
                "event-2", "CP Street vs Security Alley: Speed CTF & Algo Clash", "CTF",
                CityDistrict.CP_STREET, CityDistrict.SECURITY_ALLEY, 980, 960, 120, 60, "LIVE"
        ));

        // Community Bounties (Spend coins to post a problem for the community to solve)
        bounties.add(new BountyPost(
                "bounty-1", "Fix WebGL Canvas HiDPI Blurriness on 4K Displays",
                "Sprites blur when devicePixelRatio > 1. Need clean crisp-edges transform matrix fix.",
                "Frontend", "player", "Alex Rivera (You)", 45, 30, "OPEN", null
        ));
        bounties.add(new BountyPost(
                "bounty-2", "Optimize PyTorch Inference Batching Under 50ms",
                "Current ONNX export stalls on dynamic sequence lengths. Looking for padding bucket strategy.",
                "AI", "alice_ai", "Alice Vance", 60, 40, "OPEN", null
        ));
    }

    public List<CosmeticItem> getCosmeticShop() { return cosmeticShop; }
    public List<DuelChallenge> getDuels() { return duels; }
    public List<CommunityEvent> getCommunityEvents() { return communityEvents; }
    public List<BountyPost> getBounties() { return bounties; }

    public synchronized Map<String, Object> buyCosmetic(String developerId, String cosmeticId) {
        Developer dev = developerHomeService.getDeveloper(developerId);
        CosmeticItem item = cosmeticShop.stream().filter(c -> c.getId().equals(cosmeticId)).findFirst().orElse(null);
        if (dev == null || item == null) {
            return Map.of("success", false, "message", "Developer or cosmetic item not found.");
        }
        if (dev.getOwnedCosmetics().contains(cosmeticId)) {
            return Map.of("success", false, "message", "You already own " + item.getName() + "!");
        }
        if (dev.getCoins() < item.getCostCoins()) {
            return Map.of("success", false, "message", "Not enough coins! Win duels or solve bounties to earn more.");
        }
        dev.setCoins(dev.getCoins() - item.getCostCoins());
        dev.getOwnedCosmetics().add(cosmeticId);
        return Map.of("success", true, "message", "Purchased " + item.getName() + "! Added to your apartment.", "coins", dev.getCoins(), "ownedCosmetics", dev.getOwnedCosmetics());
    }

    public synchronized Map<String, Object> acceptAndResolveDuel(String duelId, String playerId, String submittedAnswer) {
        Developer player = developerHomeService.getDeveloper(playerId);
        DuelChallenge duel = duels.stream().filter(d -> d.getId().equals(duelId)).findFirst().orElse(null);
        if (player == null || duel == null) {
            return Map.of("success", false, "message", "Duel or player not found.");
        }
        if (!"OPEN".equals(duel.getStatus())) {
            return Map.of("success", false, "message", "This duel is already completed.");
        }
        if (player.getCoins() < duel.getEntryFeeCoins()) {
            return Map.of("success", false, "message", "Insufficient coins for the " + duel.getEntryFeeCoins() + " coin entry stake.");
        }
        if (submittedAnswer == null || submittedAnswer.trim().length() < 8) {
            return Map.of("success", false, "message", "Please submit a valid solution approach (at least 8 characters).");
        }

        // Player stakes entry fee; challenger already staked theirs
        player.setCoins(player.getCoins() - duel.getEntryFeeCoins());
        duel.setOpponentId(player.getId());
        duel.setOpponentName(player.getDisplayName());
        duel.setStatus("COMPLETED");
        duel.setWinnerId(player.getId());

        // Winner takes the pot + problem-solving credit!
        player.setCoins(player.getCoins() + duel.getPrizePotCoins());
        player.setProblemsSolved(player.getProblemsSolved() + 1);
        player.setReputation(player.getReputation() + 15);
        developerHomeService.recalculateScore(player);

        return Map.of(
                "success", true,
                "message", "Victory! You won the " + duel.getPrizePotCoins() + " coin pot & +15 Reputation!",
                "coins", player.getCoins(),
                "reputation", player.getReputation(),
                "duel", duel
        );
    }

    public synchronized Map<String, Object> unlockCommunityEventPerk(String eventId, String developerId, String perkName) {
        Developer dev = developerHomeService.getDeveloper(developerId);
        CommunityEvent event = communityEvents.stream().filter(e -> e.getId().equals(eventId)).findFirst().orElse(null);
        if (dev == null || event == null) {
            return Map.of("success", false, "message", "Event or developer not found.");
        }
        int cost = 35;
        if (dev.getCoins() < cost) {
            return Map.of("success", false, "message", "Need " + cost + " coins to sponsor this community event feature.");
        }
        dev.setCoins(dev.getCoins() - cost);
        event.setBoostUnlocked(true);
        if (!event.getUnlockedPerks().contains(perkName)) {
            event.getUnlockedPerks().add(perkName);
        }
        // Boost the player's district score slightly through participation
        if (event.getTeamA() == dev.getDistrict()) {
            event.setScoreA(event.getScoreA() + 50);
        } else {
            event.setScoreB(event.getScoreB() + 50);
        }
        dev.setReputation(dev.getReputation() + 10);

        return Map.of(
                "success", true,
                "message", "Unlocked '" + perkName + "' for " + event.getTitle() + " (-" + cost + " coins, +10 Rep)!",
                "coins", dev.getCoins(),
                "event", event
        );
    }

    public synchronized Map<String, Object> postBounty(String authorId, String title, String description, String domainTag, int rewardCoins) {
        Developer author = developerHomeService.getDeveloper(authorId);
        if (author == null) return Map.of("success", false, "message", "Author not found.");
        if (rewardCoins < 10) return Map.of("success", false, "message", "Minimum bounty reward is 10 coins.");
        if (author.getCoins() < rewardCoins) return Map.of("success", false, "message", "Not enough coins to fund this bounty.");

        author.setCoins(author.getCoins() - rewardCoins);
        BountyPost post = new BountyPost(
                "bounty-" + System.currentTimeMillis(),
                title, description, domainTag,
                author.getId(), author.getDisplayName(),
                rewardCoins, Math.max(15, rewardCoins / 2),
                "OPEN", null
        );
        bounties.add(0, post);
        return Map.of("success", true, "message", "Bounty posted! -" + rewardCoins + " coins escrowed.", "coins", author.getCoins(), "bounty", post);
    }

    public synchronized Map<String, Object> solveBounty(String bountyId, String solverId, String solution) {
        Developer solver = developerHomeService.getDeveloper(solverId);
        BountyPost post = bounties.stream().filter(b -> b.getId().equals(bountyId)).findFirst().orElse(null);
        if (solver == null || post == null) return Map.of("success", false, "message", "Bounty or solver not found.");
        if (!"OPEN".equals(post.getStatus())) return Map.of("success", false, "message", "Bounty already solved.");
        if (solution == null || solution.trim().length() < 8) {
            return Map.of("success", false, "message", "Provide a meaningful solution explanation.");
        }

        post.setStatus("SOLVED");
        post.setSolvedByName(solver.getDisplayName());
        solver.setCoins(solver.getCoins() + post.getCoinReward());
        solver.setReputation(solver.getReputation() + post.getReputationReward());
        solver.setProblemsSolved(solver.getProblemsSolved() + 1);
        developerHomeService.recalculateScore(solver);

        return Map.of(
                "success", true,
                "message", "Bounty solved! Earned +" + post.getCoinReward() + " coins and +" + post.getReputationReward() + " Reputation!",
                "coins", solver.getCoins(),
                "reputation", solver.getReputation(),
                "bounty", post
        );
    }
}
