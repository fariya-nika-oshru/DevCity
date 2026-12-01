package com.devcity.domain.cor;

public class FilterResult {
    private final boolean passed;
    private final String filterName;
    private final String reason;
    private final int creditedLines;

    public FilterResult(boolean passed, String filterName, String reason, int creditedLines) {
        this.passed = passed;
        this.filterName = filterName;
        this.reason = reason;
        this.creditedLines = creditedLines;
    }

    public static FilterResult accept(String filterName, String reason, int creditedLines) {
        return new FilterResult(true, filterName, reason, creditedLines);
    }

    public static FilterResult reject(String filterName, String reason) {
        return new FilterResult(false, filterName, reason, 0);
    }

    public boolean isPassed() { return passed; }
    public String getFilterName() { return filterName; }
    public String getReason() { return reason; }
    public int getCreditedLines() { return creditedLines; }
}
