package framework_and_drivers.gui;

import interface_adapters.load.load_user.LoadUserController;
import interface_adapters.load.load_user.LoadUserViewModel;
import interface_adapters.load.load_user.LoadUserViewModelListener;

import javax.swing.*;
import java.awt.*;

public class UserLoader extends JPanel implements LoadUserViewModelListener {
    private final JLabel message;
    private final JTextField userInput;
    private final LoadUserViewModel viewModel;
    private LoadUserController controller;

    public UserLoader(LoadUserViewModel viewModel) {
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

        // Says whether the games were loaded from disk or downloaded and saved
        message = new JLabel(" ");
        message.setForeground(new Color(150, 200, 150));
        message.setAlignmentX(Component.LEFT_ALIGNMENT);

        JButton enterUser = new JButton("Load Archives");
        enterUser.setAlignmentX(Component.LEFT_ALIGNMENT);
        enterUser.setMaximumSize(new Dimension(Integer.MAX_VALUE, 35));

        add(usernameInfo);
        add(Box.createVerticalStrut(8));
        add(userInput);
        add(Box.createVerticalStrut(10));
        add(enterUser);
        add(message);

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

    @Override
    public void userLoaded() {
        String outputMessage = viewModel.getState().getMessage();
        if (viewModel.getState().isFailFlag()) {
            // TODO: swap out for viewmodel stuff
            message.setForeground(Color.red);
        } else if(viewModel.getState().isSameUser()){
            message.setForeground(Color.yellow);
        } else {
            message.setForeground(Color.green);
            // Shows the username when a user is loaded automatically at startup
            userInput.setText(viewModel.getState().getUsername());
        }
        this.message.setText(outputMessage.isEmpty() ? " " : outputMessage);
    }
}
