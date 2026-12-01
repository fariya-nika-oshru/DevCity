package com.devcity.domain.model;

import java.util.ArrayList;
import java.util.List;

public class CommitActivity {
    private String commitHash;
    private String author;
    private String message;
    private int linesAdded;
    private int linesDeleted;
    private int filesChanged;
    private boolean isMerge;
    private boolean isBotOrGenerated;
    private String timestamp;
    private List<String> touchedFileExtensions;

    public CommitActivity() {
        this.touchedFileExtensions = new ArrayList<>();
    }

    public CommitActivity(String commitHash, String author, String message, int linesAdded, int linesDeleted,
                          int filesChanged, boolean isMerge, boolean isBotOrGenerated, String timestamp,
                          List<String> touchedFileExtensions) {
        this.commitHash = commitHash;
        this.author = author;
        this.message = message;
        this.linesAdded = linesAdded;
        this.linesDeleted = linesDeleted;
        this.filesChanged = filesChanged;
        this.isMerge = isMerge;
        this.isBotOrGenerated = isBotOrGenerated;
        this.timestamp = timestamp;
        this.touchedFileExtensions = touchedFileExtensions != null ? touchedFileExtensions : new ArrayList<>();
    }

    public String getCommitHash() { return commitHash; }
    public void setCommitHash(String commitHash) { this.commitHash = commitHash; }

    public String getAuthor() { return author; }
    public void setAuthor(String author) { this.author = author; }

    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }

    public int getLinesAdded() { return linesAdded; }
    public void setLinesAdded(int linesAdded) { this.linesAdded = linesAdded; }

    public int getLinesDeleted() { return linesDeleted; }
    public void setLinesDeleted(int linesDeleted) { this.linesDeleted = linesDeleted; }

    public int getFilesChanged() { return filesChanged; }
    public void setFilesChanged(int filesChanged) { this.filesChanged = filesChanged; }

    public boolean isMerge() { return isMerge; }
    public void setMerge(boolean merge) { isMerge = merge; }

    public boolean isBotOrGenerated() { return isBotOrGenerated; }
    public void setBotOrGenerated(boolean botOrGenerated) { isBotOrGenerated = botOrGenerated; }

    public String getTimestamp() { return timestamp; }
    public void setTimestamp(String timestamp) { this.timestamp = timestamp; }

    public List<String> getTouchedFileExtensions() { return touchedFileExtensions; }
    public void setTouchedFileExtensions(List<String> touchedFileExtensions) { this.touchedFileExtensions = touchedFileExtensions; }
}
