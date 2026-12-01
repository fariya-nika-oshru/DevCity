package com.devcity.domain.cor;

import com.devcity.domain.model.CommitActivity;
import java.util.List;

/**
 * Chain of Responsibility Pattern: Handler interface for evaluating
 * commits and rejecting spam, bots, generated files, or inflated numbers.
 */
public abstract class AntiCheatFilter {
    protected AntiCheatFilter nextFilter;

    public AntiCheatFilter setNext(AntiCheatFilter next) {
        this.nextFilter = next;
        return next;
    }

    public abstract FilterResult process(CommitActivity commit, List<String> auditLog);

    protected FilterResult passToNext(CommitActivity commit, List<String> auditLog) {
        if (nextFilter != null) {
            return nextFilter.process(commit, auditLog);
        }
        return FilterResult.accept("PipelineComplete", "Activity verified through all anti-cheat filters", commit.getLinesAdded());
    }
}
