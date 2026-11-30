package use_case.save_data;
import entities.CognitiveData;

import java.util.List;

public class save_dataOutputData {
    private final List<CognitiveData> entries;
    public save_dataOutputData(List<CognitiveData> entries) { this.entries = entries;}

    public List<CognitiveData> getEntries() {
        return (List<CognitiveData>) entries;
    }
}
