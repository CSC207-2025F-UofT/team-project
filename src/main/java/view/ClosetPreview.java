package view;

import interface_adapter.browse_closet.BrowseClosetController;
import interface_adapter.browse_closet.BrowseClosetPresenter;
import interface_adapter.browse_closet.BrowseClosetViewModel;
import use_case.browse_closet.BrowseClosetFilter;
import use_case.browse_closet.BrowseClosetInteractor;

import javax.swing.JFrame;
import javax.swing.SwingUtilities;
import java.util.List;

public class ClosetPreview {

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            BrowseClosetViewModel viewModel = new BrowseClosetViewModel();
            ClosetView closetView = new ClosetView(viewModel);

            BrowseClosetPresenter presenter = new BrowseClosetPresenter(viewModel);
            BrowseClosetInteractor interactor =
                    new BrowseClosetInteractor(() -> List.of(), presenter);
            BrowseClosetController controller = new BrowseClosetController(interactor);

            closetView.setViewClosetController(controller);
            controller.execute(BrowseClosetController.ALL);

            JFrame frame = new JFrame("Closet Preview");
            frame.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
            frame.setContentPane(closetView);
            frame.pack();
            frame.setLocationRelativeTo(null);
            frame.setVisible(true);
        });
    }
}