package app;

import data_access.FileGeneDataAccessObject;
import data_access.InMemoryPaperLibraryDataAccess;
import entity.Gene;
import interface_adapter.gene.GeneController;
import interface_adapter.remove_paper.RemovePaperPresenter;
import interface_adapter.remove_paper.RemovePaperViewModel;
import interface_adapter.save_paper.SavePaperPresenter;
import interface_adapter.save_paper.SavePaperViewModel;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import use_case.remove_paper.RemovePaperInputData;
import use_case.remove_paper.RemovePaperInteractor;
import use_case.save_paper.SavePaperInputData;
import use_case.save_paper.SavePaperInteractor;
import view.GeneManagementView;
import javax.swing.*;
import java.awt.Component;
import java.awt.Container;
import java.lang.reflect.Field;
import java.nio.file.Path;
import java.util.List;
import java.util.Set;
import static org.junit.jupiter.api.Assertions.*;

class AccountPaperProtectionTest {
    @TempDir Path directory;

    @Test
    void taggingAndRemovingAPaperControlsOnlyItsOwnersGeneDeletion() throws Exception {
        Path alice = directory.resolve("profiles/41/genes.json");
        Path bob = directory.resolve("profiles/42/genes.json");
        for (Path file : List.of(alice, bob)) {
            new FileGeneDataAccessObject(file).save(new Gene("g", "Alpha", Set.of()));
        }
        InMemoryPaperLibraryDataAccess papers = new InMemoryPaperLibraryDataAccess();
        String url = "https://example.org/paper";
        new SavePaperInteractor(papers, new SavePaperPresenter(new SavePaperViewModel()), "A")
                .execute(new SavePaperInputData(url));
        SwingUtilities.invokeAndWait(() -> {
            GeneWorkspace workspace = TeamIntegrationMain.createGeneWorkspace(directory, papers);
            workspace.sessionChanged("A");
            JTabbedPane tabs = (JTabbedPane) workspace.getComponentAt(workspace.indexOfTab("Papers"));
            tabs.setSelectedIndex(tabs.indexOfTab("organize paper"));
            Component organizer = tabs.getSelectedComponent();
            find(organizer, JList.class, null).setSelectedIndex(0);
            find(organizer, JCheckBox.class, "Alpha").doClick(0);
            find(organizer, JButton.class, "Add gene tags").doClick(0);
            assertEquals(List.of("g"), papers.loadLibrary("A").getGeneTags(url));
            deleteGene(workspace);
            assertTrue(new FileGeneDataAccessObject(alice).existsById("g"));

            workspace.sessionChanged("B");
            deleteGene(workspace);
            assertFalse(new FileGeneDataAccessObject(bob).existsById("g"));
            workspace.sessionChanged("A");
            new RemovePaperInteractor(papers, new RemovePaperPresenter(new RemovePaperViewModel()), "A")
                    .execute(new RemovePaperInputData(url));
            deleteGene(workspace);
            assertFalse(new FileGeneDataAccessObject(alice).existsById("g"));
        });
    }

    // Call the controller behind the Delete button without opening modal confirmation dialogs.
    private static void deleteGene(GeneWorkspace workspace) {
        GeneManagementView management = (GeneManagementView) workspace.getComponentAt(0);
        management.detachListeners();
        try {
            Field field = GeneManagementView.class.getDeclaredField("geneController");
            field.setAccessible(true);
            ((GeneController) field.get(management)).deleteGene("g");
        } catch (ReflectiveOperationException error) {
            throw new AssertionError(error);
        }
    }

    private static <T extends Component> T find(Component component, Class<T> type, String text) {
        if (type.isInstance(component) && (text == null || text.equals(((AbstractButton) component).getText()))) {
            return type.cast(component);
        }
        if (component instanceof Container) {
            for (Component child : ((Container) component).getComponents()) {
                T result = find(child, type, text);
                if (result != null) return result;
            }
        }
        return null;
    }
}
