package interface_adapter.researcher_data_fetch;

import use_case.resercher_data_fetch.ResearcherDataFetchInputBoundary;
import use_case.resercher_data_fetch.ResearcherFetchDataInputData;

import java.time.LocalDate;
import java.util.Date;

public class ResearcherDataFetchController {
    private final ResearcherDataFetchInputBoundary UseCaseInteractor;

    public ResearcherDataFetchController(ResearcherDataFetchInputBoundary UseCaseInteractor) {
        this.UseCaseInteractor = UseCaseInteractor;
    }

    public void execute(LocalDate start, LocalDate finish, String testType) {
        final ResearcherFetchDataInputData inputData = new ResearcherFetchDataInputData(
                start, finish,testType);

        UseCaseInteractor.execute(inputData);
    }

    public void fetchAll(LocalDate start, LocalDate finish, String testType){
        ResearcherFetchDataInputData inputData = new ResearcherFetchDataInputData(start,finish,testType);
        UseCaseInteractor.execute(inputData);

    }
    public void switchToGraphView(String testType){
        UseCaseInteractor.switchToGraphView(testType);
    }
}
