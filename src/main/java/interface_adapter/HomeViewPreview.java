package interface_adapter;

import entity.User;
import interface_adapter.home.HomeState;
import interface_adapter.home.HomeViewModel;
import view.HomeView;

import javax.swing.*;

public class HomeViewPreview {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            // Create a dummy ViewModel and State
            HomeViewModel viewModel = new HomeViewModel();
            HomeState state = new HomeState();
            User user = new User("1", "Alex H", "gmail", "1234");
            state.setUser(user);
            viewModel.setState(state);

            // Create the view
            HomeView homeView = new HomeView(viewModel);

            // Display it
            JFrame frame = new JFrame("Home Preview");
            frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            frame.setSize(1200, 800);
            frame.setLocationRelativeTo(null);
            frame.add(homeView);
            frame.setVisible(true);
        });
    }
}