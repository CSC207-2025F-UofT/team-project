package use_case.dashboard;

/**
 * Output boundary for use cases that updates analytics dashboard.
 */
public interface DashboardOutputBoundary {
    void prepareSuccessView(DashboardOutputData dashboardOutputData);

    void prepareFailureView(String msg);
}
