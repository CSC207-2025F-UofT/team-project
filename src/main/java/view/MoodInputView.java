package view;
import ViewManager.ViewManagerModel;
import interface_adapter.Loggedin.LoggedinViewModel;
import interface_adapter.add_mood.*;

import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

import javax.swing.*;


public class MoodInputView extends JPanel implements ActionListener, MoodInputViewModelListener {

    private final MoodInputViewModel viewModel;
    private AddMoodController controller;

    // The date part of the input and it's error message
    private JLabel dateError = new JLabel();
    private final JTextField dateInput = new JTextField(10);


    // They will be inputting their mood from a dropdown menu
    private final JComboBox<String> moodOptions;
    private final JButton submit;
    private final JButton cancel;
    private final String[] moods = {"Happy", "Sad", "Angry", "Anxious", "Calm", "Tired", "Excited"};   // for selection
    private final LoggedinViewModel loggedinViewModel;
    private final ViewManagerModel viewManagerModel;

    public MoodInputView(MoodInputViewModel moodInputViewModel,
                         LoggedinViewModel loggedinViewModel, ViewManagerModel viewManagerModel) {
        this.viewModel = moodInputViewModel;
        this.viewManagerModel = viewManagerModel;
        this.loggedinViewModel= loggedinViewModel;

        // Title and instructions
        JLabel title = new JLabel("Mood Selection Page");
        title.setFont(new Font("Arial", Font.BOLD, 24));
        title.setAlignmentX(Component.CENTER_ALIGNMENT);
        title.setHorizontalAlignment(SwingConstants.CENTER);
        JLabel mood_title = new JLabel("Mood");
        mood_title.setFont(new Font("Arial", Font.BOLD, 16));
        mood_title.setAlignmentX(SwingConstants.LEFT);

        JLabel mood_instructions = new JLabel(
                "Please select the mood that best describes your overall for your chosen date"
        );
        mood_instructions.setHorizontalAlignment(0);
        mood_instructions.setAlignmentX(Component.LEFT_ALIGNMENT);
        mood_instructions.setFont(new Font("Arial", Font.ITALIC, 11));

        JLabel date_title = new JLabel("Date");
        date_title.setFont(new Font("Arial", Font.BOLD, 16));
        date_title.setAlignmentX(0);
        JLabel date_instructions = new JLabel(
                "Please enter in the format of DD/MM/YYYY (e.g. 01/02/2026 for February 1st, 2026)"
        );
        date_instructions.setFont(new Font("Arial", Font.ITALIC, 11));
        date_instructions.setAlignmentX(Component.LEFT_ALIGNMENT);
        date_instructions.setHorizontalAlignment(0);

        // Error messages
        dateError.setForeground(Color.RED);

        // The date input part
        final JPanel dateInfo = new JPanel();
        dateInfo.add(new JLabel("Date (DD/MM/YYYY): "));
        dateInfo.add(this.dateInput);

        // Mood options in the dropdown menu
        this.moodOptions = new JComboBox<>(moods);

        // Buttons
        final JPanel buttons = new JPanel();

        this.submit = new JButton("Submit");
        this.cancel = new JButton("Cancel");

        buttons.add(this.submit);
        buttons.add(this.cancel);

        // Button listeners
        this.submit.addActionListener(this);
        this.cancel.addActionListener(this);

        // Add the components to the screen
        this.setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
        this.add(title);
        this.add(date_title);
        this.add(date_instructions);
        this.add(dateInfo);
        this.add(dateError);
        this.add(mood_title);
        this.add(mood_instructions);
        this.add(moodOptions);
        this.add(buttons);
    }

    @Override
    public void stateChanged(){
        AddMoodState state = this.viewModel.getState();

        this.dateError = new JLabel(state.getError());
    }

    @Override
    public void actionPerformed(ActionEvent e) {

        if (e.getSource().equals(submit)) {

            // Get the users date
            String addedDate = dateInput.getText();

            // Retrieve the user's selected mood
            String selectedMood =
                    (String) moodOptions.getSelectedItem();

            // Get the username
            String username = this.loggedinViewModel.getState().getUsername();
            this.controller.execute(username, addedDate, selectedMood);

        } else if (e.getSource().equals(cancel)) {
            this.viewManagerModel.setState(LoggedinViewModel.VIEW_NAME);
            this.viewManagerModel.notifyViewChanged();
        }
    }

    public void setController(AddMoodController controller){
        this.controller = controller;
    }
}
