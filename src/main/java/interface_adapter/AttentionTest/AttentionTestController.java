package interface_adapter.AttentionTest;

import use_case.AttentionTest.AttentionTestInputBoundary;
import use_case.AttentionTest.AttentionTestInputData;

/**
 * The controller for the Attention Test Use Case.
 */

public class AttentionTestController {

    private final AttentionTestInputBoundary attentionTestInteractor;

    public AttentionTestController(AttentionTestInputBoundary attentionTestInteractor)
    {
        this.attentionTestInteractor = attentionTestInteractor;
    }

    /**
     * Executes the Test Selection Use Case.
     * @param username the username of the user who is logged in
     */
    public void userStartsAttentionTest(String username)
    {
        // creating input data
        final AttentionTestInputData inputData = new AttentionTestInputData(username);
        // execute the test now
        this.attentionTestInteractor.execute(inputData);
    }

    /**
     * Executes the case of returning to home page
     * @param slot the slot number the user clicked
     */
    public void userClick(int slot) {
        attentionTestInteractor.handleUserClick(slot);
    }

    /**
     * Executes the case of returning to home page
     * @param username the username of the user who is logged in
     */
    public void executeReturnHome(String username)
    {
        // creating input data
        final AttentionTestInputData inputData = new AttentionTestInputData(username);
        attentionTestInteractor.executeReturnHome(inputData);
    }
}
