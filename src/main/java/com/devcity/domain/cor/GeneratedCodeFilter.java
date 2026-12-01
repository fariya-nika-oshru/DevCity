package com.devcity.domain.cor;

import com.devcity.domain.model.CommitActivity;
import java.util.Arrays;
import java.util.List;

/**
 * Filter: Strips auto-generated code, package locks (package-lock.json, yarn.lock),
 * minified bundles, or large vendor directories from inflating lines of code.
 */
public class GeneratedCodeFilter extends AntiCheatFilter {
    private static final List<String> GENERATED_EXTENSIONS = Arrays.asList(".lock", ".min.js", ".min.css", ".map", ".bundle.js", ".jar", ".wasm");

    @Override
    public FilterResult process(CommitActivity commit, List<String> auditLog) {
        int originalLines = commit.getLinesAdded();
        boolean hasGeneratedFiles = false;

        if (commit.getTouchedFileExtensions() != null) {
            for (String ext : commit.getTouchedFileExtensions()) {
                if (GENERATED_EXTENSIONS.contains(ext.toLowerCase())) {
                    hasGeneratedFiles = true;
                    break;
                }
            }
        }

        // If a commit adds 20,000 lines at once, it is likely a generated library or vendor folder
        if (originalLines > 5000 || hasGeneratedFiles) {
            int adjustedLines = Math.min(originalLines, 300);
            String log = "[FILTER: GeneratedCodeFilter] Deflated vendor/generated file bundle from " + originalLines + " to " + adjustedLines + " lines";
            auditLog.add(log);
            commit.setLinesAdded(adjustedLines);
        }

        return passToNext(commit, auditLog);
    }
}
