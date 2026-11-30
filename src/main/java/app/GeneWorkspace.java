package app;

import data_access.FileGeneDataAccessObject;
import data_access.FileGeneInteractionDataAccessObject;
import data_access.InMemoryGeneGraphCache;
import data_access.TeamGeneGraphDataAccessObject;
import interface_adapter.visualize_genes.VisualizeGenesPresenter;
import org.json.JSONException;
import use_case.visualize_genes.GeneGraphStorageException;
import use_case.visualize_genes.VisualizeGenesInputData;
import use_case.visualize_genes.VisualizeGenesInteractor;
import view.GeneGraphView;
import view.GeneManagementView;

import javax.swing.JButton;
import javax.swing.JTabbedPane;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.util.function.Function;

/** Account login and logout call sessionChanged on the Swing event thread. */
final class GeneWorkspace extends JTabbedPane {
    private final Function<String, Path> profileDirectory;
    private final InMemoryGeneGraphCache cache = new InMemoryGeneGraphCache();
    private Runnable detach;

    GeneWorkspace(Path dataDirectory) {
        this(user -> dataDirectory.resolve("profiles").resolve(profileKey(user)));
    }

    private GeneWorkspace(Function<String, Path> profileDirectory) {
        this.profileDirectory = profileDirectory;
        setName("workspace.tabs");
    }

    static GeneWorkspace forDemo(Path directory) {
        GeneWorkspace workspace = new GeneWorkspace(user -> directory);
        workspace.sessionChanged("Demo");
        return workspace;
    }

    // Account names are case-sensitive even when the filesystem is not.
    private static String profileKey(String username) {
        StringBuilder key = new StringBuilder();
        for (byte value : username.getBytes(StandardCharsets.UTF_8)) {
            key.append(String.format("%02x", value));
        }
        return key.toString();
    }

    void sessionChanged(String username) {
        if (detach != null) {
            detach.run();
            detach = null;
        }
        removeAll();
        if (username == null || username.isBlank()) {
            return;
        }
        Path directory = profileDirectory.apply(username);
        FileGeneDataAccessObject genes;
        FileGeneInteractionDataAccessObject interactions;
        try {
            genes = new FileGeneDataAccessObject(directory.resolve("genes.json"));
            interactions = new FileGeneInteractionDataAccessObject(directory.resolve("interactions.json"), genes);
        } catch (IllegalStateException | IllegalArgumentException | JSONException error) {
            showSavedGraph(username, error);
            return;
        }

        GeneManagementBuilder builder = new GeneManagementBuilder(genes, interactions, id -> false);
        GeneManagementView management = builder.build();
        TeamGeneGraphDataAccessObject source = new TeamGeneGraphDataAccessObject(
                user -> genes.getAllGenes(), user -> interactions.getAllInteractions());
        GeneGraphTab graph = new GeneGraphTab(builder, source, cache, username);
        addTab("Manage genes", management);
        addTab("Gene graph", graph);
        detach = () -> {
            graph.detach();
            management.detachListeners();
        };
    }

    private void showSavedGraph(String username, RuntimeException error) {
        GeneGraphView graph = new GeneGraphView();
        new VisualizeGenesInteractor(user -> {
            throw new GeneGraphStorageException("Could not open this account's gene records.", error);
        }, cache, new VisualizeGenesPresenter(graph)).execute(new VisualizeGenesInputData(username));
        JButton retry = new JButton("Retry opening gene records");
        retry.addActionListener(event -> sessionChanged(username));
        addTab("Manage genes", retry);
        addTab("Gene graph", graph);
        setSelectedComponent(graph);
        detach = () -> {
            retry.setEnabled(false);
            graph.showError("");
        };
    }
}
