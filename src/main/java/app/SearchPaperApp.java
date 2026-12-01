package app;

import data_access.ArxivPaperDataAccessObject;
import data_access.PubMedDataAccessObject;
import interface_adapter.search_paper.SearchPaperController;
import interface_adapter.search_paper.SearchPaperPresenter;
import interface_adapter.search_paper.SearchPaperViewModel;
import use_case.search_paper.SearchPaperInteractor;
import view.SearchPaperView;

import javax.swing.JFrame;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import javax.swing.WindowConstants;
import java.util.Arrays;

/**
 * Application entry point wiring the Clean Architecture layers for the Search Paper use case.
 */
public class SearchPaperApp {

    public static SearchPaperView createSearchPaperUseCaseView() {
        return createSearchPaperUseCaseView(new SearchPaperViewModel());
    }

    static SearchPaperView createSearchPaperUseCaseView(SearchPaperViewModel viewModel) {
        SearchPaperPresenter presenter = new SearchPaperPresenter(viewModel);

        SearchPaperInteractor interactor = new SearchPaperInteractor(
                presenter,
                Arrays.asList(new ArxivPaperDataAccessObject(), new PubMedDataAccessObject()));

        SearchPaperController controller = new SearchPaperController(interactor);
        return new SearchPaperView(viewModel, controller);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (Exception ignored) {
                // Fall back to default Swing look and feel.
            }

            JFrame frame = new JFrame("Bioinformatics Research Paper Manager - Search");
            frame.setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);
            frame.setContentPane(createSearchPaperUseCaseView());
            frame.pack();
            frame.setLocationRelativeTo(null);
            frame.setVisible(true);
        });
    }
}
