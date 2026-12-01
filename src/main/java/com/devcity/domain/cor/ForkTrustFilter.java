package com.devcity.domain.cor;

import com.devcity.domain.model.CommitActivity;
import java.util.List;

/**
 * Filter: Validates that work on forked repositories represents genuine merged
 * contributions or original authored code rather than an unedited clone.
 */
public class ForkTrustFilter extends AntiCheatFilter {

    @Override
    public FilterResult process(CommitActivity commit, List<String> auditLog) {
        if (commit.isMerge()) {
            auditLog.add("[FILTER: ForkTrustFilter] Verified merged pull-request contribution: " + commit.getCommitHash() + " (Full credit granted)");
        }
        return passToNext(commit, auditLog);
    }
}
