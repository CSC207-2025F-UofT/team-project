package org.example.citywatch.use_case.road_dashboard;

public interface RoadDashboardOutputBoundary {
    // Normal response can contain rows or expected empty state
    void present(RoadDashboardOutputBoundary data);
    // Failures are reported seperately
    void presentError(String message);
}
