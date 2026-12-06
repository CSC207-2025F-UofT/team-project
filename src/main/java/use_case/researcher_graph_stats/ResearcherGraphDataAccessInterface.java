package use_case.researcher_graph_stats;

import java.util.List;

import entities.CognitiveData;

/**
 * Data access interface for the researcher graph stats use case.
 */
public interface ResearcherGraphDataAccessInterface {
    /**
     * Returns every cognitive data entry across all users.
     * @return all entries
     */
    List<CognitiveData> fetchAll();
}
