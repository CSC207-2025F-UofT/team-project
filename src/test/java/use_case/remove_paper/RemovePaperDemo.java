package use_case.remove_paper;

import data_access.InMemoryPaperLibraryDataAccess;
import interface_adapter.remove_paper.RemovePaperController;
import interface_adapter.remove_paper.RemovePaperPresenter;
import interface_adapter.remove_paper.RemovePaperViewModel;
import interface_adapter.save_paper.SavePaperPresenter;
import interface_adapter.save_paper.SavePaperViewModel;
import use_case.save_paper.SavePaperInputData;
import use_case.save_paper.SavePaperInteractor;
import view.ViewSavedPapersView;
import interface_adapter.view_saved_papers.ViewSavedPapersViewModel;
import interface_adapter.view_saved_papers.ViewSavedPapersController;
import interface_adapter.view_saved_papers.ViewSavedPapersPresenter;
import use_case.view_saved_papers.ViewSavedPapersInteractor;

import javax.swing.JFrame;
import javax.swing.SwingUtilities;

public class RemovePaperDemo {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            String userId = "demo-user";
            var dao = new InMemoryPaperLibraryDataAccess();
            var save = new SavePaperInteractor(dao,
                    new SavePaperPresenter(new SavePaperViewModel()), userId);
            save.execute(new SavePaperInputData("https://example.com/paper-one"));
            save.execute(new SavePaperInputData("https://example.com/paper-two"));

            var viewModel = new RemovePaperViewModel();
            var controller = new RemovePaperController(
                    new RemovePaperInteractor(dao, new RemovePaperPresenter(viewModel), userId));
            var frame = new JFrame("Personal Paper Library");
            frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            var libraryModel = new ViewSavedPapersViewModel();
            var view = new ViewSavedPapersView(libraryModel);
            var libraryController = new ViewSavedPapersController(new ViewSavedPapersInteractor(
                    dao, new ViewSavedPapersPresenter(libraryModel), userId));
            view.setViewSavedPapersController(libraryController);
            view.connectRemovePaper(controller, viewModel);
            libraryController.execute();
            frame.setContentPane(view);
            frame.setSize(800, 500);
            frame.setLocationRelativeTo(null);
            frame.setVisible(true);
        });
    }
}
