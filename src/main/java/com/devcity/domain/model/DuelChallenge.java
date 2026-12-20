package com.devcity.domain.model;

/**
 * 1v1 Competitive Duel in DevCity (Algorithm CP, Bug Hunt, CTF, or Mini-Hackathon).
 * Entry fee coins form the winner's pot (social/cosmetic stakes, never pay-to-win).
 */
public class DuelChallenge {
    private String id;
    private String title;
    private String category; // "CP_ALGORITHM", "CTF_SECURITY", "SYSTEM_DESIGN", "FRONTEND_SPRINT"
    private String prompt;
    private String challengerId;
    private String challengerName;
    private String opponentId;
    private String opponentName;
    private int entryFeeCoins;
    private int prizePotCoins;
    private String status; // "OPEN", "IN_PROGRESS", "COMPLETED"
    private String winnerId;
    private int challengerCheers;
    private int opponentCheers;
    private String expectedKeywords; // Comma-separated logic validation keywords
    private String sampleInputOutput;

    public DuelChallenge() {}

    public DuelChallenge(String id, String title, String category, String prompt,
                         String challengerId, String challengerName, String opponentId, String opponentName,
                         int entryFeeCoins, String status, String winnerId) {
        this.id = id;
        this.title = title;
        this.category = category;
        this.prompt = prompt;
        this.challengerId = challengerId;
        this.challengerName = challengerName;
        this.opponentId = opponentId;
        this.opponentName = opponentName;
        this.entryFeeCoins = entryFeeCoins;
        this.prizePotCoins = entryFeeCoins * 2;
        this.status = status;
        this.winnerId = winnerId;
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }
    public String getPrompt() { return prompt; }
    public void setPrompt(String prompt) { this.prompt = prompt; }
    public String getChallengerId() { return challengerId; }
    public void setChallengerId(String challengerId) { this.challengerId = challengerId; }
    public String getChallengerName() { return challengerName; }
    public void setChallengerName(String challengerName) { this.challengerName = challengerName; }
    public String getOpponentId() { return opponentId; }
    public void setOpponentId(String opponentId) { this.opponentId = opponentId; }
    public String getOpponentName() { return opponentName; }
    public void setOpponentName(String opponentName) { this.opponentName = opponentName; }
    public int getEntryFeeCoins() { return entryFeeCoins; }
    public void setEntryFeeCoins(int entryFeeCoins) { this.entryFeeCoins = entryFeeCoins; }
    public int getPrizePotCoins() { return prizePotCoins; }
    public void setPrizePotCoins(int prizePotCoins) { this.prizePotCoins = prizePotCoins; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public String getWinnerId() { return winnerId; }
    public void setWinnerId(String winnerId) { this.winnerId = winnerId; }
    public int getChallengerCheers() { return challengerCheers; }
    public void setChallengerCheers(int challengerCheers) { this.challengerCheers = challengerCheers; }
    public int getOpponentCheers() { return opponentCheers; }
    public void setOpponentCheers(int opponentCheers) { this.opponentCheers = opponentCheers; }
    public String getExpectedKeywords() { return expectedKeywords; }
    public void setExpectedKeywords(String expectedKeywords) { this.expectedKeywords = expectedKeywords; }
    public String getSampleInputOutput() { return sampleInputOutput; }
    public void setSampleInputOutput(String sampleInputOutput) { this.sampleInputOutput = sampleInputOutput; }
}
