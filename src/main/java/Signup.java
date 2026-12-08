import javax.swing.*;
import java.awt.*;
import java.io.File;

import InterfaceAdapter.SignUp.SignUpController;
import InterfaceAdapter.SignUp.SignUpState;
import InterfaceAdapter.SignUp.SignUpViewModel;
import InterfaceAdapter.ViewModelListener;
import UseCases.SignUp.SignUpInputBoundary;
import View.Questionaire.QuestionnaireView;

public class Signup implements ViewModelListener {
    private SignUpController controller;
    private final SignUpViewModel viewModel;
    private final JFrame frame = new JFrame();
    private final JLabel errorLabel = new JLabel(" ");
    private boolean navigationHandled;

    public Signup(SignUpController controller, SignUpViewModel viewModel) {
        this.controller = controller;
        this.viewModel = viewModel;
        viewModel.addListener(this);

        JFrame frame = new JFrame();
        frame.setSize(350, 200);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        JPanel signup = new JPanel();
        signup.setBackground(Color.BLUE);
        signup.setLayout(new BoxLayout(signup, BoxLayout.Y_AXIS));
        signup.setSize(15, 20);

        //username input
        JPanel username = new JPanel();
        username.add(new JLabel("Username:"));
        JTextField newUsername = new JTextField(10);
        username.add(newUsername);
        signup.add(username);

        //password input
        JPanel password = new JPanel();
        password.add(new JLabel("Password:"));
        JTextField passwordInput = new JTextField(10);
        password.add(passwordInput);
        signup.add(password);

        // confirm password
        JPanel confirm_password = new JPanel();
        confirm_password.add(new JLabel("Confirm Password:"));
        JTextField confirmPassword = new JTextField(10);
        confirm_password.add(confirmPassword);
        signup.add(confirm_password);

        //firstname
        JPanel firstName = new JPanel();
        firstName.add(new JLabel("First Name:"));
        JTextField firstNameInput = new JTextField(15);
        firstName.add(firstNameInput);
        signup.add(firstName);

        //lastname
        JPanel lastName = new JPanel();
        lastName.add(new JLabel("Last Name:"));
        JTextField lastNameInput = new JTextField(15);
        lastName.add(lastNameInput);
        signup.add(lastName);

        //age
        JPanel panel1 = new JPanel();
        JLabel age = new JLabel("age");
        JTextField age_input = new JTextField(5);
        panel1.add(age);
        panel1.add(age_input);
        signup.add(panel1);

        //department
        JPanel panel2 = new JPanel();
        JLabel dpmt = new JLabel("Department");
        String[] departments = {"HR", "Admin", "Tech Support", "Consulting", "Legal"};
        JComboBox<String> dpmt_types = new JComboBox<>(departments);
        panel2.add(dpmt);
        panel2.add(dpmt_types);
        signup.add(panel2);

        JPanel panel3 = new JPanel();
        JLabel gender = new JLabel("Gender");
        String[] genders = {"Male", "Female", "Non-Binary", "Other"};
        JComboBox<String> choose_gender = new JComboBox<>(genders);
        panel3.add(gender);
        panel3.add(choose_gender);
        signup.add(panel3);

        JPanel panel4 = new JPanel();
        panel4.add(new JLabel("Tell us about yourself!"));
        JTextArea biography = new JTextArea(5, 20);
        panel4.add(biography);
        signup.add(panel4);

        JPanel panel5 = new JPanel();
        panel5.add(new JLabel("Contact Information:"));
        JTextField contact = new JTextField(20);
        panel5.add(contact);
        signup.add(panel5);

        JPanel panel6 = new JPanel();
        JButton uploadButton = new JButton("Upload Profile Picture");
        panel6.add(uploadButton);
        signup.add(panel6);
        uploadButton.addActionListener(e -> {
            JFileChooser photo = new JFileChooser();
            if (photo.showOpenDialog(uploadButton) == JFileChooser.APPROVE_OPTION) {
                File file = photo.getSelectedFile();
                String selectedAvatarPath = file.getAbsolutePath();

                ImageIcon icon = new ImageIcon((String) selectedAvatarPath);
            }
        });

        frame.add(signup);

        //login or signup button
        JPanel buttons = new JPanel();
        JButton signup_button = new JButton("Sign Up");
        buttons.add(signup_button);
        signup.add(buttons);

        signup_button.addActionListener(a -> {
            controller.execute(newUsername.getText(), passwordInput.getText(), confirmPassword.getText(),
                    firstNameInput.getText(), lastNameInput.getText(), Integer.parseInt(age_input.getText()),
                    dpmt_types.getName(), choose_gender.getName(), biography.getText(),
                    contact.getText(), uploadButton.getActionCommand());
            frame.dispose();
        });

        frame.add(new JScrollPane(signup));


        ImageIcon logo = new ImageIcon("src/main/java/templogo.png");
        //JPanel panel = new JPanel(logo);
        // frame.add(panel);

        frame.setVisible(true);

    }

    @Override
    public void stateChanged() {
        SwingUtilities.invokeLater(() -> {
            SignUpState state = viewModel.getState();
            errorLabel.setText(state.getErrorMessage() == null
                    ? " "
                    : state.getErrorMessage());

            if (!navigationHandled
                    && SignUpViewModel.JOIN_ORGANIZATION_VIEW_NAME
                    .equals(state.getNextViewName())) {
                navigationHandled = true;
                frame.dispose();
                new QuestionnaireView();
            }
        });
    }
}

