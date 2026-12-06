//package view;
//
//import data_access.CommunitySaveDataAccess;
//import entity.User;
//import interface_adapter.ViewManagerModel;
//import interface_adapter.browse_community.BrowseCommunityController;
//import interface_adapter.browse_community.BrowseCommunityPresenter;
//import interface_adapter.browse_community.CommunityViewModel;
//import use_case.authentication.UserSession;
//import use_case.browse_community.BrowseCommunityInteractor;
//
//import javax.swing.*;
//
//public class CommunityViewPreview {
//    public static void main(String[] args) {
//        SwingUtilities.invokeLater(() -> {
//            CommunityViewModel communityViewModel = new CommunityViewModel();
//            User user = new User("1351", "Alex", "email", "1234");
//            UserSession userSession = new InMemoryUserSession();
//            userSession.setCurrentUser(user);
//            communityViewModel.getState().setUser(user);
//
//            // community view
//            CommunitySaveDataAccess communityDAO = new CommunitySaveDataAccess();
//            BrowseCommunityPresenter presenter = new BrowseCommunityPresenter(communityViewModel);
//            BrowseCommunityInteractor interactor = new BrowseCommunityInteractor(communityDAO, presenter, userSession);
//            BrowseCommunityController controller = new BrowseCommunityController(interactor);
//
//            CommunityView communityView = new CommunityView(communityViewModel);
//            communityView.setBrowseCommunityController(controller);
//            communityView.setViewManagerModel(new ViewManagerModel());
//
//            // load posts
//            controller.loadCommunity();
//
//            // display it
//            JFrame frame = new JFrame("Community View Preview");
//            frame.setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);
//            frame.setSize(900, 650);
//            frame.setLocationRelativeTo(null);
//            frame.setContentPane(communityView);
//            frame.setVisible(true);
//        });
//    }
//}