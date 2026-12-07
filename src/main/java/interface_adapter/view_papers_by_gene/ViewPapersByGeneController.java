package interface_adapter.view_papers_by_gene;

import use_case.view_papers_by_gene.ViewPapersByGeneInputBoundary;
import use_case.view_papers_by_gene.ViewPapersByGeneInputData;

public class ViewPapersByGeneController {
    private final ViewPapersByGeneInputBoundary interactor;

    public ViewPapersByGeneController(ViewPapersByGeneInputBoundary interactor) {
        this.interactor = interactor;
    }

    public void execute(String geneName) {
        interactor.execute(new ViewPapersByGeneInputData(geneName));
    }
}
