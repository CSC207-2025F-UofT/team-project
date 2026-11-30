package interface_adapter.monitoring;

import use_case.monitoring.MonitoringOutputBoundary;
import use_case.monitoring.MonitoringOutputData;
import java.util.ArrayList;
import java.util.List;

public class MonitoringPresenter implements MonitoringOutputBoundary {
    private final MonitoringViewModel monitoringViewModel;

    public MonitoringPresenter(MonitoringViewModel monitoringViewModel) {
        this.monitoringViewModel = monitoringViewModel;
    }

    @Override
    public void prepareSuccessView(MonitoringOutputData outputData) {
        List<MonitoringViewModel.MonitoringTaskRow> taskRows = new ArrayList<MonitoringViewModel.MonitoringTaskRow>();

        for (MonitoringOutputData.MonitoringTaskData task : outputData.getTasks()) {
            String holidayName = task.getHolidayName().orElse(null);

            MonitoringViewModel.MonitoringTaskRow taskRow = new MonitoringViewModel.MonitoringTaskRow(
                    task.getUniqueTaskId(), task.getTitle(), task.getDeadline(), task.getCompletionProgress(),
                    task.getDifficultyLevel(), task.isOverdue(), holidayName);

            taskRows.add(taskRow);
        }

        monitoringViewModel.setTaskRows(taskRows);
        monitoringViewModel.setErrorMessage("");
        monitoringViewModel.setAiSuggestion(outputData.getAiSuggestion());
        monitoringViewModel.firePropertyChanged();
    }

    @Override
    public void prepareFailView(String errorMessage) {
        monitoringViewModel.setTaskRows(new ArrayList<MonitoringViewModel.MonitoringTaskRow>());
        monitoringViewModel.setErrorMessage(errorMessage);
        monitoringViewModel.firePropertyChanged();
        monitoringViewModel.setAiSuggestion("");
    }
}
