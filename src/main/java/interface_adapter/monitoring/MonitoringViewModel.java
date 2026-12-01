package interface_adapter.monitoring;

import java.beans.PropertyChangeListener;
import java.beans.PropertyChangeSupport;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class MonitoringViewModel {
    private final PropertyChangeSupport support = new PropertyChangeSupport(this);
    private List<MonitoringTaskRow> taskRows = new ArrayList<MonitoringTaskRow>();
    private String errorMessage = "";
    private String aiSuggestion = "";

    public List<MonitoringTaskRow> getTaskRows() {
        return Collections.unmodifiableList(taskRows);
    }

    public void setTaskRows(List<MonitoringTaskRow> taskRows) {
        this.taskRows = new ArrayList<MonitoringTaskRow>(taskRows);
    }

    public String getErrorMessage() {
        return errorMessage;
    }

    public void setErrorMessage(String errorMessage) {
        this.errorMessage = errorMessage;
    }

    public void addListener(PropertyChangeListener listener) {
        support.addPropertyChangeListener(listener);
    }

    public void firePropertyChanged() {
        support.firePropertyChange("monitoring", null, null);
    }

    public String getAiSuggestion() {
        return aiSuggestion;
    }

    public void setAiSuggestion(String aiSuggestion){
        this.aiSuggestion = aiSuggestion;
    }

    public static class MonitoringTaskRow {
        private final int uniqueTaskId;
        private final String title;
        private final LocalDate deadline;
        private final byte completionProgress;
        private final String difficultyLevel;
        private final boolean overdue;
        private final String holidayName;

        public MonitoringTaskRow(int uniqueTaskId, String title, LocalDate deadline, byte completionProgress,
                                 String difficultyLevel, boolean overdue, String holidayName) {
            this.uniqueTaskId = uniqueTaskId;
            this.title = title;
            this.deadline = deadline;
            this.completionProgress = completionProgress;
            this.difficultyLevel = difficultyLevel;
            this.overdue = overdue;
            this.holidayName = holidayName;
        }

        public int getUniqueTaskId() {
            return uniqueTaskId;
        }

        public String getTitle() {
            return title;
        }

        public LocalDate getDeadline() {
            return deadline;
        }

        public byte getCompletionProgress() {
            return completionProgress;
        }

        public String getDifficultyLevel() {
            return difficultyLevel;
        }

        public boolean isOverdue() {
            return overdue;
        }

        public String getHolidayName() {
            return holidayName;
        }
    }
}

