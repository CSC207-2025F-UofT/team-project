package use_case.AttentionTest;

import use_case.MemoryTest.CognitiveTestDataAccessInterface;

import java.util.Random;
import java.util.Timer;
import java.util.TimerTask;

/**
 * The Attention Test Interactor.
 */

public class AttentionTestInteractor implements AttentionTestInputBoundary{

    private final Random random = new Random();
    private final CognitiveTestDataAccessInterface cognitiveTestDataAccessInterface;
    private final AttentionTestOutputBoundary attentionTestPresenter;

    private Timer roundTimer; // timer for the whole attention test
    private Timer targetTimer; // timer for each target shown

    private static final long ROUND_INTERVAL = 1200;
    private static final long TARGET_DURATION = 1000;
    private static final int TOTAL_ROUNDS = 30;

    private int currentRound = 0;
    private int score = 0;
    private int missedTargets = 0;
    private int falseTargets = 0; // Non targets that were clicked
    private int currentTargetPosition = -1;
    private AttentionTestObject currentTargetObject;
    private boolean targetVisible = false;
    private boolean responded = false;
    private boolean testRunning = false;

    private String username = "";

    public AttentionTestInteractor(AttentionTestOutputBoundary attentionTestPresenter,
                                   CognitiveTestDataAccessInterface cognitiveTestDataAccessInterface) {
        this.attentionTestPresenter = attentionTestPresenter;
        this.cognitiveTestDataAccessInterface = cognitiveTestDataAccessInterface;
    }
    @Override
    public void execute(AttentionTestInputData inputData) {

        // Stop any previous test
        stopTimers();

        // Reset all values
        this.username = inputData.getUsername();
        this.currentRound = 0;
        this.score = 0;
        this.missedTargets = 0;
        this.falseTargets = 0;
        this.currentTargetPosition = -1;
        this.targetVisible = false;
        this.responded = false;
        this.testRunning = true;

        // Schedule rounds
        this.roundTimer = new Timer();

        this.roundTimer.scheduleAtFixedRate(new TimerTask() {
            @Override
            public void run() {

                nextRound();

            }
        }, ROUND_INTERVAL, ROUND_INTERVAL);

        AttentionTestOutputData outputData = createOutputData();
        this.attentionTestPresenter.prepareTestView(outputData);

        // Start the first round immediately
        nextRound();
    }

    @Override
    public void nextRound() {
        if (!this.testRunning) {
            return;
        }

        // Stop the previous the timer for this target
        if (this.targetTimer != null) {
            this.targetTimer.cancel();
            this.targetTimer = null;
        }

        // Make the current targets invisible and reset user response
        this.targetVisible = false;
        this.responded = false;
        this.currentTargetPosition = -1;

        // Finish after all rounds done
        if (currentRound >= TOTAL_ROUNDS) {
            finishTest();
            return;
        }

        // completed one round
        this.currentRound++;

        // Generate a new random target and crater
        this.currentTargetObject = generateObjects();
        this.currentTargetPosition = generateRandomSlot();

        // make new target visible
        this.targetVisible = true;
        // Presenter needs to show it now
        AttentionTestOutputData outputData = createOutputData();
        this.attentionTestPresenter.showRound(outputData);

        // Hide the stimulus after 800ms
        this.targetTimer = new Timer();

        // schedule timer for this target
        targetTimer.schedule(new TimerTask() {
            @Override
            public void run() {
                hideTargets();}
        }, TARGET_DURATION);
    }

    @Override
    public void hideTargets() {

        if (!this.targetVisible) {
            return;
        }


        // A target that wasn't clicked is a missed target unless they were not an actual target

        if (!this.responded) {

            if (this.currentTargetObject == AttentionTestObject.Target) {

                // Player failed to click a target
                this.missedTargets++;

            } else {

                // Player correctly ignored a non-target
                this.score++;
            }
        }

        // reset target visibility and position
        this.targetVisible = false;
        this.currentTargetPosition = -1;
        this.attentionTestPresenter.hideTargets();

        // Update presenter to update view
        AttentionTestOutputData outputData = createOutputData();
        this.attentionTestPresenter.updateScore(outputData);
    }

    @Override
    public void executeReturnHome(AttentionTestInputData CognitiveDataInput) {

        final String username = CognitiveDataInput.getUsername();
        this.attentionTestPresenter.prepareChangeToHomeView(username);
    }

    @Override
    public void handleUserClick(int slot) {

        if (!this.testRunning || !this.targetVisible || this.responded) {
            return;
        }

        // User clicks on the crater
        if (slot != this.currentTargetPosition) {
            return;
        }

        this.responded = true;

        if (this.currentTargetObject == AttentionTestObject.Target) {

            // Clicks on correct Target
            this.score++;

        } else {

            // Clicks on the wrong Target
            this.falseTargets++;
        }

        AttentionTestOutputData outputData = createOutputData();
        this.attentionTestPresenter.updateScore(outputData);
    }

    private AttentionTestObject generateObjects() {
        // Chance for being a target vs non target
        int chance = random.nextInt(100);

        if (chance < 80) {
            return AttentionTestObject.Target;
        }

        return AttentionTestObject.NonTarget;
    }

    private void finishTest() {

        if (!testRunning) {
            return;
        }

        this.testRunning = false;
        this.targetVisible = false;
        this.currentTargetPosition = -1;

        stopTimers();

        this.attentionTestPresenter.hideTargets();

        AttentionTestOutputData outputData = createOutputData();

        double percentage = (double) score / TOTAL_ROUNDS * 100;

        this.cognitiveTestDataAccessInterface.saveUserAttemptTest(username, true, "ATTENTION",
                percentage);
        this.attentionTestPresenter.prepareSuccessView(outputData);
    }

    private void stopTimers() {

        if (roundTimer != null) {
            roundTimer.cancel();
            roundTimer = null;
        }

        if (targetTimer != null) {
            targetTimer.cancel();
            targetTimer = null;
        }
    }

    private AttentionTestOutputData createOutputData() {

        return new AttentionTestOutputData.AttentionTestOutputDataBuilder(username)
                .score(score)
                .missedTargets(missedTargets)
                .falseTargets(falseTargets)
                .activeSlotPosition(currentTargetPosition)
                .goTarget(currentTargetObject == AttentionTestObject.Target)
                .targetVisible(targetVisible)
                .build();
    }


    private int generateRandomSlot() {
        return random.nextInt(16);
    }
}
