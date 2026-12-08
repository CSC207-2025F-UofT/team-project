package data_access;

import entity.GeneGraph;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import org.json.JSONObject;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import use_case.visualize_genes.GeneGraphStorageException;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class FileGeneGraphCacheTest {
    @TempDir
    Path directory;

    private FileGeneGraphCache open(Path file) {
        return new FileGeneGraphCache(file, new InMemoryGeneGraphCache());
    }

    private GeneGraph graph(String title) {
        return new GeneGraph(title, "Second line\nUnicode: α 中文", true,
                List.of(new GeneGraph.Node("a", "Gene A", "Description A"),
                        new GeneGraph.Node("b", "Gene B", "Description B"),
                        new GeneGraph.Node("isolated", "Gene C", "No edges")),
                List.of(new GeneGraph.Edge("one", "a", "b", "Example \"link\"", true),
                        new GeneGraph.Edge("two", "b", "a", "Undirected", false)));
    }

    @Test
    void graphSnapshotSurvivesRestartWithLabelsDirectionsAndIsolatedNodes() {
        Path file = directory.resolve("nested/graphs.json");
        open(file).save("Alice", graph("Alice graph"));
        GeneGraph reloaded = open(file).load("Alice");
        assertEquals("Alice graph", reloaded.getTitle());
        assertEquals("Second line\nUnicode: α 中文", reloaded.getDescription());
        assertTrue(reloaded.isSample());
        assertEquals(3, reloaded.getNodes().size());
        assertEquals("isolated", reloaded.getNodes().get(2).getId());
        assertEquals("Description A", reloaded.getNodes().get(0).getDescription());
        assertEquals("Example \"link\"", reloaded.getEdges().get(0).getLabel());
        assertEquals("a", reloaded.getEdges().get(0).getSourceId());
        assertEquals("b", reloaded.getEdges().get(0).getTargetId());
        assertTrue(reloaded.getEdges().get(0).isDirected());
        assertFalse(reloaded.getEdges().get(1).isDirected());
    }

    @Test
    void missingSnapshotAndNewerEmptySnapshotSurviveRestart() {
        Path file = directory.resolve("graph.json");
        assertNull(open(file).load("Alice"));
        open(file).save("Alice", graph("Old"));
        open(file).save("Alice", new GeneGraph("Empty", "", false, List.of(), List.of()));
        GeneGraph latest = open(file).load("Alice");
        assertEquals("Empty", latest.getTitle());
        assertTrue(latest.getNodes().isEmpty());
    }

    @Test
    void corruptOrWrongAccountSnapshotsCannotBeDisplayedAndFreshDataRepairsCache() throws Exception {
        Path file = directory.resolve("graph.json");
        open(file).save("Alice", graph("Alice graph"));
        assertThrows(GeneGraphStorageException.class, () -> open(file).load("alice"));
        JSONObject damaged = new JSONObject(Files.readString(file));
        damaged.getJSONObject("graph").getJSONArray("edges").getJSONObject(0).put("targetId", "missing");
        Files.writeString(file, damaged.toString());
        assertThrows(GeneGraphStorageException.class, () -> open(file).load("Alice"));
        Files.writeString(file, "truncated");
        assertThrows(GeneGraphStorageException.class, () -> open(file).load("Alice"));
        open(file).save("Alice", graph("Recovered"));
        assertEquals("Recovered", open(file).load("Alice").getTitle());
    }

    @Test
    void failedWriteRetainsLatestGraphForCurrentSessionOnly() throws Exception {
        Path file = directory.resolve("graph.json");
        Files.createDirectory(file);
        Files.writeString(file.resolve("keep"), "existing");
        FileGeneGraphCache cache = open(file);
        GeneGraph fresh = graph("Fresh");
        assertThrows(GeneGraphStorageException.class, () -> cache.save("Alice", fresh));
        assertSame(fresh, cache.load("Alice"));
        assertThrows(GeneGraphStorageException.class, () -> cache.load("Bob"));
        assertEquals("existing", Files.readString(file.resolve("keep")));
        try (java.util.stream.Stream<Path> children = Files.list(directory)) {
            assertEquals(1, children.count());
        }
    }
}
