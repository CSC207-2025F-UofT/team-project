package use_case.add_side_quest;

import entity.SideQuest;

/**
 * Checks what the user typed in for a new side quest, saves it if it's all fine,
 * and then tells the presenter whether it worked or not.
 */
public class AddSideQuestInteractor implements AddSideQuestInputBoundary {

    private final AddSideQuestDataAccessInterface dataAccess;
    private final AddSideQuestOutputBoundary outputBoundary;

    /**
     * Makes the interactor.
     *
     * @param dataAccess where side quests get saved
     * @param outputBoundary who gets told about the result (the presenter)
     */
    public AddSideQuestInteractor(AddSideQuestDataAccessInterface dataAccess,
                                  AddSideQuestOutputBoundary outputBoundary) {
        this.dataAccess = dataAccess;
        this.outputBoundary = outputBoundary;
    }

    /**
     * Validates the input, turns the budget and time into their categories, and saves the quest.
     * If something's wrong it calls prepareFailView and doesn't save anything.
     *
     * @param inputData what the user entered on the form
     */
    @Override
    public void execute(AddSideQuestInputData inputData) {
        String budget;
        String expectedTime;

        if (inputData.getQuestDescription() == null || inputData.getQuestDescription().trim().isEmpty()) {
            outputBoundary.prepareFailView("Please enter a description for your Side Quest.");
            return;
        } else if (inputData.getBudget() < 0) {
            outputBoundary.prepareFailView("Budget cannot be a negative value.");
            return;
        } else if (inputData.getExpectedTime() <= 0) {
            outputBoundary.prepareFailView("Expected time (in minutes) must be greater than 0.");
            return;
        } else if (!"indoor".equals(inputData.getIsIndoor()) && !"outdoor".equals(inputData.getIsIndoor())
                && !"either".equals(inputData.getIsIndoor())) {
            outputBoundary.prepareFailView("Please select a valid activity type.");
            return;
        } else if (inputData.getLocation() == null) {
            outputBoundary.prepareFailView("Please select a location in which your Side Quest occurred at.");
            return;
        } else if (inputData.getInterests() == null || inputData.getInterests().isEmpty()) {
            outputBoundary.prepareFailView("Please select at least one interest.");
            return;
        } else if (inputData.getInterests().size() > 5) {
            // Ensure that the tags for each side quest cannot exceed 5, so it doesn't become bloated with tags.
            outputBoundary.prepareFailView("Please select up to 5 tags.");
            return;
        }

        if (inputData.getBudget() == 0) {
            budget = "free";
        } else if (inputData.getBudget() < 20) {
            budget = "less_than_twenty";
        } else if (inputData.getBudget() < 50) {
            budget = "less_than_fifty";
        } else {
            budget = "over_fifty";
        }

        if (inputData.getExpectedTime() < 10) {
            expectedTime = "under_10_minutes";
        } else if (inputData.getExpectedTime() < 30) {
            expectedTime = "under_30_minutes";
        } else if (inputData.getExpectedTime() < 60) {
            expectedTime = "under_60_minutes";
        } else {
            expectedTime = "over_60_minutes";
        }

        SideQuest sideQuest = new SideQuest(inputData.getQuestDescription(), dataAccess.getNextId(),
                inputData.getIsIndoor(), budget, expectedTime, "not started",
                inputData.getLocation(), inputData.getInterests(), false, inputData.getQuestType()
        );

        try {
            dataAccess.save(sideQuest);
        } catch (RuntimeException e) {
            outputBoundary.prepareFailView("Your Side Quest couldn't be saved. Please try again.");
            return;
        }

        outputBoundary.prepareSuccessView(new AddSideQuestOutputData(
                sideQuest.getId(), sideQuest.getName(), sideQuest.getExp()));
    }
}
