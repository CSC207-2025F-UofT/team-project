package data_access;

import entity.GeneGraph;
import java.io.IOException;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.NoSuchFileException;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.List;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;
import use_case.visualize_genes.GeneGraphCacheInterface;
import use_case.visualize_genes.GeneGraphStorageException;

/**
 * Stores the last complete graph next to the account's gene records.
 */
public final class FileGeneGraphCache implements GeneGraphCacheInterface {
    private final Path file;
    private final InMemoryGeneGraphCache sessionCache;

    public FileGeneGraphCache(Path file, InMemoryGeneGraphCache sessionCache) {
        this.file = file.toAbsolutePath();
        this.sessionCache = sessionCache;
    }

    @Override
    public GeneGraph load(String username) {
        GeneGraph displayed = sessionCache.load(username);
        if (displayed != null) {
            return displayed;
        }
        try {
            JSONObject snapshot = new JSONObject(Files.readString(file));
            if (snapshot.getInt("version") != 1 || !username.equals(snapshot.getString("username"))) {
                throw new IllegalArgumentException("The saved graph does not match this account or format.");
            }
            return fromJson(snapshot.getJSONObject("graph"));
        } catch (NoSuchFileException exception) {
            return null;
        } catch (IOException | SecurityException | JSONException | IllegalArgumentException exception) {
            throw new GeneGraphStorageException("Could not read the saved graph snapshot.", exception);
        }
    }

    @Override
    public void save(String username, GeneGraph graph) {
        // Keep the latest display available in this session even if the file cannot be written.
        sessionCache.save(username, graph);
        JSONObject snapshot = new JSONObject().put("version", 1).put("username", username)
                .put("graph", toJson(graph));
        try {
            Files.createDirectories(file.getParent());
            Path temporary = Files.createTempFile(file.getParent(), "gene-graph-", ".tmp");
            try {
                Files.writeString(temporary, snapshot.toString());
                try {
                    Files.move(temporary, file, StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING);
                } catch (AtomicMoveNotSupportedException exception) {
                    Files.move(temporary, file, StandardCopyOption.REPLACE_EXISTING);
                }
            } finally {
                Files.deleteIfExists(temporary);
            }
        } catch (IOException | SecurityException exception) {
            throw new GeneGraphStorageException("Could not save the graph snapshot.", exception);
        }
    }

    private static GeneGraph fromJson(JSONObject graph) {
        List<GeneGraph.Node> nodes = new ArrayList<>();
        JSONArray nodeRows = graph.getJSONArray("nodes");
        for (int i = 0; i < nodeRows.length(); i++) {
            JSONObject node = nodeRows.getJSONObject(i);
            nodes.add(new GeneGraph.Node(node.getString("id"), node.getString("label"), node.getString("description")));
        }
        List<GeneGraph.Edge> edges = new ArrayList<>();
        JSONArray edgeRows = graph.getJSONArray("edges");
        for (int i = 0; i < edgeRows.length(); i++) {
            JSONObject edge = edgeRows.getJSONObject(i);
            edges.add(new GeneGraph.Edge(edge.getString("id"), edge.getString("sourceId"),
                    edge.getString("targetId"), edge.getString("label"), edge.getBoolean("directed")));
        }
        return new GeneGraph(graph.getString("title"), graph.getString("description"),
                graph.getBoolean("sample"), nodes, edges);
    }

    private static JSONObject toJson(GeneGraph graph) {
        JSONArray nodes = new JSONArray();
        for (GeneGraph.Node node : graph.getNodes()) {
            nodes.put(new JSONObject().put("id", node.getId()).put("label", node.getLabel())
                    .put("description", node.getDescription()));
        }
        JSONArray edges = new JSONArray();
        for (GeneGraph.Edge edge : graph.getEdges()) {
            edges.put(new JSONObject().put("id", edge.getId()).put("sourceId", edge.getSourceId())
                    .put("targetId", edge.getTargetId()).put("label", edge.getLabel())
                    .put("directed", edge.isDirected()));
        }
        return new JSONObject().put("title", graph.getTitle()).put("description", graph.getDescription())
                .put("sample", graph.isSample()).put("nodes", nodes).put("edges", edges);
    }
}
