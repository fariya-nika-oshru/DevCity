package com.devcity.service;

import com.devcity.domain.cor.AntiCheatPipeline;
import com.devcity.domain.cor.FilterResult;
import com.devcity.domain.model.CommitActivity;
import org.springframework.stereotype.Service;

import java.util.*;

@Service
public class AntiCheatService {
    private final AntiCheatPipeline pipeline = new AntiCheatPipeline();

    public Map<String, Object> runAuditSimulation() {
        List<String> auditLogs = new ArrayList<>();
        auditLogs.add("=== STARTING CHAIN-OF-RESPONSIBILITY ANTI-CHEAT VERIFICATION ===");

        List<CommitActivity> testCommits = Arrays.asList(
                // 1. Legitimate feature commit
                new CommitActivity("a1b2c3d", "alex", "Implement Composite Pattern for room hierarchy", 140, 20, 4, false, false, "2026-11-20T10:00:00Z", Arrays.asList(".java")),
                // 2. Automated spam burst
                new CommitActivity("e5f6g7h", "bot_script", "autocommit loop counter 99", 5, 0, 1, false, true, "2026-11-21T02:00:00Z", Arrays.asList(".txt")),
                // 3. Huge package lockfile / vendor code
                new CommitActivity("i9j0k1l", "alex", "Add frontend dependencies", 28500, 0, 2, false, false, "2026-11-22T14:30:00Z", Arrays.asList(".lock", ".min.js")),
                // 4. Excessive daily commit burst exceeding 1000 line cap
                new CommitActivity("m3n4o5p", "alex", "Single-day mega commit to inflate score", 2500, 50, 10, false, false, "2026-11-22T15:00:00Z", Arrays.asList(".java")),
                // 5. Genuine merged PR contribution
                new CommitActivity("q7r8s9t", "alex", "Merge pull request #12 from feature/anti-cheat-filters", 320, 15, 6, true, false, "2026-11-23T11:20:00Z", Arrays.asList(".java"))
        );

        List<FilterResult> results = pipeline.evaluateActivities(testCommits, auditLogs);
        auditLogs.add("=== ANTI-CHEAT EVALUATION COMPLETE: INTEGRITY VERIFIED ===");

        Map<String, Object> output = new HashMap<>();
        output.put("auditLogs", auditLogs);
        output.put("results", results);
        return output;
    }
}
