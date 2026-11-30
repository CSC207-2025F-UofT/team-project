package interface_adapter.dashboard;

import java.util.ArrayList;
import java.util.List;

/**
 * Everything the Current Quest and History pages show, already turned into
 * display text. The views only read this; presenters write it.
 */
public class DashboardState {

    /** One quest card on a dashboard page. */
    public static final class QuestCard {
        private final String questId;
        private final String name;
        private final String detail;

        /**
         * Creates a card.
         *
         * @param questId the quest's id, passed back to controllers when a button is clicked
         * @param name    the quest's name
         * @param detail  the line under the name, e.g. "40 EXP · started Nov 24"
         */
        public QuestCard(String questId, String name, String detail) {
            this.questId = questId;
            this.name = name;
            this.detail = detail;
        }

        public String getQuestId() {
            return questId;
        }

        public String getName() {
            return name;
        }

        public String getDetail() {
            return detail;
        }
    }

    private List<QuestCard> inProgress = new ArrayList<>();
    private List<QuestCard> completed = new ArrayList<>();
    private List<QuestCard> cancelled = new ArrayList<>();
    private String summary = "";
    private String message;
    private String errorMessage;
    private String journalPromptQuestId;

    public List<QuestCard> getInProgress() {
        return inProgress;
    }

    public void setInProgress(List<QuestCard> inProgress) {
        this.inProgress = List.copyOf(inProgress);
    }

    public List<QuestCard> getCompleted() {
        return completed;
    }

    public void setCompleted(List<QuestCard> completed) {
        this.completed = List.copyOf(completed);
    }

    public List<QuestCard> getCancelled() {
        return cancelled;
    }

    public void setCancelled(List<QuestCard> cancelled) {
        this.cancelled = List.copyOf(cancelled);
    }

    /** E.g. "3 quests completed · 160 EXP earned". */
    public String getSummary() {
        return summary;
    }

    public void setSummary(String summary) {
        this.summary = summary;
    }

    /** A success message to show once, e.g. "+40 EXP!", or null. */
    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    /** An error to show, e.g. "Too soon! Wait 7 more minutes.", or null. */
    public String getErrorMessage() {
        return errorMessage;
    }

    public void setErrorMessage(String errorMessage) {
        this.errorMessage = errorMessage;
    }

    /** The quest the user should be offered a journal entry for, or null. */
    public String getJournalPromptQuestId() {
        return journalPromptQuestId;
    }

    public void setJournalPromptQuestId(String journalPromptQuestId) {
        this.journalPromptQuestId = journalPromptQuestId;
    }
}
