package app;

import data_access.FileGeneDataAccessObject;
import data_access.FileGeneInteractionDataAccessObject;
import data_access.FileGeneGraphCache;
import data_access.InMemoryGeneGraphCache;
import data_access.TeamGeneGraphDataAccessObject;
import interface_adapter.visualize_genes.VisualizeGenesPresenter;
import org.json.JSONException;
import use_case.gene.GeneDataAccessInterface;
import use_case.gene.GenePaperReferenceDataAccessInterface;
import use_case.visualize_genes.GeneGraphStorageException;
import use_case.visualize_genes.VisualizeGenesInputData;
import use_case.visualize_genes.VisualizeGenesInteractor;
import view.GeneGraphView;
import view.GeneManagementView;

import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JTabbedPane;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.util.Objects;
import java.util.function.BiFunction;
import java.util.function.Function;
import java.util.function.Supplier;

/** Account login and logout call sessionChanged on the Swing event thread. */
final class GeneWorkspace extends JTabbedPane {
    private final Function<String, Path> profileDirectory;
    private final Function<String, GenePaperReferenceDataAccessInterface> paperReferencesForAccount;
    private final BiFunction<String, Supplier<GeneDataAccessInterface>, JComponent> paperTab;
    private final InMemoryGeneGraphCache cache = new InMemoryGeneGraphCache();
    private Runnable detach;
    private GeneDataAccessInterface geneDataAccess;

    GeneWorkspace(Path dataDirectory, Function<String, GenePaperReferenceDataAccessInterface> paperReferencesForAccount) {
        this(dataDirectory, paperReferencesForAccount, null);
    }

    GeneWorkspace(Path dataDirectory, Function<String, GenePaperReferenceDataAccessInterface> paperReferencesForAccount,
                  BiFunction<String, Supplier<GeneDataAccessInterface>, JComponent> paperTab) {
        this(user -> dataDirectory.resolve("profiles").resolve(profileKey(user)), paperReferencesForAccount, paperTab);
    }

    private GeneWorkspace(Function<String, Path> profileDirectory,
                          Function<String, GenePaperReferenceDataAccessInterface> paperReferencesForAccount,
                          BiFunction<String, Supplier<GeneDataAccessInterface>, JComponent> paperTab) {
        this.profileDirectory = profileDirectory;
        this.paperReferencesForAccount = Objects.requireNonNull(paperReferencesForAccount);
        this.paperTab = paperTab;
        setName("workspace.tabs");
    }

    static GeneWorkspace forDemo(Path directory) {
        return forDemo(directory, id -> false);
    }

    static GeneWorkspace forDemo(Path directory, GenePaperReferenceDataAccessInterface paperReferences) {
        GeneWorkspace workspace = new GeneWorkspace(user -> directory, user -> paperReferences, null);
        workspace.sessionChanged("Demo");
        return workspace;
    }

    GeneDataAccessInterface getGeneDataAccess() {
        if (geneDataAccess == null) {
            throw new IllegalStateException("Open your gene collection successfully before organizing papers.");
        }
        return geneDataAccess;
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
        geneDataAccess = null;
        if (username == null || username.isBlank()) {
            return;
        }
        openGeneTabs(username);
        if (paperTab != null) {
            addTab("Papers", paperTab.apply(username, this::getGeneDataAccess));
        }
    }

    private void openGeneTabs(String username) {
        Path directory = profileDirectory.apply(username);
        FileGeneDataAccessObject genes;
        FileGeneInteractionDataAccessObject interactions;
        FileGeneGraphCache snapshots = new FileGeneGraphCache(directory.resolve("graph-snapshot.json"), cache);
        GenePaperReferenceDataAccessInterface paperReferences;
        try {
            genes = new FileGeneDataAccessObject(directory.resolve("genes.json"));
            interactions = new FileGeneInteractionDataAccessObject(directory.resolve("interactions.json"), genes);
            paperReferences = paperReferencesForAccount.apply(username);
            if (paperReferences == null) {
                throw new IllegalStateException("Paper references are unavailable for this account.");
            }
        } catch (IllegalStateException | IllegalArgumentException | JSONException error) {
            showSavedGraph(username, error, snapshots);
            return;
        }

        geneDataAccess = genes;
        GeneManagementBuilder builder = new GeneManagementBuilder(genes, interactions, paperReferences);
        GeneManagementView management = builder.build();
        TeamGeneGraphDataAccessObject source = new TeamGeneGraphDataAccessObject(
                user -> genes.getAllGenes(), user -> interactions.getAllInteractions());
        GeneGraphTab graph = new GeneGraphTab(builder, source, snapshots, username);
        addTab("Manage genes", management);
        addTab("Gene graph", graph);
        detach = () -> {
            graph.detach();
            management.detachListeners();
        };
    }

    private void showSavedGraph(String username, RuntimeException error, FileGeneGraphCache snapshots) {
        GeneGraphView graph = new GeneGraphView();
        new VisualizeGenesInteractor(user -> {
            throw new GeneGraphStorageException("Could not open this account's gene records.", error);
        }, snapshots, new VisualizeGenesPresenter(graph)).execute(new VisualizeGenesInputData(username));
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
