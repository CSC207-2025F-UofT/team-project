package use_case.save_data;

import use_case.save_data.save_dataDataAccessInterface;
import use_case.save_data.save_dataInputData;

import java.time.LocalDate;

public class save_dataInteractor implements save_dataInputBoundary{
    private final save_dataDataAccessInterface dao;
    private final save_dataOutputBoundary presenter;

    public save_dataInteractor(save_dataDataAccessInterface dao, save_dataOutputBoundary presenter) {
        this.dao = dao;
        this.presenter = presenter;
    }

    @Override
    public void execute(save_dataInputData save_dataInputData) {
        // check if the data we are trying to save is empty or not
        //TODO i didn't check for null (only isEmpty). If there are problems with the code come back and change it
        if (
                save_dataInputData.getUsername().isEmpty() ||
                        save_dataInputData.getDate() == null ||
                        save_dataInputData.getTestType().isEmpty()
        ){
            presenter.prepareFailView("Some information is missing, so the result was not saved.");
            return;
        }
        try{
            dao.saveTestResult(save_dataInputData.getUsername(), save_dataInputData.getDate(), save_dataInputData.getTestType(), save_dataInputData.getScore());
        }
        catch (RuntimeException ex){
            presenter.prepareFailView(ex.getMessage());
            return;
        }
        presenter.prepareSuccessView(
                new save_dataOutputData(
                        save_dataInputData.getDate(),
                        save_dataInputData.getTestType(),
                        save_dataInputData.getScore()
                )
                );
    }


}
