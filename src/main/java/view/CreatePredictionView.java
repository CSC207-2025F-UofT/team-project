package view;

import interface_adapter.ViewManagerModel;
import interface_adapter.ViewManagerModelListener;
import interface_adapter.create_prediction.CreatePredictionController;
import interface_adapter.create_prediction.CreatePredictionState;
import interface_adapter.create_prediction.CreatePredictionViewModel;
import interface_adapter.create_prediction.CreatePredictionViewModelListener;
import interface_adapter.dashboard.DashboardViewModel;

import javax.swing.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.sql.Array;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class CreatePredictionView extends JPanel implements ActionListener, CreatePredictionViewModelListener {

    private final CreatePredictionViewModel createPredictionViewModel;
    private final DashboardViewModel dashboardViewModel;
    private final JPanel field = new JPanel();
    private final JTextField titleField;
    private final JTextArea descriptionArea;
    private final JTextField option1Field;
    private final JTextField option2Field;
    private final JScrollPane scrollPane;
    private final JButton confirm;
    private final JButton cancel;
    private CreatePredictionController controller = null;

    public CreatePredictionView(CreatePredictionViewModel createPredictionViewModel, DashboardViewModel dashboardViewModel){
        this.createPredictionViewModel = createPredictionViewModel;
        this.dashboardViewModel = dashboardViewModel;
        this.createPredictionViewModel.addListener(this);
        field.setLayout(new BoxLayout(field, BoxLayout.Y_AXIS));
        titleField = new JTextField(25);
        descriptionArea = new JTextArea(5,25);
        option1Field = new JTextField(25);
        option2Field = new JTextField(25);
        descriptionArea.setLineWrap(true);
        scrollPane = new JScrollPane(descriptionArea);
        confirm = new JButton("Confirm");
        cancel = new JButton("Cancel");

        confirm.addActionListener(e ->{
            List<String> optionList = new ArrayList<>();
            optionList.add(option1Field.getText());
            optionList.add(option2Field.getText());
            controller.execute(
                    titleField.getText(),
                    descriptionArea.getText(),
                    optionList,
                    this.dashboardViewModel.getState().getUsername()

            );
            clearFields();
        });

        cancel.addActionListener(e ->{
            clearFields();
            controller.switchToDashboardView();
        });

        titleField.addKeyListener(new KeyAdapter() {
            public void keyTyped(KeyEvent e) {
                if (titleField.getText().length() >= 75)
                    e.consume();
            }
        });
        option1Field.addKeyListener(new KeyAdapter() {
            public void keyTyped(KeyEvent e) {
                if (option1Field.getText().length() >= 30)
                    e.consume();
            }
        });
        option2Field.addKeyListener(new KeyAdapter() {
            public void keyTyped(KeyEvent e) {
                if (option2Field.getText().length() >= 30)
                    e.consume();
            }
        });

        field.add(new JLabel("Title"));
        field.add(titleField);

        field.add(new JLabel("Description"));
        field.add(scrollPane);

        field.add(new JLabel("Option 1"));
        field.add(option1Field);

        field.add(new JLabel("Option 2"));
        field.add(option2Field);

        JPanel buttons = new JPanel();

        buttons.add(confirm);
        buttons.add(cancel);

        field.add(buttons);

        this.add(field);


    }



    @Override
    public void stateChanged(){

        final CreatePredictionState currentState = createPredictionViewModel.getState();

        if (!Objects.equals(currentState.getPredictionError(), "")){
            JOptionPane.showMessageDialog(this, currentState.getPredictionError());
        }

        setFields(currentState);
    }

    private void setFields(CreatePredictionState state){

    }

    private void clearFields(){
        titleField.setText("");
        descriptionArea.setText("");
        option2Field.setText("");
        option1Field.setText("");
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        System.out.println("Click: " + e);
    }

    public void setCreatePredictionController(CreatePredictionController controller){
        this.controller = controller;
    }
}
