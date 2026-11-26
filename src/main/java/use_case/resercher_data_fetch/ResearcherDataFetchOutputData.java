package use_case.resercher_data_fetch;

import entities.CognitiveData;

import java.util.List;

public class ResearcherDataFetchOutputData {
    private final List<CognitiveData> record;

    public ResearcherDataFetchOutputData(List<CognitiveData> record){
        this.record = List.copyOf(record);
    }

    public List<CognitiveData> getRecord() {
        return record;
    }
}
