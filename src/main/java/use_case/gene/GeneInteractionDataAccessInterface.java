package use_case.gene;

import entity.GeneInteraction;
import java.util.List;

public interface GeneInteractionDataAccessInterface {

    void save(GeneInteraction interaction);

    void delete(String id);

    GeneInteraction getInteractionById(String id);

    boolean existsById(String id);

    List<GeneInteraction> getAllInteractions();

    List<GeneInteraction> getInteractionsByGeneId(String geneId);

    List<GeneInteraction> getInteractionsBetweenGenes(
            String geneId1, String geneId2);
}