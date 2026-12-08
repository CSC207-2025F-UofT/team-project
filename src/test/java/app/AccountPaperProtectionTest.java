package app;

import data_access.FileGeneDataAccessObject;
import data_access.InMemoryPaperLibraryDataAccess;
import entity.Gene;
import interface_adapter.gene.GeneController;
import interface_adapter.organize_paper.OrganizePaperViewModel;
import interface_adapter.remove_paper.RemovePaperPresenter;
import interface_adapter.remove_paper.RemovePaperViewModel;
import interface_adapter.save_paper.SavePaperPresenter;
import interface_adapter.save_paper.SavePaperViewModel;
import java.awt.Component;
import java.lang.reflect.Field;
import java.nio.file.Path;
import java.util.List;
import java.util.Set;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JList;
import javax.swing.JTabbedPane;
import javax.swing.SwingUtilities;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import use_case.remove_paper.RemovePaperInputData;
import use_case.remove_paper.RemovePaperInteractor;
import use_case.save_paper.SavePaperInputData;
import use_case.save_paper.SavePaperInteractor;
import view.GeneManagementView;

import static app.SwingTestComponents.find;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class AccountPaperProtectionTest {
    @TempDir
    Path directory;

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
            SignedInWorkspace workspace = TeamIntegrationMain.createWorkspace(directory, papers);
            workspace.sessionChanged("A");
            JTabbedPane tabs = find(workspace, JTabbedPane.class,
                    pane -> pane.indexOfTab(OrganizePaperViewModel.VIEW_NAME) >= 0);
            tabs.setSelectedIndex(tabs.indexOfTab(OrganizePaperViewModel.VIEW_NAME));
            Component organizer = tabs.getSelectedComponent();
            find(organizer, JList.class, list -> true).setSelectedIndex(0);
            find(organizer, JCheckBox.class, box -> "Alpha".equals(box.getText())).doClick(0);
            find(organizer, JButton.class, button -> "Add gene tags".equals(button.getText())).doClick(0);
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
    private static void deleteGene(SignedInWorkspace workspace) {
        GeneManagementView management = find(workspace, GeneManagementView.class, view -> true);
        management.detachListeners();
        try {
            Field field = GeneManagementView.class.getDeclaredField("geneController");
            field.setAccessible(true);
            ((GeneController) field.get(management)).deleteGene("g");
        } catch (ReflectiveOperationException error) {
            throw new AssertionError(error);
        }
    }
}
