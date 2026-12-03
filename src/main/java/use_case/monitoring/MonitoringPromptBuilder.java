package use_case.monitoring;

import java.util.List;

public class MonitoringPromptBuilder {
    private MonitoringPromptBuilder() {
    }

    public static String buildPrompt(List<MonitoringOutputData.MonitoringTaskData> tasks) {
        StringBuilder prompt = new StringBuilder();

        prompt.append("Below is the list of tasks to do by a student today. ")
                .append("Please provide two short, simple, and concise sentences to help the student plan their work.\n\n");

        prompt.append("## Overdue\n");

        int overdueNumber = 1;

        for (MonitoringOutputData.MonitoringTaskData task : tasks) {
            if (task.isOverdue()) {
                appendTask(prompt, overdueNumber, task);
                overdueNumber++;
            }
        }

        if (overdueNumber == 1) {
            prompt.append("No overdue tasks.\n");
        }

        prompt.append("\n## Non-overdue\n");

        int nonOverdueNumber = 1;

        for (MonitoringOutputData.MonitoringTaskData task : tasks) {
            if (!task.isOverdue()) {
                appendTask(prompt, nonOverdueNumber, task);
                nonOverdueNumber++;
            }
        }

        if (nonOverdueNumber == 1) {
            prompt.append("No non-overdue tasks.\n");
        }

        return prompt.toString();
    }

    private static void appendTask(StringBuilder prompt, int number, MonitoringOutputData.MonitoringTaskData task) {
        prompt.append(number)
                .append(". ")
                .append(task.getTitle())
                .append(" - \"")
                .append(task.getDescription())
                .append("\", the completion progress is \"")
                .append(task.getCompletionProgress())
                .append("%\", the total estimated hours to complete ")
                .append("the entire task is \"")
                .append(task.getEstimatedHoursToCompleteTask())
                .append("\".\n");
    }

}
