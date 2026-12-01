package app;

import interface_adapter.gene.GeneInteractionViewModel;
import interface_adapter.gene.GeneViewModel;
import interface_adapter.visualize_genes.VisualizeGenesPresenter;
import use_case.visualize_genes.GeneGraphCacheInterface;
import use_case.visualize_genes.GeneGraphDataAccessInterface;
import use_case.visualize_genes.VisualizeGenesInputData;
import use_case.visualize_genes.VisualizeGenesInteractor;
import view.GeneGraphView;

import javax.swing.JButton;
import javax.swing.JPanel;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.beans.PropertyChangeListener;

/** Connects the graph tab to the saved changes reported by the management screen. */
final class GeneGraphTab extends JPanel {
    private final GeneManagementBuilder management;
    private final PropertyChangeListener onChange;

    GeneGraphTab(GeneManagementBuilder management, GeneGraphDataAccessInterface source,
                 GeneGraphCacheInterface cache, String username) {
        super(new BorderLayout());
        this.management = management;
        GeneGraphView view = new GeneGraphView();
        VisualizeGenesInteractor interactor = new VisualizeGenesInteractor(
                source, cache, new VisualizeGenesPresenter(view));
        VisualizeGenesInputData input = new VisualizeGenesInputData(username);
        Runnable refresh = () -> interactor.execute(input);

        JButton refreshButton = new JButton("Refresh");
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
    }
}
