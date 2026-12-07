package use_case.gene;

public interface GeneInputBoundary {

    void addGene(AddGeneInputData inputData);

    void editGene(EditGeneInputData inputData);

    void deleteGene(DeleteGeneInputData inputData);

    void searchGene(SearchGeneInputData inputData);

    void getAllGenes();
}