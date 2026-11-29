package view.add_productivity_views;
import ViewManager.ViewManagerModel;
import interface_adapter.Loggedin.LoggedinViewModel;
import interface_adapter.add_productivity.*;


import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

import javax.swing.*;


public class ProductivityInputView extends JPanel implements ActionListener, ProductivityInputViewModelListener{
    private final ProductivityInputViewModel viewModel;
    private final AddProductivityController controller;
    private final ViewManagerModel viewManagerModel;

    // The input fields for the rating
    private final JTextField dateInput = new JTextField(10);
    private final JTextField ratingInput = new JTextField(4);
    private final String username;

    // The Buttons to submit or cancel
    private final JButton submit;
    private final JButton cancel;

    // For any error
    private final JLabel dateError = new JLabel();


    public ProductivityInputView(ProductivityInputViewModel viewModel, AddProductivityController controller,
                                 LoggedinViewModel loggedinViewModel, ViewManagerModel viewManagerModel){
        this.viewModel = viewModel;
        this.controller = controller;
        this.viewManagerModel = viewManagerModel;
        this.viewModel.addListener(this);
        this.username = loggedinViewModel.getState().getUsername();

        // Update the state
        AddProductivityState state = this.viewModel.getState();
        state.setUsername(this.username);
        this.viewModel.setProductivityState(state);

        // Title and instructions as usual
        final JLabel title = new JLabel("Add Your Productivity Rating");

        final JLabel date_instructions = new JLabel("Please enter in the format of DD/MM/YYYY (e.g. 01/02/2026 for " +
                "February 1st, 2026)");
        final JLabel rating_instructions = new JLabel("Please enter your productivity rating as a number between 1 " +
                "and 10 (e.g. 5.4)");

        // Getting the date
        final JPanel dateInfo = new JPanel();
        dateInfo.add(new JLabel("Date (DD/MM/YYYY): "));
        dateInfo.add(this.dateInput);

        // Getting the productivity
        final JPanel ratingInfo = new JPanel();
        ratingInfo.add(new JLabel("Rating: "));
        ratingInfo.add(this.ratingInput);

        // Buttons
        final JPanel buttons = new JPanel();
        this.submit = new JButton("Submit");
        this.cancel = new JButton("Cancel");
        buttons.add(this.submit);
        buttons.add(this.cancel);

        // Button listeners
        this.submit.addActionListener(this);
        this.cancel.addActionListener(this);

        // Error messages
        dateError.setForeground(Color.RED);

        // Add components to the screen
        this.add(title);
        this.add(date_instructions);
        this.add(rating_instructions);
        this.add(dateError);
        this.add(buttons);
        this.add(ratingInfo);
        this.add(dateInfo);
    }

    @Override
    public void actionPerformed(ActionEvent e){
        if (e.getSource().equals(this.submit)){
            // Get the date and rating entered by the user
            String addedDate = dateInput.getText();
            String addedRating = ratingInput.getText();

            this.controller.execute(this.username, addedDate, addedRating);

        } else if (e.getSource().equals(this.cancel)){
            this.viewManagerModel.setState(LoggedinViewModel.VIEW_NAME);
            this.viewManagerModel.notifyViewChanged();
        }
    }

    @Override
    public void stateChanged(){
        AddProductivityState state = this.viewModel.getState();

        dateError.setText(state.getError());
    }
}
