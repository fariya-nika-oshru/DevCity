package com.devcity.domain.model;

import java.util.ArrayList;
import java.util.List;

/**
 * Represents one participating team inside a multi-team competition or hackathon.
 */
public class CompetitionTeam {
    private String id;
    private String name;
    private String districtTag;
    private int score;
    private int problemsSolved;
    private List<String> members = new ArrayList<>();

    public CompetitionTeam() {}

    public CompetitionTeam(String id, String name, String districtTag, int score, List<String> members) {
        this.id = id;
        this.name = name;
        this.districtTag = districtTag;
        this.score = score;
        if (members != null) this.members.addAll(members);
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getDistrictTag() { return districtTag; }
    public void setDistrictTag(String districtTag) { this.districtTag = districtTag; }
    public int getScore() { return score; }
    public void setScore(int score) { this.score = score; }
    public int getProblemsSolved() { return problemsSolved; }
    public void setProblemsSolved(int problemsSolved) { this.problemsSolved = problemsSolved; }
    public List<String> getMembers() { return members; }
    public void setMembers(List<String> members) { this.members = members != null ? members : new ArrayList<>(); }
}
