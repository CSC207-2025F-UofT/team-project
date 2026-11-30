package view;

import interface_adapter.companion.CompanionController;
import interface_adapter.companion.CompanionViewModel;
import java.awt.BorderLayout;
import java.awt.GridLayout;
import java.net.URL;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;

public final class CompanionPanel extends JPanel {
    private static final long serialVersionUID = 1L;
    private final JLabel name = new JLabel();
    private final JLabel progress = new JLabel();
    private final JLabel message = new JLabel();
    private final JTextField nameInput = new JTextField(16);
    private CompanionController controller;

    public CompanionPanel() {
        super(new BorderLayout(8, 8));
        URL image = CompanionPanel.class.getResource("/companion/placeholder.png");
        JLabel portrait = image == null ? new JLabel("Placeholder image unavailable")
                : new JLabel(new ImageIcon(image));
        add(portrait, BorderLayout.WEST);
        JPanel info = new JPanel(new GridLayout(0, 1));
        info.add(name);
        info.add(progress);
        info.add(message);
        info.add(nameInput);
        JButton rename = new JButton("Save name");
        rename.addActionListener(event -> controller.rename(nameInput.getText()));
        info.add(rename);
        JButton interact = new JButton("Interact");
        interact.addActionListener(event -> controller.interact());
        info.add(interact);
        add(info, BorderLayout.CENTER);
    }

    public void setController(CompanionController controller) { this.controller = controller; }

    public void display(CompanionViewModel model) {
        name.setText("Name: " + model.name);
        progress.setText("Progress: " + model.progress + " — " + model.stage);
        message.setText(model.message);
    }
}
