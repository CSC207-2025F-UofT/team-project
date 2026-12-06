package use_case.visualize_genes;

import entity.GeneGraph;
import java.util.Objects;

/**
 * Loads a read-only graph and retains a per-user snapshot for a later unavailable source.
 */
public final class VisualizeGenesInteractor implements VisualizeGenesInputBoundary {
    private final GeneGraphDataAccessInterface source;
    private final GeneGraphCacheInterface cache;
    private final VisualizeGenesOutputBoundary presenter;

    public VisualizeGenesInteractor(GeneGraphDataAccessInterface source, GeneGraphCacheInterface cache,
                                    VisualizeGenesOutputBoundary presenter) {
        this.source = Objects.requireNonNull(source);
        this.cache = Objects.requireNonNull(cache);
        this.presenter = Objects.requireNonNull(presenter);
    }

    @Override
    public void execute(VisualizeGenesInputData input) {
        if (input == null || input.getUsername() == null || input.getUsername().isBlank()) {
            presenter.prepareFailView("Log in to view your gene graph.");
            return;
        }
        String username = input.getUsername();
        GeneGraph graph;
        try {
            graph = source.loadForUser(username);
            if (graph == null) {
                throw new GeneGraphStorageException("The graph source returned no snapshot.", null);
            }
        } catch (GeneGraphStorageException exception) {
            showCachedGraph(username);
            return;
        }
        String status = "Graph up to date.";
        try {
            cache.save(username, graph);
        } catch (GeneGraphStorageException exception) {
            status = "Graph loaded, but its snapshot could not be saved. Try Refresh again later.";
        }
        presenter.prepareSuccessView(new VisualizeGenesOutputData(username, graph, status, false));
    }

    private void showCachedGraph(String username) {
        try {
            GeneGraph saved = cache.load(username);
            if (saved != null) {
                presenter.prepareSuccessView(new VisualizeGenesOutputData(username, saved,
                        "Showing your saved snapshot. The source is unavailable; this graph may be out of date.",
                        true));
                return;
            }
        } catch (GeneGraphStorageException exception) {
            presenter.prepareFailView(
                    "The gene graph and its saved snapshot could not be loaded. Try Refresh again later.");
            return;
        }
        presenter.prepareFailView(
                "The gene graph could not be loaded and this account has no saved snapshot. Try Refresh again later.");
    }
}
