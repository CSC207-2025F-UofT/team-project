package view;
import ViewManager.ViewManagerModel;
import interface_adapter.Loggedin.LoggedinViewModel;
import interface_adapter.add_productivity.*;


import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

import javax.swing.*;


public class ProductivityInputView extends JPanel implements ActionListener, ProductivityInputViewModelListener{
    private final ProductivityInputViewModel viewModel;
    private AddProductivityController controller;
    private final ViewManagerModel viewManagerModel;
    private final LoggedinViewModel loggedinViewModel;

    // The input fields for the rating
    private final JTextField dateInput = new JTextField(10);
    private final JTextField ratingInput = new JTextField(4);

    // The Buttons to submit or cancel
    private final JButton submit;
    private final JButton cancel;

    // For any error
    private final JLabel dateError = new JLabel();
    private final JLabel ratingError = new JLabel();


    public ProductivityInputView(ProductivityInputViewModel viewModel,
                                 LoggedinViewModel loggedinViewModel, ViewManagerModel viewManagerModel){
        this.viewModel = viewModel;
        this.viewManagerModel = viewManagerModel;
        this.viewModel.addListener(this);
        this.loggedinViewModel = loggedinViewModel;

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
        ratingError.setForeground(Color.RED);

        // Add components to the screen
        this.add(title);
        this.add(date_instructions);
        this.add(dateInfo);
        this.add(dateError);
        this.add(rating_instructions);
        this.add(ratingInfo);
        this.add(ratingError);
        this.add(buttons);
    }

    @Override
    public void actionPerformed(ActionEvent e){
        if (e.getSource().equals(this.submit)){
            // Get the date and rating entered by the user
            String addedDate = dateInput.getText();
            String addedRating = ratingInput.getText();

            // Get the username
            String username = this.loggedinViewModel.getState().getUsername();

            this.controller.execute(username, addedDate, addedRating);

        } else if (e.getSource().equals(this.cancel)){
            this.viewManagerModel.setState(LoggedinViewModel.VIEW_NAME);
            this.viewManagerModel.notifyViewChanged();
        }
    }

    @Override
    public void stateChanged(){
        AddProductivityState state = this.viewModel.getState();

        // set the errors automatically
        dateError.setText(state.getError());
        ratingError.setText(state.getError());

        // get rid of any wrong error text
        if (!state.getError().isEmpty()){
            if (!state.getError().toString().equals("The date you entered is invalid. Please try again!")){
                if (!state.getError().startsWith("You already have added")) {
                    dateError.setText("");
                }
            }  else {
                ratingError.setText("");    // The error text is to do with the date
            }
        }
    }

    public void setController(AddProductivityController controller){
        this.controller = controller;
    }
}
