package use_case.dashboard;

public interface DashboardInputBoundary {
    /**
     * Handle dashboard analytics use case.
     *
     * @param dashboardInputData input data containing the type of analytics.
     */
    void execute(DashboardInputData dashboardInputData);
}
