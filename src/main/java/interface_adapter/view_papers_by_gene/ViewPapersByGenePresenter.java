package interface_adapter.view_papers_by_gene;

import java.util.List;
import use_case.view_papers_by_gene.ViewPapersByGeneOutputBoundary;
import use_case.view_papers_by_gene.ViewPapersByGeneOutputData;

public class ViewPapersByGenePresenter implements ViewPapersByGeneOutputBoundary {
    private final ViewPapersByGeneViewModel model;

    public ViewPapersByGenePresenter(ViewPapersByGeneViewModel model) {
        this.model = model;
    }

    @Override
    public void prepareSuccessView(ViewPapersByGeneOutputData output) {
        model.getState().setSavedUrls(output.getSavedUrls());
        model.getState().setMessage(output.getSavedUrls().isEmpty()
                ? "No saved papers found for this gene." : "Matching papers: " + output.getSavedUrls().size());
        model.notifyStateChanged();
    }

    @Override
    public void prepareFailView(String message) {
        model.getState().setSavedUrls(List.of());
        model.getState().setMessage(message);
        model.notifyStateChanged();
    }
}
