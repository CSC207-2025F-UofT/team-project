
import Database.UserDataAccessObject;
import Database.UserProfileDataAccessObject;
import InterfaceAdapter.SignUp.SignUpController;
import InterfaceAdapter.SignUp.SignUpPresenter;
import InterfaceAdapter.SignUp.SignUpViewModel;
import UseCases.SignUp.SignUpInputBoundary;
import UseCases.SignUp.SignUpInteractor;

import View.MainPage.MainPage;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.net.URL;

// am currently creating visual background + logo!!!
public class Landingpage {

    public static void main(String[] args) {

        //giant frame
        JFrame page = new JFrame();
        page.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        // 1. Load your image into a JLabel
        URL imageUrl = Landingpage.class.getResource("/coffee with coworkers.png");
        JLabel backgroundLabel = new JLabel(new ImageIcon(imageUrl));

        // frame
        JFrame frame = new JFrame();
        frame.setSize(350,200);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        // login
        JPanel login = new JPanel();
        login.setBackground(Color.LIGHT_GRAY);
        login.setLayout(new BoxLayout(login, BoxLayout.Y_AXIS));
        login.setSize(15, 20);

        //username input
        JPanel username = new JPanel();
        username.add(new JLabel("Username:"));
        username.add(new JTextField(10));
        login.add(username);

        //password input
        JPanel password = new JPanel();
        password.add(new JLabel("Password:"));
        password.add(new JPasswordField(10));
        login.add(password);

        //login or signup button
        JPanel buttons = new JPanel();
        JButton signup = new JButton("Sign Up");
        buttons.add(signup);
        JButton loginButton = new JButton("Log In");
        buttons.add(loginButton);
        login.add(buttons);
        frame.add(login);
        signup.addActionListener(e ->{
            openSignup();
            frame.dispose();
        });

        frame.setVisible(true);
    }

    private static void openSignup() {
        SignUpViewModel viewModel = new SignUpViewModel();
        SignUpPresenter presenter = new SignUpPresenter(viewModel);
        SignUpInputBoundary interactor = new SignUpInteractor(
                new UserDataAccessObject(),
                new UserProfileDataAccessObject(),
                presenter
        );
        SignUpController controller = new SignUpController(interactor);

        Signup signupPage = new Signup(controller, viewModel); // Build the view model, presenter, interactor, and controller.
    }

}


