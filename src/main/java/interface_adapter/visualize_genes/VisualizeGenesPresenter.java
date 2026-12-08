package interface_adapter.visualize_genes;

import entity.GeneGraph;
import use_case.visualize_genes.VisualizeGenesOutputBoundary;
import use_case.visualize_genes.VisualizeGenesOutputData;

public final class VisualizeGenesPresenter implements VisualizeGenesOutputBoundary {
    public interface View {
        void showGraph(GeneGraph graph, String status);

        void showError(String message);
    }

    private final View view;

    public VisualizeGenesPresenter(View view) {
        this.view = view;
    }

    @Override
    public void prepareSuccessView(VisualizeGenesOutputData output) {
        view.showGraph(output.getGraph(), output.getStatus());
    }

    @Override
    public void prepareFailView(String message) {
        view.showError(message);
    }
}
