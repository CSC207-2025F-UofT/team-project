package org.example.citywatch.use_case.refresh_reports;

public interface RefreshReportsOutputBoundary {
    /**
     * Called once per refresh with one result for each configured source.
     */
    void presentRefresh(RefreshReportsOutputData data);
}
