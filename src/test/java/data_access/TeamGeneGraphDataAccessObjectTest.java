package data_access;

import entity.Gene;
import entity.GeneGraph;
import entity.GeneInteraction;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.atomic.AtomicBoolean;
import org.junit.jupiter.api.Test;
import use_case.visualize_genes.GeneGraphStorageException;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class TeamGeneGraphDataAccessObjectTest {
    @Test
    void preservesIdsDirectionsAndIsolatedGenesWithoutChangingTheTeamRecords() {
        Gene first = new Gene("gene:alpha", "First gene", new HashSet<>(Arrays.asList("Zeta", "Alpha")));
        Gene second = gene("gene:beta");
        Gene isolated = gene("gene:isolated");
        GeneInteraction directed = new GeneInteraction("interaction:1", first, second,
                "Recorded directed relationship", true, null);
        GeneInteraction undirected = new GeneInteraction("interaction:2", second, first,
                "Recorded association", false, "Additional source detail");
        List<Gene> sourceGenes = new ArrayList<>(List.of(first, second, isolated));
        List<GeneInteraction> sourceInteractions = new ArrayList<>(List.of(directed, undirected));
        TeamGeneGraphDataAccessObject source = new TeamGeneGraphDataAccessObject(
                username -> sourceGenes, username -> sourceInteractions);

        GeneGraph snapshot = source.loadForUser("Alice");

        assertFalse(snapshot.isSample());
        assertEquals(3, snapshot.getNodes().size());
        assertEquals("gene:alpha", snapshot.getNodes().get(0).getId());
        assertEquals("First gene", snapshot.getNodes().get(0).getLabel());
        assertEquals("Ortholog names: Alpha, Zeta", snapshot.getNodes().get(0).getDescription());
        assertEquals("gene:isolated", snapshot.getNodes().get(2).getId());
        assertEquals("interaction:1", snapshot.getEdges().get(0).getId());
        assertEquals("gene:alpha", snapshot.getEdges().get(0).getSourceId());
        assertEquals("gene:beta", snapshot.getEdges().get(0).getTargetId());
        assertEquals("Recorded directed relationship", snapshot.getEdges().get(0).getLabel());
        assertTrue(snapshot.getEdges().get(0).isDirected());
        assertFalse(snapshot.getEdges().get(1).isDirected());
        assertEquals(List.of(first, second, isolated), sourceGenes);
        assertEquals(List.of(directed, undirected), sourceInteractions);

        first.setName("Changed later");
        first.addOrtholog("Beta");
        directed.setDirected(false);
        directed.setRelationshipName("Changed later");
        sourceGenes.clear();
        sourceInteractions.clear();
        assertEquals("First gene", snapshot.getNodes().get(0).getLabel());
        assertEquals("Ortholog names: Alpha, Zeta", snapshot.getNodes().get(0).getDescription());
        assertTrue(snapshot.getEdges().get(0).isDirected());
        assertEquals("Recorded directed relationship", snapshot.getEdges().get(0).getLabel());
        assertEquals(3, snapshot.getNodes().size());
        assertEquals(2, snapshot.getEdges().size());
    }

    @Test
    void asksBothProvidersForTheRequestedAccountWithoutReusingAnotherUsersGraph() {
        Gene alice = gene("alice:gene");
        Gene bob = gene("bob:gene");
        GeneInteraction aliceLink = new GeneInteraction("alice:link", alice, alice, "Recorded self-link", true, "");
        Map<String, List<Gene>> genes = Map.of("Alice", List.of(alice), "Bob", List.of(bob));
        Map<String, List<GeneInteraction>> interactions = Map.of("Alice", List.of(aliceLink), "Bob", List.of());
        List<String> geneRequests = new ArrayList<>();
        List<String> interactionRequests = new ArrayList<>();
        TeamGeneGraphDataAccessObject source = new TeamGeneGraphDataAccessObject(username -> {
            geneRequests.add(username);
            return genes.getOrDefault(username, List.of());
        }, username -> {
            interactionRequests.add(username);
            return interactions.getOrDefault(username, List.of());
        });

        GeneGraph aliceGraph = source.loadForUser("Alice");
        GeneGraph bobGraph = source.loadForUser("Bob");
        GeneGraph newAccountGraph = source.loadForUser("NewAccount");
        assertEquals(List.of("Alice", "Bob", "NewAccount"), geneRequests);
        assertEquals(geneRequests, interactionRequests);
        assertEquals("alice:gene", aliceGraph.getNodes().get(0).getId());
        assertEquals("alice:link", aliceGraph.getEdges().get(0).getId());
        assertEquals("bob:gene", bobGraph.getNodes().get(0).getId());
        assertTrue(bobGraph.getEdges().isEmpty());
        assertTrue(newAccountGraph.getNodes().isEmpty());
        assertTrue(newAccountGraph.getEdges().isEmpty());
    }

    @Test
    void emptyCollectionsAreHonestAndGeneNamesNeverFabricateRelationships() {
        GeneGraph empty = new TeamGeneGraphDataAccessObject(username -> List.of(), username -> List.of())
                .loadForUser("Alice");
        assertFalse(empty.isSample());
        assertTrue(empty.getNodes().isEmpty());
        assertTrue(empty.getEdges().isEmpty());
        assertTrue(empty.getDescription().contains("No saved genes"));

        Gene first = new Gene("first-id", "Same name", Set.of("Shared ortholog"));
        Gene second = new Gene("second-id", "Same name", Set.of("Shared ortholog"));
        GeneGraph unconnected = new TeamGeneGraphDataAccessObject(
                username -> List.of(first, second), username -> List.of()).loadForUser("Alice");
        assertEquals(2, unconnected.getNodes().size());
        assertTrue(unconnected.getEdges().isEmpty());
        assertTrue(unconnected.getDescription().contains("No recorded relationships"));
    }

    @Test
    void missingAccountIsRejectedBeforeEitherProviderIsCalled() {
        AtomicBoolean called = new AtomicBoolean();
        TeamGeneGraphDataAccessObject source = new TeamGeneGraphDataAccessObject(username -> {
            called.set(true);
            return List.of();
        }, username -> {
            called.set(true);
            return List.of();
        });
        for (String username : Arrays.asList(null, "", " ", "\t\n")) {
            assertThrows(GeneGraphStorageException.class, () -> source.loadForUser(username));
        }
        assertFalse(called.get());
    }

    @Test
    void malformedCollectionsAndDanglingOrDuplicateRelationshipsAreRejected() {
        Gene first = gene("first");
        Gene second = gene("second");
        GeneInteraction link = new GeneInteraction("link", first, second, "Recorded link", false, "");
        assertInvalid(null, List.of());
        assertInvalid(List.of(first), null);
        assertInvalid(Arrays.asList(first, null), List.of());
        assertInvalid(List.of(first), Arrays.asList((GeneInteraction) null));
        assertInvalid(List.of(first, gene("first")), List.of());
        assertInvalid(List.of(first), List.of(link));
        assertInvalid(List.of(first, second), List.of(link, link));
    }

    @Test
    void providerFailuresAreReportedAsStorageFailuresInsteadOfEmptyGraphs() {
        IllegalStateException unavailable = new IllegalStateException("Source unavailable");
        TeamGeneGraphDataAccessObject failingGenes = new TeamGeneGraphDataAccessObject(username -> {
            throw unavailable;
        }, username -> List.of());
        assertSame(unavailable, assertThrows(GeneGraphStorageException.class,
                () -> failingGenes.loadForUser("Alice")).getCause());

        GeneGraphStorageException original = new GeneGraphStorageException("Relationship source unavailable", null);
        TeamGeneGraphDataAccessObject failingInteractions = new TeamGeneGraphDataAccessObject(
                username -> List.of(gene("first")), username -> {
            throw original;
        });
        assertSame(original, assertThrows(GeneGraphStorageException.class,
                () -> failingInteractions.loadForUser("Alice")));
    }

    private void assertInvalid(List<Gene> genes, List<GeneInteraction> interactions) {
        TeamGeneGraphDataAccessObject source =
                new TeamGeneGraphDataAccessObject(username -> genes, username -> interactions);
        assertThrows(GeneGraphStorageException.class, () -> source.loadForUser("Alice"));
    }

    private static Gene gene(String id) {
        return new Gene(id, id, Set.of());
    }
}
