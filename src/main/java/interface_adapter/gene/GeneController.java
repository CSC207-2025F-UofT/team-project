package interface_adapter.gene;

import use_case.gene.AddGeneInputData;
import use_case.gene.EditGeneInputData;
import use_case.gene.DeleteGeneInputData;
import use_case.gene.SearchGeneInputData;
import use_case.gene.GeneInputBoundary;

import java.util.Set;

public class GeneController {

    private final GeneInputBoundary interactor;

    public GeneController(GeneInputBoundary interactor) {
        this.interactor = interactor;
    }

    public void addGene(String name, Set<String> orthologNames) {
        AddGeneInputData inputData =
                new AddGeneInputData(name, orthologNames);

        interactor.addGene(inputData);
    }

    public void editGene(String id, String name,
                         Set<String> orthologNames) {

        EditGeneInputData inputData =
                new EditGeneInputData(id, name, orthologNames);

        interactor.editGene(inputData);
    }

    public void deleteGene(String id) {
        DeleteGeneInputData inputData =
                new DeleteGeneInputData(id);

        interactor.deleteGene(inputData);
    }

    public void searchGene(String keyword) {
        SearchGeneInputData inputData =
                new SearchGeneInputData(keyword);

        interactor.searchGene(inputData);
    }

    public void getAllGenes() {
        interactor.getAllGenes();
    }
}