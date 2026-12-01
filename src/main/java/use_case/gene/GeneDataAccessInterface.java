package use_case.gene;

import entity.Gene;
import java.util.List;

public interface GeneDataAccessInterface {

    void save(Gene gene);

    void delete(String id);

    Gene getGeneById(String id);

    Gene getGeneByName(String name);

    List<Gene> searchGene(String keyword);

    boolean existsById(String id);

    boolean existsByName(String name);

    List<Gene> getAllGenes();
}