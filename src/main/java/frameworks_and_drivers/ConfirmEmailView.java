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
    private final JButton cancelButton = new JButton("Cancel");

    public ConfirmEmailView(ConfirmEmailViewModel confirmEmailViewModel) {
        this.confirmEmailViewModel = confirmEmailViewModel;

        final JLabel title = new JLabel("Confirm Code Sent To Email");
        title.setAlignmentX(Component.CENTER_ALIGNMENT);
        title.setBorder(BorderFactory.createEmptyBorder(150, 0, 150, 0));

        this.add(title);

        this.setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));

        JPanel codeLabelPanel = new LabelTextPanel(new JLabel("Code: "), codeField);

        codeLabelPanel.setBorder(BorderFactory.createEmptyBorder(0, 0, 150, 0));

        this.add(codeLabelPanel);

        JPanel buttons = new JPanel();
        buttons.add(confirmButton);
        buttons.add(cancelButton);

        this.add(buttons);

        Component[] components = this.getComponents();

        for (int i = 1; i < components.length; i++) {
            components[i].setMaximumSize(components[i].getPreferredSize());
            ((JComponent) components[i]).setAlignmentX(Component.CENTER_ALIGNMENT);
        }

        initializeListeners();
    }

    public void setConfirmEmailController(ConfirmEmailController confirmEmailController) {
        this.confirmEmailController = confirmEmailController;
    }

    @Override
    public void stateChanged(){

    };

    private void initializeListeners(){
        confirmButton.addActionListener(e ->{
            confirmEmailController.execute(codeField.getText());
        });
    }
}
