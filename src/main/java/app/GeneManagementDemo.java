package app;

import data_access.FileGeneDataAccessObject;
import data_access.FileGeneInteractionDataAccessObject;
import data_access.InMemoryGeneGraphCache;
import data_access.TeamGeneGraphDataAccessObject;
import view.GeneManagementView;

import javax.swing.JFrame;
import javax.swing.JTabbedPane;
import javax.swing.SwingUtilities;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.nio.file.Path;

public class GeneManagementDemo {

    public static void main(String[] args) {

        SwingUtilities.invokeLater(() -> {

            // 1. Data persistence
            Path dataDirectory = Path.of(
                    System.getProperty("user.home"),
                    ".csc207-gene-demo");

            FileGeneDataAccessObject geneDAO =
                    new FileGeneDataAccessObject(
                            dataDirectory.resolve("genes.json"));

            FileGeneInteractionDataAccessObject interactionDAO =
                    new FileGeneInteractionDataAccessObject(
                            dataDirectory.resolve("interactions.json"),
                            geneDAO);

            // 2. Build Gene Management module
            GeneManagementBuilder builder =
                    new GeneManagementBuilder(
                            geneDAO,
                            interactionDAO,
                            id -> false);

            GeneManagementView view = builder.build();
            // The standalone demo uses one local profile for both tabs.
            TeamGeneGraphDataAccessObject source = new TeamGeneGraphDataAccessObject(
                    user -> geneDAO.getAllGenes(), user -> interactionDAO.getAllInteractions());
            GeneGraphTab graph = new GeneGraphTab(builder, source, new InMemoryGeneGraphCache(), "Demo");
            JTabbedPane tabs = new JTabbedPane();
            tabs.addTab("Manage genes", view);
            tabs.addTab("Gene graph", graph);

            // 3. Launch application
            JFrame frame = new JFrame("Gene Management");

            frame.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
            frame.addWindowListener(new WindowAdapter() {
                @Override
                public void windowClosed(WindowEvent event) {
                    graph.detach();
                    view.detachListeners();
                }
            });
            frame.setContentPane(tabs);
            frame.setSize(1000, 600);
            frame.setLocationRelativeTo(null);
            frame.setVisible(true);
        });
    }
}
