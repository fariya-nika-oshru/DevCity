package com.devcity.domain.cor;

import com.devcity.domain.model.CommitActivity;
import java.util.List;

/**
 * Filter: Rejects bot-generated or spam burst commits (e.g., auto-commit schedulers, meaningless loop commits).
 */
public class SpamCommitFilter extends AntiCheatFilter {

    @Override
    public FilterResult process(CommitActivity commit, List<String> auditLog) {
        String msg = commit.getMessage() != null ? commit.getMessage().toLowerCase() : "";
        if (commit.isBotOrGenerated() || msg.contains("autocommit") || msg.contains("dummy update") || msg.contains("keep alive")) {
            String warning = "[FILTER: SpamCommitFilter] Blocked synthetic/spam commit: " + commit.getCommitHash() + " ('" + commit.getMessage() + "')";
            auditLog.add(warning);
            return FilterResult.reject("SpamCommitFilter", warning);
        }
        return passToNext(commit, auditLog);
    }
}
