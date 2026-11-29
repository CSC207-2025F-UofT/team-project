package view.add_mood_views;
import ViewManager.ViewManager;
import ViewManager.ViewManagerModel;
import interface_adapter.Loggedin.LoggedinViewModel;
import interface_adapter.add_mood.*;
import view.LabelTextPanel;
import view.LoggedinView;

import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

import javax.swing.*;


public class MoodInputView extends JPanel implements ActionListener {

    private final MoodInputViewModel viewModel;
    private final AddMoodController controller;

    // The date part of the input and it's error message
    private final JLabel dateError = new JLabel();
    private final JTextField dateInput = new JTextField(10);


    // They will be inputting their mood from a dropdown menu
    private final JComboBox<String> moodOptions;
    private final JButton submit;
    private final JButton cancel;
    private final String[] moods = {"Happy", "Sad", "Angry", "Anxious", "Calm", "Tired", "Excited"};   // for selection
    private final String username;
    private final ViewManagerModel viewManagerModel;

    public MoodInputView(MoodInputViewModel moodInputViewModel, AddMoodController controller,
                         LoggedinViewModel loggedinViewModel, ViewManagerModel viewManagerModel) {
        this.viewModel = moodInputViewModel;
        this.controller = controller;
        this.viewManagerModel = viewManagerModel;

        // Add the username to the AddMoodView
        this.username = loggedinViewModel.getState().getUsername();
        AddMoodState state = this.viewModel.getState();
        state.setUsername(this.username);
        this.viewModel.setMoodState(state);

        // Title and instructions
        JLabel title = new JLabel("Mood Selection Page");
        JLabel mood_instructions = new JLabel(
                "Please select the mood that best describes your overall for your chosen date"
        );
        JLabel date_instructions = new JLabel(
                "Please enter in the format of DD/MM/YYYY (e.g. 01/02/2026 for February 1st, 2026)"
        );

        // Error messages
        dateError.setForeground(Color.RED);

        // The date input part
        final LabelTextPanel dateInfo = new LabelTextPanel(
                new JLabel("Date (DD/MM/YYYY): "), dateInput);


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
        this.add(title);
        this.add(mood_instructions);
        this.add(date_instructions);
        this.add(moodOptions);
        this.add(buttons);
    }

    @Override
    public void actionPerformed(ActionEvent e) {

        if (e.getSource().equals(submit)) {

            // Get the users date
            String addedDate = dateInput.getText();

            // Retrieve the user's selected mood
            String selectedMood =
                    (String) moodOptions.getSelectedItem();

            this.controller.execute(this.username, addedDate, selectedMood);

        } else if (e.getSource().equals(cancel)) {
            this.viewManagerModel.setState(LoggedinViewModel.VIEW_NAME);
            this.viewManagerModel.notifyViewChanged();
        }
    }
}
