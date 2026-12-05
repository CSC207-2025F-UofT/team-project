package view;

import java.awt.Font;
import java.awt.Window;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.SwingConstants;
import javax.swing.UIManager;

/** Displays a dish's country, photo when available, and recipe instructions. */
public class DishDetailsDialog extends JDialog {

    /**
     * Builds a recipe window with scrollable instructions and an optional photo.
     *
     * @param owner window that owns the dialog
     * @param dishName recipe title
     * @param country country label to display
     * @param imageUrl recipe photo URL when available
     * @param dishInstruction recipe steps to display
     */
    public DishDetailsDialog(
            Window owner,
            String dishName,
            String country,
            String imageUrl,
            String dishInstruction) {
        super(owner);
        this.setTitle("Dish Details");
        this.setSize(620, 400);
        this.setLayout(null);
        this.setModal(false);

        JLabel nameLabel = new JLabel(dishName);
        nameLabel.setBounds(15, 15, 570, 45);
        nameLabel.setFont(new Font("Arial", Font.BOLD, 15));

        JLabel countryLabel = new JLabel(country);
        countryLabel.setBounds(15, 40, 450, 45);

        if (imageUrl != null && !imageUrl.isBlank()) {
            JLabel imageLabel = new DishImageLabel(imageUrl, 270, 240);
            imageLabel.setBounds(15, 90, 270, 240);
            this.add(imageLabel);
        }

        JScrollPane instructionScrollPane = new JScrollPane(instructionText(dishInstruction));

        instructionScrollPane.setBounds(300, 90, 300, 250);
        JLabel instructionTitle = new JLabel("Instructions");
        instructionTitle.setFont(new Font("Arial", Font.BOLD, 14));
        instructionTitle.setVerticalAlignment(SwingConstants.TOP);
        instructionTitle.setBounds(300, 60, 100, 50);
        this.add(nameLabel);
        this.add(countryLabel);
        this.add(instructionTitle);
        this.add(instructionScrollPane);

        setLocationRelativeTo(owner);
        setDefaultCloseOperation(JDialog.DISPOSE_ON_CLOSE);
    }

    /**
     * Normalizes recipe line endings and lays out the instructions for reading.
     *
     * @param recipe recipe instructions, possibly null
     * @return a read-only, wrapping text area
     */
    static JTextArea instructionText(String recipe) {
        String text = recipe == null ? "" : recipe.replace("\r\n", "\n").replace('\r', '\n');
        JTextArea instructions = new JTextArea(text);
        instructions.setEditable(false);
        instructions.setLineWrap(true);
        instructions.setWrapStyleWord(true);
        instructions.setFont(UIManager.getFont("Label.font"));
        instructions.setCaretPosition(0);
        return instructions;
    }
}
