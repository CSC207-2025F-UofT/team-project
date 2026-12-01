package interface_adapter.monitoring;

import use_case.monitoring.MonitoringInputBoundary;
import use_case.monitoring.MonitoringInputData;

public class MonitoringController {
    private final MonitoringInputBoundary monitoringInteractor;

    public MonitoringController(MonitoringInputBoundary monitoringInteractor) {
        this.monitoringInteractor = monitoringInteractor;
    }

    public void execute(int uniqueUserId) {
        MonitoringInputData inputData = new MonitoringInputData(uniqueUserId);
        monitoringInteractor.execute(inputData);
    }
}
