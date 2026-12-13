package com.devcity.domain.model;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

public class ScoreBreakdown implements Serializable {
    private static final long serialVersionUID = 1L;
    private double consistencyScore; // 0 - 100
    private double breadthScore;       // 0 - 100
    private double depthScore;         // 0 - 100
    private double teamworkScore;      // 0 - 100
    private double compositeScore;     // 0 - 100 weighted average
    private DeveloperLevel calculatedLevel;
    private String explanation;
    private List<String> antiCheatLogs;

    public ScoreBreakdown() {
        this.antiCheatLogs = new ArrayList<>();
    }

    public ScoreBreakdown(double consistencyScore, double breadthScore, double depthScore, double teamworkScore,
                          double compositeScore, DeveloperLevel calculatedLevel, String explanation, List<String> antiCheatLogs) {
        this.consistencyScore = consistencyScore;
        this.breadthScore = breadthScore;
        this.depthScore = depthScore;
        this.teamworkScore = teamworkScore;
        this.compositeScore = compositeScore;
        this.calculatedLevel = calculatedLevel;
        this.explanation = explanation;
        this.antiCheatLogs = antiCheatLogs != null ? antiCheatLogs : new ArrayList<>();
    }

    public double getConsistencyScore() { return consistencyScore; }
    public void setConsistencyScore(double consistencyScore) { this.consistencyScore = consistencyScore; }

    public double getBreadthScore() { return breadthScore; }
    public void setBreadthScore(double breadthScore) { this.breadthScore = breadthScore; }

    public double getDepthScore() { return depthScore; }
    public void setDepthScore(double depthScore) { this.depthScore = depthScore; }

    public double getTeamworkScore() { return teamworkScore; }
    public void setTeamworkScore(double teamworkScore) { this.teamworkScore = teamworkScore; }

    public double getCompositeScore() { return compositeScore; }
    public void setCompositeScore(double compositeScore) { this.compositeScore = compositeScore; }

    public DeveloperLevel getCalculatedLevel() { return calculatedLevel; }
    public void setCalculatedLevel(DeveloperLevel calculatedLevel) { this.calculatedLevel = calculatedLevel; }

    public String getExplanation() { return explanation; }
    public void setExplanation(String explanation) { this.explanation = explanation; }

    public List<String> getAntiCheatLogs() { return antiCheatLogs; }
    public void setAntiCheatLogs(List<String> antiCheatLogs) { this.antiCheatLogs = antiCheatLogs; }
}
