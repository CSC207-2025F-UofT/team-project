package interface_adapter;

import data_access.CommunitySaveDataAccess;
import entity.CommunityPost;
import entity.User;
import interface_adapter.browse_community.BrowseCommunityController;
import interface_adapter.browse_community.BrowseCommunityPresenter;
import interface_adapter.browse_community.CommunityState;
import interface_adapter.browse_community.CommunityViewModel;
import use_case.browse_community.BrowseCommunityInteractor;
import view.CommunityView;

import javax.swing.*;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class CommunityViewPreview {

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            // Create a dummy ViewModel and State
            CommunityViewModel viewModel = new CommunityViewModel();
            CommunityState state = new CommunityState();

            User dummyUser = new User("1234", "Alex", "email", "1234");
            state.setUser(dummyUser);

            List<CommunityPost> dummyPosts = new ArrayList<>();
            dummyPosts.add(new CommunityPost(
                    "1111",
                    "myProject",
                    "praying emoji",
                    "community_data/projects/123456.csv",
                    new ArrayList<>(Arrays.asList("1234", "user2")),
                    new ArrayList<>(Arrays.asList("nice: nice use case", "awesome: awesome use case")),
                    "user",
                    "username!"
            ));
            dummyPosts.add(new CommunityPost(
                    "2222",
                    "uploaded Porject",
                    "2nd project dummy",
                    "community_data/projects/2222.csv",
                    new ArrayList<>(Arrays.asList("user3")),
                    new ArrayList<>(Arrays.asList("user3name: Clean lines")),
                    "user3",
                    "user3name"
            ));
            dummyPosts.add(new CommunityPost(
                    "3333",
                    "project3",
                    "descrition for project3",
                    "community_data/projects/3333.csv",
                    new ArrayList<>(),
                    new ArrayList<>(),
                    "1234",
                    "Alex"
            ));
            dummyPosts.add(new CommunityPost(
                    "4444",
                    "proecjt4",
                    "",
                    "community_data/projects/4444.csv",
                    new ArrayList<>(Arrays.asList("1234", "user", "1245")),
                    new ArrayList<>(Arrays.asList("username!: getting hard to keep track of")),
                    "user4",
                    "User4name"
            ));

            state.setPosts(dummyPosts);
            viewModel.setState(state);

            // Create the view and trigger initial grid render
            CommunityView communityView = new CommunityView(viewModel);
            CommunitySaveDataAccess dao = new CommunitySaveDataAccess();
            BrowseCommunityPresenter presenter = new BrowseCommunityPresenter(viewModel);
            BrowseCommunityInteractor interactor = new BrowseCommunityInteractor(dao, presenter);
            BrowseCommunityController controller = new BrowseCommunityController(interactor);

            communityView.setBrowseCommunityController(controller);
            viewModel.notifyStateChanged();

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