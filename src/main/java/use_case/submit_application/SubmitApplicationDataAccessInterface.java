package use_case.submit_application;

/**
 * DAO interface for Submit Application Use Case.
 */
public interface SubmitApplicationDataAccessInterface {

    SubmitApplicationOutputData submit(
            SubmitApplicationInputData inputData);
}
