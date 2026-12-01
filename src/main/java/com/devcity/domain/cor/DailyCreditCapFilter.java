package com.devcity.domain.cor;

import com.devcity.domain.model.CommitActivity;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Filter: Enforces a daily credit cap so that spamming 100 commits in a single day
 * cannot game the consistency score or inflate overall rating.
 */
public class DailyCreditCapFilter extends AntiCheatFilter {
    private static final int DAILY_CAP = 1000;
    private final Map<String, Integer> dailyUsage = new HashMap<>();

    @Override
    public FilterResult process(CommitActivity commit, List<String> auditLog) {
        String dayKey = commit.getTimestamp() != null && commit.getTimestamp().length() >= 10
                ? commit.getTimestamp().substring(0, 10)
                : "default-day";

        int currentDayCredit = dailyUsage.getOrDefault(dayKey, 0);
        int incoming = commit.getLinesAdded();

        if (currentDayCredit >= DAILY_CAP) {
            String log = "[FILTER: DailyCreditCapFilter] Daily credit cap of " + DAILY_CAP + " reached for " + dayKey + ". Extra commits capped.";
            auditLog.add(log);
            commit.setLinesAdded(0);
        } else if (currentDayCredit + incoming > DAILY_CAP) {
            int allowed = DAILY_CAP - currentDayCredit;
            dailyUsage.put(dayKey, DAILY_CAP);
            String log = "[FILTER: DailyCreditCapFilter] Truncated commit lines to " + allowed + " to adhere to daily cap.";
            auditLog.add(log);
            commit.setLinesAdded(allowed);
        } else {
            dailyUsage.put(dayKey, currentDayCredit + incoming);
        }

        return passToNext(commit, auditLog);
    }
}
