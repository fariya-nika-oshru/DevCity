package com.devcity.domain.model;

/**
 * Community Bounty: Developers spend coins to post real technical problems
 * for the DevCity community to solve. Solvers earn the coin bounty + reputation.
 */
public class BountyPost {
    private String id;
    private String title;
    private String description;
    private String domainTag; // "AI", "Backend", "CTF", "CP", "Frontend"
    private String authorId;
    private String authorName;
    private int coinReward;
    private int reputationReward;
    private String status; // "OPEN", "SOLVED"
    private String solvedByName;

    public BountyPost() {}

    public BountyPost(String id, String title, String description, String domainTag,
                      String authorId, String authorName, int coinReward, int reputationReward,
                      String status, String solvedByName) {
        this.id = id;
        this.title = title;
        this.description = description;
        this.domainTag = domainTag;
        this.authorId = authorId;
        this.authorName = authorName;
        this.coinReward = coinReward;
        this.reputationReward = reputationReward;
        this.status = status;
        this.solvedByName = solvedByName;
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public String getDomainTag() { return domainTag; }
    public void setDomainTag(String domainTag) { this.domainTag = domainTag; }
    public String getAuthorId() { return authorId; }
    public void setAuthorId(String authorId) { this.authorId = authorId; }
    public String getAuthorName() { return authorName; }
    public void setAuthorName(String authorName) { this.authorName = authorName; }
    public int getCoinReward() { return coinReward; }
    public void setCoinReward(int coinReward) { this.coinReward = coinReward; }
    public int getReputationReward() { return reputationReward; }
    public void setReputationReward(int reputationReward) { this.reputationReward = reputationReward; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public String getSolvedByName() { return solvedByName; }
    public void setSolvedByName(String solvedByName) { this.solvedByName = solvedByName; }
}
