package view;

import data_access.GeneDataAccessObject;
import data_access.InMemoryPaperLibraryDataAccess;
import entity.Gene;
import entity.PaperLibrary;
import interface_adapter.organize_paper.OrganizePaperController;
import interface_adapter.organize_paper.OrganizePaperPresenter;
import interface_adapter.organize_paper.OrganizePaperViewModel;
import java.awt.Component;
import java.awt.Container;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.SwingUtilities;
import org.junit.jupiter.api.Test;
import use_case.organize_paper.OrganizePaperInteractor;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class OrganizePaperViewTest {
    @Test
    void selectingGenesDoesNotSaveUntilButtonIsClicked() throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            final GeneDataAccessObject genes = new GeneDataAccessObject();
            genes.save(new Gene("g1", "BRCA1", Set.of()));
            genes.save(new Gene("g2", "TP53", Set.of()));
            final InMemoryPaperLibraryDataAccess libraries = new InMemoryPaperLibraryDataAccess();
            final PaperLibrary library = new PaperLibrary();
            library.savePaper("paper-a");
            libraries.saveLibrary("user", library);
            final OrganizePaperViewModel model = new OrganizePaperViewModel();
            final OrganizePaperView view = new OrganizePaperView(model);
            final OrganizePaperController controller = new OrganizePaperController(
                    new OrganizePaperInteractor(libraries, genes, new OrganizePaperPresenter(model), "user"));
            view.setOrganizePaperController(controller);
            controller.load();
            final List<Component> components = descendants(view);
            final JList<?> papers = (JList<?>) components.stream().filter(c -> c instanceof JList).findFirst().get();
            final JButton add = (JButton) components.stream().filter(c -> c instanceof JButton
                    && ((JButton) c).getText().equals("Add gene tags")).findFirst().get();
            assertFalse(add.isEnabled());
            papers.setSelectedIndex(0);
            for (Component component : components) {
                if (component instanceof JCheckBox) {
                    ((JCheckBox) component).setSelected(true);
                }
            }
            assertTrue(library.getGeneTags("paper-a").isEmpty());
            add.doClick();
            assertEquals(List.of("g1", "g2"), library.getGeneTags("paper-a"));
            assertEquals("paper-a", papers.getSelectedValue());
            assertTrue(descendants(view).stream().anyMatch(c -> c instanceof JLabel
                    && ((JLabel) c).getText().equals("Current tags: BRCA1, TP53")));
            library.removePaper("paper-a");
            controller.load();
            assertFalse(add.isEnabled());
            assertEquals(0, papers.getModel().getSize());
        });
    }

    private List<Component> descendants(Container parent) {
        final List<Component> result = new ArrayList<>();
        for (Component component : parent.getComponents()) {
            result.add(component);
            if (component instanceof Container) {
                result.addAll(descendants((Container) component));
            }
        }
        return result;
    }
}
