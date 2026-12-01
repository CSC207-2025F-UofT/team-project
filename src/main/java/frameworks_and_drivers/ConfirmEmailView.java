package frameworks_and_drivers;

import interface_adapter.confirm_email.ConfirmEmailViewModelListener;
import interface_adapter.confirm_email.ConfirmEmailViewModel;
import interface_adapter.confirm_email.ConfirmEmailController;

import java.awt.*;
import javax.swing.*;

public class ConfirmEmailView extends JPanel implements ConfirmEmailViewModelListener {
    private final ConfirmEmailViewModel confirmEmailViewModel;
    private ConfirmEmailController confirmEmailController = null;

    private final JTextField codeField = new JTextField();

    private final JButton confirmButton = new JButton("Confirm");
    private final JButton resendCodeButton = new JButton("Resend Code");
    private final JButton cancelButton = new JButton("Cancel");

    public ConfirmEmailView(ConfirmEmailViewModel confirmEmailViewModel) {
        this.confirmEmailViewModel = confirmEmailViewModel;
        confirmEmailViewModel.addListener(this);

        final JLabel title = new JLabel("Confirm Code");
        title.setAlignmentX(Component.CENTER_ALIGNMENT);
        title.setBorder(BorderFactory.createEmptyBorder(150, 0, 75, 0));

        this.add(title);

        this.setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));

        final JLabel instructionLabel1 = new JLabel("Please enter the 6 digit code sent to your email.");
        final JLabel instructionLabel2 = new JLabel("To change your email, please press cancel.");
        final JLabel instructionLabel3 = new JLabel("If you haven't received the code, " +
                "please check your spam folder. If it's still not there, please press resend code.");

        JLabel[] instructionArray = {instructionLabel1, instructionLabel2, instructionLabel3};

        for (JLabel instruction : instructionArray) {
            instruction.setAlignmentX(Component.CENTER_ALIGNMENT);
            instruction.setHorizontalAlignment(SwingConstants.CENTER);

            this.add(instruction);
        }

        this.add(Box.createVerticalStrut(75));

        JPanel codeLabelPanel = new LabelTextPanel(new JLabel("Code: "), codeField);

        this.add(codeLabelPanel);
        this.add(Box.createVerticalStrut(75));

        JPanel buttons = new JPanel();
        buttons.add(confirmButton);
        buttons.add(resendCodeButton);

        this.add(buttons);
        this.add(Box.createVerticalStrut(70));
        this.add(cancelButton);

        Component[] components = this.getComponents();

        for (int i = 1; i < components.length; i++) {
            if (!(components[i] instanceof JLabel)) {
                components[i].setMaximumSize(components[i].getPreferredSize());
            }
            ((JComponent) components[i]).setAlignmentX(Component.CENTER_ALIGNMENT);
        }

        initializeListeners();
    }

    public void setConfirmEmailController(ConfirmEmailController confirmEmailController) {
        this.confirmEmailController = confirmEmailController;
    }

    @Override
    public void stateChanged(){
        ConfirmEmailViewModel.ConfirmEmailViewActions action = confirmEmailViewModel.getAction();
        confirmEmailViewModel.setAction(ConfirmEmailViewModel.ConfirmEmailViewActions.NONE);

        switch(action){
            case MESSAGE:
                JOptionPane.showMessageDialog(this, confirmEmailViewModel.getMessage());
                break;
            case CLEAR_FIELDS:
                clearFields();
                break;
            case NONE:
                break;
        }
    };

    private void clearFields(){
        codeField.setText("");
    }

    private void initializeListeners(){
        confirmButton.addActionListener(e ->{
            confirmEmailController.execute(codeField.getText());
        });

        cancelButton.addActionListener(e ->{
            confirmEmailController.cancel();
        });

        resendCodeButton.addActionListener(e ->{
            confirmEmailController.resendCode();
        });
    }
}
