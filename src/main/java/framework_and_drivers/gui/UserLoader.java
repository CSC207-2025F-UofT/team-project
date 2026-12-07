package framework_and_drivers.GUI;

import interface_adapters.load.load_user.LoadUserController;
import interface_adapters.load.month_list.MonthListViewModel;
import interface_adapters.load.month_list.MonthListViewModelListener;

import javax.swing.*;
import java.awt.*;

public class UserLoader extends JPanel implements MonthListViewModelListener {
    private final JLabel userNotFoundWarning;
    private final JLabel sourceLabel;
    private final JTextField userInput;
    private final MonthListViewModel viewModel;
    private LoadUserController controller;

    public UserLoader(MonthListViewModel viewModel) {
        this.viewModel = viewModel;
        this.controller = null;
        viewModel.addListener(this);

        setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
        setBackground(viewModel.getState().getBackground());

        JLabel usernameInfo = new JLabel("Chess.com Username");
        usernameInfo.setAlignmentX(Component.LEFT_ALIGNMENT);
        usernameInfo.setFont(viewModel.getState().getFont());
        usernameInfo.setForeground(Color.WHITE);


        // Username input bar
        userInput = new JTextField();
        userInput.setMaximumSize(new Dimension(Integer.MAX_VALUE, 32));
        userInput.setPreferredSize(new Dimension(200, 32));
        userInput.setBackground(new Color(65, 75, 78));
        userInput.setForeground(Color.WHITE);
        userInput.setCaretColor(Color.WHITE);
        userInput.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(90, 100, 103)),
                BorderFactory.createEmptyBorder(5, 8, 5, 8)
        ));
        userInput.setAlignmentX(Component.LEFT_ALIGNMENT);

        // No user found warning
        userNotFoundWarning = new JLabel("User not found");
        userNotFoundWarning.setForeground(viewModel.getState().getWarningColor());
        userNotFoundWarning.setAlignmentX(Component.LEFT_ALIGNMENT);
        userNotFoundWarning.setVisible(false);
        userNotFoundWarning.setBackground(viewModel.getState().getBackground());

        // Says whether the games were loaded from disk or downloaded and saved
        sourceLabel = new JLabel(" ");
        sourceLabel.setForeground(new Color(150, 200, 150));
        sourceLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        JButton enterUser = new JButton("Load Archives");
        enterUser.setAlignmentX(Component.LEFT_ALIGNMENT);
        enterUser.setMaximumSize(new Dimension(Integer.MAX_VALUE, 35));

        add(usernameInfo);
        add(Box.createVerticalStrut(8));
        add(userInput);
        add(Box.createVerticalStrut(10));
        add(enterUser);
        add(userNotFoundWarning);
        add(sourceLabel);

        enterUser.addActionListener(e -> {
            controller.accept(this.getUsername());
        });
    }

    public void setController(LoadUserController controller) {
        this.controller = controller;
    }

    private String getUsername() {
        return userInput.getText();
    }

    public void showNoUserFoundWarning() {
        userNotFoundWarning.setVisible(true);
    }

    public void hideNoUserFoundWarning() {
        userNotFoundWarning.setVisible(false);
    }

    @Override
    public void monthListChanged() {
        if (viewModel.getState().isFailFlag()) {
            showNoUserFoundWarning();
        } else {
            hideNoUserFoundWarning();
            // Shows the username when a user is loaded automatically at startup
            userInput.setText(viewModel.getState().getUsername());
        }
        String message = viewModel.getState().getSourceMessage();
        sourceLabel.setText(message.isEmpty() ? " " : message);
    }
}
