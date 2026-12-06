package use_case.resercher_data_fetch;

import java.util.List;

import entities.CognitiveData;

/**
 * Data access interface for the researcher data fetch use case.
 */
public interface ResearcherDataFetchDataAccessInterface {
    /**
     * Returns every cognitive data entry across all users.
     * @return all entries
     */
    List<CognitiveData> fetchAll();
}
