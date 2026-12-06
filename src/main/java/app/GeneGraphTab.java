package app;

import interface_adapter.gene.GeneInteractionViewModel;
import interface_adapter.gene.GeneViewModel;
import interface_adapter.visualize_genes.VisualizeGenesPresenter;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.beans.PropertyChangeListener;
import javax.swing.JButton;
import javax.swing.JPanel;
import use_case.visualize_genes.GeneGraphCacheInterface;
import use_case.visualize_genes.GeneGraphDataAccessInterface;
import use_case.visualize_genes.VisualizeGenesInputData;
import use_case.visualize_genes.VisualizeGenesInteractor;
import view.GeneGraphView;

/**
 * Connects the graph tab to the saved changes reported by the management screen.
 */
final class GeneGraphTab extends JPanel {
    private final GeneManagementBuilder management;
    private final PropertyChangeListener onChange;
    private final GeneGraphView view = new GeneGraphView();
    private final JButton refreshButton = new JButton("Refresh");

    GeneGraphTab(GeneManagementBuilder management, GeneGraphDataAccessInterface source,
                 GeneGraphCacheInterface cache, String username) {
        super(new BorderLayout());
        this.management = management;
        VisualizeGenesInteractor interactor = new VisualizeGenesInteractor(
                source, cache, new VisualizeGenesPresenter(view));
        VisualizeGenesInputData input = new VisualizeGenesInputData(username);
        Runnable refresh = () -> interactor.execute(input);

        refreshButton.addActionListener(event -> refresh.run());
        JPanel controls = new JPanel(new FlowLayout(FlowLayout.TRAILING));
        controls.add(refreshButton);
        add(controls, BorderLayout.NORTH);
        add(view, BorderLayout.CENTER);

        onChange = event -> {
            if (GeneViewModel.GENE_DATA_CHANGED.equals(event.getPropertyName())
                    || GeneInteractionViewModel.INTERACTION_DATA_CHANGED.equals(event.getPropertyName())) {
                refresh.run();
            }
        };
        management.getGeneViewModel().addPropertyChangeListener(onChange);
        management.getInteractionViewModel().addPropertyChangeListener(onChange);
        refresh.run();
    }

    void detach() {
        management.getGeneViewModel().removePropertyChangeListener(onChange);
        management.getInteractionViewModel().removePropertyChangeListener(onChange);
        refreshButton.setEnabled(false);
        view.showError("");
    }
}
