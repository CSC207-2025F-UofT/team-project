package interface_adapter;

import data_access.CommunitySaveDataAccess;
import data_access.SavedProjectsDataAccess;
import entity.Drawing;
import entity.Project;
import entity.Stroke;
import entity.User;
import interface_adapter.browse_community.BrowseCommunityController;
import interface_adapter.browse_community.BrowseCommunityPresenter;
import interface_adapter.browse_community.CommunityState;
import interface_adapter.browse_community.CommunityViewModel;
import interface_adapter.canvas.CanvasViewModel;
import interface_adapter.publish_project.PublishProjectController;
import interface_adapter.publish_project.PublishProjectPresenter;
import use_case.browse_community.BrowseCommunityInteractor;
import use_case.publish_project.PublishProjectInteractor;
import view.CommunityView;

import javax.swing.*;

public class CommunityViewPreview {

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            CommunitySaveDataAccess communityDao = new CommunitySaveDataAccess();
            SavedProjectsDataAccess localDao = new SavedProjectsDataAccess();

            // make 10 demo projects
            for (int i = 0; i < 17; i++) {
                Project testProject = new Project(i + " drawing", "test" + i);
                Drawing drawing = new Drawing("Layer 1");
                Stroke stroke = new Stroke("#FF0000", 8.0);
                stroke.addPoint(i * 10, i * 10);
                stroke.addPoint(i * 10 + 300, i * 10 + 200);
                stroke.addPoint(i * 10 + 150, i * 10 + 350);
                drawing.addStroke(stroke);
                testProject.getCanvas().addLayer(drawing);
                localDao.saveProject(testProject);

                PublishProjectInteractor publishInteractor = new PublishProjectInteractor(
                        localDao, communityDao, new PublishProjectPresenter(new CanvasViewModel())
                );
                PublishProjectController publishController = new PublishProjectController(publishInteractor);
                publishController.execute(testProject.getId(), testProject.getName(), "testing prays", "1351", "Alex");
            }

            CommunityViewModel viewModel = new CommunityViewModel();
            CommunityState state = new CommunityState();
            state.setUser(new User("1351", "Alex", "email", "1234"));
            viewModel.setState(state);

            CommunityView communityView = new CommunityView(viewModel);
            BrowseCommunityPresenter presenter = new BrowseCommunityPresenter(viewModel);
            BrowseCommunityInteractor interactor = new BrowseCommunityInteractor(communityDao, presenter);
            BrowseCommunityController controller = new BrowseCommunityController(interactor);

            communityView.setBrowseCommunityController(controller);
            controller.loadCommunity();

            // Display it
            JFrame frame = new JFrame("Community Preview");
            frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            frame.setSize(1200, 800);
            frame.setLocationRelativeTo(null);
            frame.add(communityView);
            frame.setVisible(true);
        });
    }
}