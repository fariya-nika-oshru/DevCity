package com.devcity.domain.model;

/**
 * Mentor Knock System: A developer stuck on a problem knocks on a higher-tier
 * neighbor's apartment door. Helping earns Reputation (meaningful mentor trust).
 */
public class HelpRequest {
    private String id;
    private String menteeId;
    private String menteeName;
    private String mentorId;
    private String mentorName;
    private String topic;
    private String question;
    private String mentorReply;
    private int reputationEarned;
    private String status; // "KNOCKING", "ANSWERED"
    private String createdAt;

    public HelpRequest() {}

    public HelpRequest(String id, String menteeId, String menteeName, String mentorId, String mentorName,
                       String topic, String question, String mentorReply, int reputationEarned,
                       String status, String createdAt) {
        this.id = id;
        this.menteeId = menteeId;
        this.menteeName = menteeName;
        this.mentorId = mentorId;
        this.mentorName = mentorName;
        this.topic = topic;
        this.question = question;
        this.mentorReply = mentorReply;
        this.reputationEarned = reputationEarned;
        this.status = status;
        this.createdAt = createdAt;
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public String getMenteeId() { return menteeId; }
    public void setMenteeId(String menteeId) { this.menteeId = menteeId; }
    public String getMenteeName() { return menteeName; }
    public void setMenteeName(String menteeName) { this.menteeName = menteeName; }
    public String getMentorId() { return mentorId; }
    public void setMentorId(String mentorId) { this.mentorId = mentorId; }
    public String getMentorName() { return mentorName; }
    public void setMentorName(String mentorName) { this.mentorName = mentorName; }
    public String getTopic() { return topic; }
    public void setTopic(String topic) { this.topic = topic; }
    public String getQuestion() { return question; }
    public void setQuestion(String question) { this.question = question; }
    public String getMentorReply() { return mentorReply; }
    public void setMentorReply(String mentorReply) { this.mentorReply = mentorReply; }
    public int getReputationEarned() { return reputationEarned; }
    public void setReputationEarned(int reputationEarned) { this.reputationEarned = reputationEarned; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public String getCreatedAt() { return createdAt; }
    public void setCreatedAt(String createdAt) { this.createdAt = createdAt; }
}
