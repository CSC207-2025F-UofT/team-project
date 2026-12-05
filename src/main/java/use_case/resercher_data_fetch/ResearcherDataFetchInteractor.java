package use_case.resercher_data_fetch;

import entities.CognitiveData;
import use_case.get_data.get_dataDataAccessInterface;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Date;
import java.util.Hashtable;
import java.util.List;

public class ResearcherDataFetchInteractor implements ResearcherDataFetchInputBoundary {
    private final get_dataDataAccessInterface dataAccessObject;
    private final ResearcherDataFetchOutputBoundary presenter;

    public ResearcherDataFetchInteractor(get_dataDataAccessInterface dataAccessObject,
                                         ResearcherDataFetchOutputBoundary presenter) {
        this.dataAccessObject = dataAccessObject;
        this.presenter = presenter;
    }

    public List<CognitiveData> filter(ResearcherFetchDataInputData inputData, List<CognitiveData> records) {
        List<CognitiveData> filtered = new ArrayList<>();
        String selectedType = inputData.getTestType();
        for (CognitiveData record : records) {
            LocalDate date = record.getDate();
            if (date == null || date.isBefore(inputData.getStart())) {
                continue;
            }
            if (date == null || date.isAfter(inputData.getFinish())) {
                continue;
            }
            if("ALL".equalsIgnoreCase(selectedType)||selectedType.equalsIgnoreCase(record.getCogTestType())) {
                filtered.add(record);
            }

        }
        return filtered;
    }

    public void execute(ResearcherFetchDataInputData inputData) {
        if (inputData.getStart() == null || inputData.getFinish() == null || inputData.getStart().isAfter(inputData.getFinish())) {
            presenter.prepareFailView("Incorrect date");
        }

        List<CognitiveData> records = new ArrayList<>();
        records = dataAccessObject.fetchAll();
        records = filter(inputData, records);
        ResearcherDataFetchOutputData outputData = new ResearcherDataFetchOutputData(records);
        presenter.prepareSuccessView(outputData);
    }
    public void switchToGraphView(String testType){
        presenter.switchToGraphView(testType);
    }
}
