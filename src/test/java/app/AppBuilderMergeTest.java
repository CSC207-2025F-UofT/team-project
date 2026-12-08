package app;

import data_access.InMemoryPaperLibraryDataAccess;
import entity.Gene;
import entity.PaperLibrary;
import interface_adapter.gene.GeneController;
import interface_adapter.organize_paper.OrganizePaperController;
import interface_adapter.organize_paper.OrganizePaperViewModel;
import interface_adapter.save_paper.SavePaperController;
import interface_adapter.view_saved_papers.ViewSavedPapersViewModel;
import java.awt.GraphicsEnvironment;
import java.awt.HeadlessException;
import java.awt.Window;
import java.lang.reflect.Field;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Set;
import javax.swing.JCheckBox;
import javax.swing.JDialog;
import javax.swing.JList;
import javax.swing.JTabbedPane;
import javax.swing.ListModel;
import javax.swing.SwingUtilities;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import view.GeneManagementView;
import view.OrganizePaperView;
import view.SearchPaperView;
import view.ViewSavedPapersView;

import static app.SwingTestComponents.find;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

class AppBuilderMergeTest {
    @TempDir
    Path directory;

    @Test
    void returningToTheOrganizerRefreshesTagsAfterEditingGenes() throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            SignedInWorkspace workspace = TeamIntegrationMain.createWorkspace(
                    directory, new InMemoryPaperLibraryDataAccess());
            workspace.addNotify();
            try {
                workspace.sessionChanged("alice");
                OrganizePaperView organizer = find(workspace, OrganizePaperView.class, view -> true);
                JTabbedPane papers = (JTabbedPane) organizer.getParent();
                GeneWorkspace genes = find(workspace, GeneWorkspace.class, view -> true);
                papers.setSelectedComponent(organizer);
                assertNull(find(organizer, JCheckBox.class, box -> "BRCA1".equals(box.getText())));

                papers.setSelectedComponent(genes);
                genes.setSelectedIndex(genes.indexOfTab("Manage genes"));
                genes.getGeneDataAccess().save(new Gene("g", "BRCA1", Set.of()));
                papers.setSelectedComponent(organizer);
                assertNotNull(find(organizer, JCheckBox.class, box -> "BRCA1".equals(box.getText())));
            } finally {
                workspace.sessionChanged(null);
                workspace.removeNotify();
            }
        });
    }

    @Test
    void searchSavesIntoTheSignedInUsersLibraryAcrossAccountSwitches() throws Exception {
        InMemoryPaperLibraryDataAccess libraries = new InMemoryPaperLibraryDataAccess();
        String alicePaper = "https://example.org/alice-paper";
        String bobPaper = "https://example.org/bob-paper";
        SwingUtilities.invokeAndWait(() -> {
            SignedInWorkspace workspace = TeamIntegrationMain.createWorkspace(directory, libraries);
            workspace.sessionChanged("alice");
            saveFromSearch(workspace, alicePaper);
            assertLibraryShows(workspace, List.of(alicePaper));

            workspace.sessionChanged(null);
            workspace.sessionChanged("bob");
            assertLibraryShows(workspace, List.of());
            saveFromSearch(workspace, bobPaper);
            assertLibraryShows(workspace, List.of(bobPaper));

            workspace.sessionChanged(null);
            workspace.sessionChanged("alice");
            assertLibraryShows(workspace, List.of(alicePaper));
            assertEquals(List.of(alicePaper), libraries.loadLibrary("alice").getSavedUrls());
            assertEquals(List.of(bobPaper), libraries.loadLibrary("bob").getSavedUrls());
            workspace.sessionChanged(null);
        });
    }

    private static void saveFromSearch(SignedInWorkspace workspace, String paper) {
        SearchPaperView search = find(workspace, SearchPaperView.class, view -> true);
        assertNotNull(search);
        ((JTabbedPane) search.getParent()).setSelectedComponent(search);
        try {
            // Invoke the controller installed on this session's search-result menu.
            SavePaperController save = field(search, "saveController");
            if (!GraphicsEnvironment.isHeadless()) {
                SwingUtilities.invokeLater(() -> {
                    for (Window window : Window.getWindows()) {
                        if (window instanceof JDialog && "Save Paper".equals(((JDialog) window).getTitle())) {
                            window.dispose();
                        }
                    }
                });
            }
            save.execute(paper);
        } catch (HeadlessException confirmationDialog) {
            // The save completes before Swing tries to display its confirmation in headless CI.
        } catch (ReflectiveOperationException error) {
            throw new AssertionError(error);
        }
    }

    private static void assertLibraryShows(SignedInWorkspace workspace, List<String> expected) {
        ViewSavedPapersView library = find(workspace, ViewSavedPapersView.class, view -> true);
        assertNotNull(library);
        ((JTabbedPane) library.getParent()).setSelectedComponent(library);
        ListModel<?> rows = find(library, JList.class, list -> true).getModel();
        assertEquals(expected.size(), rows.getSize());
        for (int index = 0; index < expected.size(); index++) {
            assertEquals(expected.get(index), rows.getElementAt(index));
        }
    }

    @Test
    void integratedTabsSharePapersAndLiveGenes() throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            try {
                AppBuilder builder = new AppBuilder("alice");
                InMemoryPaperLibraryDataAccess libraries = field(builder, "dataAccess");
                GeneWorkspace workspace = GeneWorkspace.forDemo(directory, id -> {
                    PaperLibrary library = libraries.loadLibrary("alice");
                    return library.getSavedUrls().stream()
                            .anyMatch(url -> library.getGeneTags(url).contains(id));
                });
                Field workspaceField = AppBuilder.class.getDeclaredField("geneWorkspace");
                workspaceField.setAccessible(true);
                workspaceField.set(builder, workspace);
                builder.addSearchPaperView().addPdfManagementView()
                        .addGeneManagementView().addOrganizePaperView().addViewSavedPapersView()
                        .addOrganizePaperUseCase().addViewSavedPapersUseCase().addLibraryRemovalUseCase();
                JTabbedPane tabs = field(builder, "views");
                assertEquals(5, tabs.getTabCount());
                SearchPaperView search = (SearchPaperView) tabs.getComponentAt(0);
                Object save = field(search, "saveController");
                Object saveInteractor = field(save, "savePaperUseCaseInteractor");
                assertSame(libraries, field(saveInteractor, "dataAccess"));

                PaperLibrary library = new PaperLibrary();
                library.savePaper("https://example.org/paper");
                libraries.saveLibrary("alice", library);
                workspace.getGeneDataAccess().save(new Gene("g", "Gamma", Set.of()));
                Object organizeView = field(builder, "organizeView");
                tabs.setSelectedComponent((java.awt.Component) organizeView);
                OrganizePaperViewModel organizeModel = field(builder, "organizeViewModel");
                assertEquals("Gamma", organizeModel.getState().getGeneNames().get("g"));
                OrganizePaperController organize = field(organizeView, "controller");
                organize.execute("https://example.org/paper", List.of("g"));
                assertEquals(List.of("g"), library.getGeneTags("https://example.org/paper"));

                tabs.setSelectedComponent(field(builder, "viewSavedPapersView"));
                ViewSavedPapersViewModel savedModel = field(builder, "viewSavedPapersViewModel");
                assertEquals(library.getSavedUrls(), savedModel.getState().getSavedUrls());
                GeneManagementView management = (GeneManagementView) workspace.getComponentAt(0);
                management.detachListeners();
                GeneController genes = field(management, "geneController");
                genes.deleteGene("g");
                assertTrue(workspace.getGeneDataAccess().existsById("g"));
                library.removePaper("https://example.org/paper");
                genes.deleteGene("g");
                assertFalse(workspace.getGeneDataAccess().existsById("g"));
                workspace.sessionChanged(null);
            } catch (ReflectiveOperationException error) {
                throw new AssertionError(error);
            }
        });
    }

    @Test
    void organizationUsesRecoveredGeneCollectionAfterRetry() throws Exception {
        Files.writeString(directory.resolve("genes.json"), "invalid json");
        SwingUtilities.invokeAndWait(() -> {
            try {
                AppBuilder builder = new AppBuilder("alice");
                GeneWorkspace workspace = GeneWorkspace.forDemo(directory);
                Field workspaceField = AppBuilder.class.getDeclaredField("geneWorkspace");
                workspaceField.setAccessible(true);
                workspaceField.set(builder, workspace);
                builder.addOrganizePaperView().addOrganizePaperUseCase();
                OrganizePaperViewModel model = field(builder, "organizeViewModel");
                assertTrue(model.getState().getMessage().contains("gene collection"));
                Files.delete(directory.resolve("genes.json"));
                workspace.sessionChanged("Demo");
                workspace.getGeneDataAccess().save(new Gene("recovered", "Recovered", Set.of()));
                Object view = field(builder, "organizeView");
                OrganizePaperController controller = field(view, "controller");
                controller.load();
                assertEquals("Recovered", model.getState().getGeneNames().get("recovered"));
                assertEquals("", model.getState().getMessage());
                workspace.sessionChanged(null);
            } catch (Exception error) {
                throw new AssertionError(error);
            }
        });
    }

    @SuppressWarnings("unchecked")
    private static <T> T field(Object object, String name) throws ReflectiveOperationException {
        Field field = object.getClass().getDeclaredField(name);
        field.setAccessible(true);
        return (T) field.get(object);
    }
}
