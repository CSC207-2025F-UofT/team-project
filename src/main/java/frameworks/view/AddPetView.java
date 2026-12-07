package frameworks.view;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Image;
import java.awt.Insets;
import java.beans.PropertyChangeEvent;
import java.beans.PropertyChangeListener;
import java.io.File;

import javax.swing.BorderFactory;
import javax.swing.JComponent;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JFileChooser;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.filechooser.FileNameExtensionFilter;

import interface_adapter.add_pet.AddPetController;
import interface_adapter.add_pet.AddPetState;
import interface_adapter.add_pet.AddPetViewModel;
import interface_adapter.logged_in.LoggedInViewModel;
import interface_adapter.navigation.NavigationController;

/**
 * "Add a pet" screen for the admin.
 *
 * <p>Layout (everything centered in the window, same style as login/signup):</p>
 * <pre>
 *                 Add a Pet
 *        Fill in the details and add a photo
 *
 *   +-----------+    Pet ID       [__________]
 *   |   photo   |    Name         [__________]
 *   |  preview  |    Breed        [__________]
 *   +-----------+    Gender       [__________]
 *  [Choose photo]    Age (years)  [__________]
 *                    Weight (kg)  [__________]
 *                                 [x] Vaccinated
 *
 *              (error / success message)
 *              [        Add Pet         ]
 *                       Back
 * </pre>
 */
public class AddPetView extends JPanel implements PropertyChangeListener {
    private static final String CHOOSE_GENDER = "-- choose --";
    private static final int PREVIEW_SIZE = 180;
    private static final int FIELD_WIDTH = 240;
    private static final int FIELD_HEIGHT = 32;
    private static final int COLUMN_GAP = 40;
    private static final Color PREVIEW_BORDER = new Color(200, 200, 200);

    private final JTextField petIdField = new JTextField();
    private final JTextField nameField = new JTextField();
    private final JTextField breedField = new JTextField();
    private final JComboBox<String> genderBox = new JComboBox<>(new String[] {CHOOSE_GENDER, "Male", "Female"});
    private final JCheckBox vaccinatedBox = new JCheckBox("Vaccinated");
    private final JTextField ageField = new JTextField();
    private final JTextField weightField = new JTextField();
    private final JLabel imagePreview = new JLabel("No photo yet", SwingConstants.CENTER);
    private final JLabel messageLabel = FormUtils.messageLabel();
    private String imagePath = "";

    public AddPetView(AddPetViewModel viewModel,
                      AddPetController controller,
                      NavigationController navigationController) {
        setLayout(new BorderLayout());
        setName(AddPetViewModel.VIEW_NAME);
        viewModel.addPropertyChangeListener(this);

        imagePreview.setPreferredSize(new Dimension(PREVIEW_SIZE, PREVIEW_SIZE));
        imagePreview.setMinimumSize(new Dimension(PREVIEW_SIZE, PREVIEW_SIZE));
        imagePreview.setBorder(BorderFactory.createLineBorder(PREVIEW_BORDER));
        imagePreview.setForeground(Color.GRAY);
        imagePreview.setFont(FormUtils.AUTH_SMALL_FONT);

        final JButton chooseImageButton = FormUtils.secondaryButton("Choose photo...");
        final JButton addButton = FormUtils.primaryButton("Add Pet");
        final JButton backButton = FormUtils.linkButton("Back");

        chooseImageButton.addActionListener(e -> chooseImage());
        addButton.addActionListener(e -> controller.execute(
                petIdField.getText(),
                nameField.getText(),
                breedField.getText(),
                CHOOSE_GENDER.equals(genderBox.getSelectedItem()) ? "" : (String) genderBox.getSelectedItem(),
                vaccinatedBox.isSelected(),
                ageField.getText(),
                weightField.getText(),
                imagePath));
        backButton.addActionListener(e -> {
            clearForm();
            messageLabel.setText(" ");
            navigationController.goTo(LoggedInViewModel.VIEW_NAME);
        });

        // Two columns side by side: photo on the left, details on the right.
        final JPanel columns = new JPanel(new FlowLayout(FlowLayout.CENTER, COLUMN_GAP, 0));
        columns.add(photoColumn(chooseImageButton));
        columns.add(detailsGrid());
        columns.setAlignmentX(Component.CENTER_ALIGNMENT);
        columns.setMaximumSize(columns.getPreferredSize());

        messageLabel.setFont(FormUtils.AUTH_SMALL_FONT);
        messageLabel.setHorizontalAlignment(SwingConstants.CENTER);
        messageLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        final JPanel form = FormUtils.authForm();
        form.add(FormUtils.authTitle("Add a Pet"));
        form.add(FormUtils.gap(6));
        form.add(FormUtils.authSubtitle("Fill in the details and add a photo"));
        form.add(FormUtils.gap(24));
        form.add(columns);
        form.add(FormUtils.gap(20));
        form.add(messageLabel);
        form.add(FormUtils.gap(8));
        form.add(addButton);
        form.add(FormUtils.gap(6));
        form.add(backButton);

        final JScrollPane scroll = new JScrollPane(FormUtils.centerOnPage(form));
        scroll.setBorder(null);
        add(scroll, BorderLayout.CENTER);
    }

