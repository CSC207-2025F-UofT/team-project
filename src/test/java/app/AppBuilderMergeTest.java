package app;

import data_access.InMemoryPaperLibraryDataAccess;
import entity.Gene;
import entity.PaperLibrary;
import interface_adapter.gene.GeneController;
import interface_adapter.organize_paper.OrganizePaperController;
import interface_adapter.organize_paper.OrganizePaperViewModel;
import interface_adapter.view_saved_papers.ViewSavedPapersViewModel;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import view.GeneManagementView;
import view.SearchPaperView;

import javax.swing.JTabbedPane;
import javax.swing.SwingUtilities;
import java.lang.reflect.Field;
import java.nio.file.Path;
import java.nio.file.Files;
import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class AppBuilderMergeTest {
    @TempDir Path directory;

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
