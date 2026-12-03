package view;

import interface_adapter.view_closet.ViewClosetController;
import interface_adapter.view_closet.ViewClosetPresenter;
import interface_adapter.view_closet.ViewClosetViewModel;
import use_case.view_closet.ViewClosetFilter;
import use_case.view_closet.ViewClosetInteractor;

import javax.swing.JFrame;
import javax.swing.SwingUtilities;
import javax.swing.text.View;
import java.util.List;

public class ClosetPreview {

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            ViewClosetViewModel viewModel = new ViewClosetViewModel();
            ClosetView closetView = new ClosetView(viewModel);

            ViewClosetPresenter presenter = new ViewClosetPresenter(viewModel);
            ViewClosetInteractor interactor =
                    new ViewClosetInteractor(() -> List.of(), presenter);
            ViewClosetController controller = new ViewClosetController(interactor);

            closetView.setViewClosetController(controller);
            controller.execute(ViewClosetFilter.ALL);

            JFrame frame = new JFrame("Closet Preview");
            frame.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
            frame.setContentPane(closetView);
            frame.pack();
            frame.setLocationRelativeTo(null);
            frame.setVisible(true);
        });
    }
}