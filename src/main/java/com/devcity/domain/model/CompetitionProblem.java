package com.devcity.domain.model;

import java.util.ArrayList;
import java.util.List;

/**
 * Represents a solvable problem inside a problem-based competition.
 */
public class CompetitionProblem {
    private String id;
    private String code;       // e.g., "P1", "P2"
    private String title;
    private String category;   // "ALGORITHMS", "GRAPH", "CTF_SECURITY", "SYSTEM_DESIGN"
    private String difficulty; // "EASY", "MEDIUM", "HARD"
    private String statement;
    private String sampleIO;
    private int points;
    private String expectedAnswer;   // Concrete output / flag / numeric answer
    private String expectedKeywords; // Comma-separated reasoning keywords
    private List<String> solvedByUsers = new ArrayList<>();

    public CompetitionProblem() {}

    public CompetitionProblem(String id, String code, String title, String category, String difficulty,
                              String statement, String sampleIO, int points,
                              String expectedAnswer, String expectedKeywords) {
        this.id = id;
        this.code = code;
        this.title = title;
        this.category = category;
        this.difficulty = difficulty;
        this.statement = statement;
        this.sampleIO = sampleIO;
        this.points = points;
        this.expectedAnswer = expectedAnswer;
        this.expectedKeywords = expectedKeywords;
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public String getCode() { return code; }
    public void setCode(String code) { this.code = code; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }
    public String getDifficulty() { return difficulty; }
    public void setDifficulty(String difficulty) { this.difficulty = difficulty; }
    public String getStatement() { return statement; }
    public void setStatement(String statement) { this.statement = statement; }
    public String getSampleIO() { return sampleIO; }
    public void setSampleIO(String sampleIO) { this.sampleIO = sampleIO; }
    public int getPoints() { return points; }
    public void setPoints(int points) { this.points = points; }
    public String getExpectedAnswer() { return expectedAnswer; }
    public void setExpectedAnswer(String expectedAnswer) { this.expectedAnswer = expectedAnswer; }
    public String getExpectedKeywords() { return expectedKeywords; }
    public void setExpectedKeywords(String expectedKeywords) { this.expectedKeywords = expectedKeywords; }
    public List<String> getSolvedByUsers() { return solvedByUsers; }
    public void setSolvedByUsers(List<String> solvedByUsers) { this.solvedByUsers = solvedByUsers != null ? solvedByUsers : new ArrayList<>(); }
}
