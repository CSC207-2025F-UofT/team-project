package use_case.star_quest;

import entity.SideQuest;

/**
 * Stars or unstars a quest for one user (Use Case 2.5).
 *
 * Stars are saved per user, like quest progress, instead of on SideQuest:
 * SideQuest is the shared catalogue, so a star stored there would show up
 * for every user.
 */
public class StarQuestInteractor implements StarQuestInputBoundary {

    private final StarQuestDataAccessInterface starredQuests;
    private final StarQuestSideQuestDataAccessInterface sideQuests;
    private final StarQuestOutputBoundary presenter;

    public StarQuestInteractor(StarQuestDataAccessInterface starredQuests,
                               StarQuestSideQuestDataAccessInterface sideQuests,
                               StarQuestOutputBoundary presenter) {
        this.starredQuests = starredQuests;
        this.sideQuests = sideQuests;
        this.presenter = presenter;
    }

    @Override
    public void execute(StarQuestInputData inputData) {
        String username = inputData.getUsername();
        if (username == null || username.isBlank()) {
            presenter.prepareFailView("Please log in to star quests.");
            return;
        }
        SideQuest quest = sideQuests.getSideQuest(inputData.getQuestId());
        if (quest == null) {
            presenter.prepareFailView("This quest no longer exists.");
            return;
        }

        starredQuests.setStarred(username, inputData.getQuestId(), inputData.isStarred());
        presenter.prepareSuccessView(
                new StarQuestOutputData(inputData.getQuestId(), quest.getName(), inputData.isStarred()));
    }
}
