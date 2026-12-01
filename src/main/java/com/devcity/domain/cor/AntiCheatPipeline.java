package com.devcity.domain.cor;

import com.devcity.domain.model.CommitActivity;
import java.util.ArrayList;
import java.util.List;

/**
 * Orchestrator for the Chain of Responsibility anti-cheat pipeline.
 */
public class AntiCheatPipeline {
    private final AntiCheatFilter firstFilter;

    public AntiCheatPipeline() {
        SpamCommitFilter spam = new SpamCommitFilter();
        GeneratedCodeFilter generated = new GeneratedCodeFilter();
        DailyCreditCapFilter daily = new DailyCreditCapFilter();
        ForkTrustFilter fork = new ForkTrustFilter();

        spam.setNext(generated);
        generated.setNext(daily);
        daily.setNext(fork);

        this.firstFilter = spam;
    }

    public List<FilterResult> evaluateActivities(List<CommitActivity> activities, List<String> auditLogs) {
        List<FilterResult> results = new ArrayList<>();
        if (activities == null) return results;

        for (CommitActivity act : activities) {
            FilterResult result = firstFilter.process(act, auditLogs);
            results.add(result);
        }
        return results;
    }
}