    /** Photo preview with the "Choose photo" button centered under it. */
    private JPanel photoColumn(JButton chooseImageButton) {
        final JPanel column = new JPanel();
        column.setLayout(new javax.swing.BoxLayout(column, javax.swing.BoxLayout.Y_AXIS));
        imagePreview.setAlignmentX(Component.CENTER_ALIGNMENT);
        imagePreview.setMaximumSize(new Dimension(PREVIEW_SIZE, PREVIEW_SIZE));
        column.add(imagePreview);
        column.add(FormUtils.gap(10));
        column.add(chooseImageButton);
        return column;
    }

    /** Labels in one column (right-aligned), fields in another, all fields the same width. */
    private JPanel detailsGrid() {
        final JPanel grid = new JPanel(new GridBagLayout());
        final JComponent[] fields = {petIdField, nameField, breedField, genderBox, ageField, weightField};
        final String[] labels = {"Pet ID", "Name", "Breed", "Gender", "Age (years)", "Weight (kg)"};

        for (int row = 0; row < fields.length; row++) {
            final JLabel label = new JLabel(labels[row]);
            label.setFont(FormUtils.AUTH_LABEL_FONT);
            label.setLabelFor(fields[row]);
            grid.add(label, cell(0, row, GridBagConstraints.LINE_END));

            fields[row].setFont(FormUtils.AUTH_FIELD_FONT);
            // Same preferred AND minimum size, so Swing never shrinks some fields but not others.
            final Dimension size = new Dimension(FIELD_WIDTH, FIELD_HEIGHT);
            fields[row].setPreferredSize(size);
            fields[row].setMinimumSize(size);
            grid.add(fields[row], cell(1, row, GridBagConstraints.LINE_START));
        }

        vaccinatedBox.setFont(FormUtils.AUTH_LABEL_FONT);
        grid.add(vaccinatedBox, cell(1, fields.length, GridBagConstraints.LINE_START));
        return grid;
    }

    private static GridBagConstraints cell(int x, int y, int anchor) {
        final GridBagConstraints c = new GridBagConstraints();
        c.gridx = x;
        c.gridy = y;
        c.anchor = anchor;
        c.insets = x == 0 ? new Insets(5, 0, 5, 12) : new Insets(5, 0, 5, 0);
        return c;
    }

    private void chooseImage() {
        final JFileChooser chooser = new JFileChooser();
        chooser.setFileFilter(new FileNameExtensionFilter("Images", "jpg", "jpeg", "png", "gif"));
        if (chooser.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
            setImage(chooser.getSelectedFile());
        }
    }

    private void setImage(File file) {
        imagePath = file.getAbsolutePath();
        final Image original = new ImageIcon(imagePath).getImage();
        // Shrink to fit the box without stretching the photo.
        final double scale = Math.min((double) PREVIEW_SIZE / original.getWidth(null),
                (double) PREVIEW_SIZE / original.getHeight(null));
        final Image scaled = original.getScaledInstance(
                Math.max(1, (int) (original.getWidth(null) * scale)),
                Math.max(1, (int) (original.getHeight(null) * scale)),
                Image.SCALE_SMOOTH);
        imagePreview.setText("");
        imagePreview.setIcon(new ImageIcon(scaled));
    }

    @Override
    public void propertyChange(PropertyChangeEvent evt) {
        final AddPetState state = (AddPetState) evt.getNewValue();
        if (state.getError() == null) {
            // The pet was added: empty the form for the next one.
            clearForm();
        }
        FormUtils.showMessage(messageLabel, state.getError(), state.getNotice());
    }

    private void clearForm() {
        petIdField.setText("");
        nameField.setText("");
        breedField.setText("");
        genderBox.setSelectedIndex(0);
        vaccinatedBox.setSelected(false);
        ageField.setText("");
        weightField.setText("");
        imagePath = "";
        imagePreview.setIcon(null);
        imagePreview.setText("No photo yet");
    }
}
