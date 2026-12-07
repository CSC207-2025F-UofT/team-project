package app;

import data_access.ArxivPaperDataAccessObject;
import data_access.InMemoryPaperLibraryDataAccess;
import data_access.PubMedDataAccessObject;
import interface_adapter.comments.PaperDetails;
import use_case.comments.CommentDataAccessInterface;
import use_case.comments.CurrentUserProvider;
import interface_adapter.save_paper.SavePaperController;
import interface_adapter.save_paper.SavePaperPresenter;
import interface_adapter.save_paper.SavePaperViewModel;
import interface_adapter.search_paper.SearchPaperController;
import interface_adapter.search_paper.SearchPaperPresenter;
import interface_adapter.search_paper.SearchPaperViewModel;
import use_case.save_paper.SavePaperDataAccessInterface;
import use_case.save_paper.SavePaperInteractor;
import use_case.search_paper.SearchPaperInteractor;
import view.FontScaleManager;
import view.SearchPaperView;

import javax.swing.JFrame;
import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;
import javax.swing.WindowConstants;
import java.util.Arrays;

/**
 * Application entry point wiring the Clean Architecture layers for the Search Paper use case.
 */
public class SearchPaperApp {

    public static SearchPaperView createSearchPaperUseCaseView() {
        return createSearchPaperUseCaseView(new InMemoryPaperLibraryDataAccess(), "demo-user");
    }

    public static SearchPaperView createSearchPaperUseCaseView(
            SavePaperDataAccessInterface libraries, String userId) {
        SearchPaperViewModel viewModel = new SearchPaperViewModel();
        SearchPaperPresenter presenter = new SearchPaperPresenter(viewModel);

        SearchPaperInteractor interactor = new SearchPaperInteractor(
                presenter,
                Arrays.asList(new ArxivPaperDataAccessObject(), new PubMedDataAccessObject()));

        SearchPaperController controller = new SearchPaperController(interactor);
        SearchPaperView view = new SearchPaperView(viewModel, controller);
        SavePaperViewModel saveModel = new SavePaperViewModel();
        view.connectSavePaper(new SavePaperController(new SavePaperInteractor(
                libraries, new SavePaperPresenter(saveModel), userId)), saveModel);
        return view;
    }

    static void connectComments(SearchPaperView view, String workspaceUser,
                                CommentDataAccessInterface comments, CurrentUserProvider session) {
        view.setCommentsNavigator(result -> {
            if (workspaceUser == null || !workspaceUser.equals(session.getCurrentUsername())) {
                return;
            }
            PaperDetails paper = new PaperDetails(result.getLink(), result.getTitle(), result.getPaperAbstract());
            JOptionPane.showMessageDialog(view, CommentsModule.create(comments, session, paper, null),
                    "Comments", JOptionPane.PLAIN_MESSAGE);
        });
    }

    public static void main(String[] args) {
        FontScaleManager.configureNativeMenuBar("Paper Search");

        SwingUtilities.invokeLater(() -> {
            FontScaleManager.installSystemLookAndFeel();

            JFrame frame = new JFrame("Bioinformatics Research Paper Manager - Search");
            frame.setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);

            FontScaleManager fontScaleManager = new FontScaleManager();
            frame.setJMenuBar(fontScaleManager.createMenuBar(frame));
            frame.setContentPane(createSearchPaperUseCaseView());
            frame.pack();
            frame.setLocationRelativeTo(null);
            frame.setVisible(true);
        });
    }
}
