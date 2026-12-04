package view;

import interface_adapter.ViewSwitchController;
import interface_adapter.logged_in.LoggedInViewModel;
import interface_adapter.upload.UploadController;
import interface_adapter.upload.UploadState;
import interface_adapter.upload.UploadViewModel;
import interface_adapter.upload.UploadViewModelListener;

import javax.imageio.ImageIO;
import javax.swing.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.filechooser.FileNameExtensionFilter;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.util.function.Consumer;

/**
 * The View for the Upload Use Case.
 */
public class UploadView extends JPanel implements UploadViewModelListener {

    private static final int FIELD_WIDTH = 15;

    private final UploadViewModel uploadViewModel;
    private final LoggedInViewModel loggedInViewModel;

    private final JLabel selectedImageLabel = new JLabel(UploadViewModel.NO_IMAGE_LABEL);
    private final ImagePreview preview = new ImagePreview();
    private final JTextField titleInputField = new JTextField(FIELD_WIDTH);
    private final JTextField celestialObjectInputField = new JTextField(FIELD_WIDTH);
    private final JTextField dateTakenInputField = new JTextField(FIELD_WIDTH);

    private UploadController uploadController;
    private ViewSwitchController viewSwitchController;

    /**
     * Creates an UploadView with given view models.
     * @param uploadViewModel The view model for this view.
     * @param loggedInViewModel The view model holding the logged-in user's username.
     */
    public UploadView(UploadViewModel uploadViewModel, LoggedInViewModel loggedInViewModel) {
        this.uploadViewModel = uploadViewModel;
        this.loggedInViewModel = loggedInViewModel;
        uploadViewModel.addListener(this);

        final JLabel title = new JLabel(UploadViewModel.TITLE_LABEL);
        title.setAlignmentX(Component.CENTER_ALIGNMENT);

        final JButton chooseImage = new JButton(UploadViewModel.CHOOSE_IMAGE_BUTTON_LABEL);
        final JPanel imagePanel = new JPanel();
        imagePanel.add(chooseImage);
        imagePanel.add(selectedImageLabel);

        // The preview always takes the same space, so the form doesn't jump when an image is chosen.
        final JPanel previewPanel = new JPanel();
        previewPanel.add(preview);

        final LabelTextPanel titleInfo = new LabelTextPanel(
                new JLabel(UploadViewModel.PHOTO_TITLE_LABEL), titleInputField);
        final LabelTextPanel celestialObjectInfo = new LabelTextPanel(
                new JLabel(UploadViewModel.CELESTIAL_OBJECT_LABEL), celestialObjectInputField);
        final LabelTextPanel dateTakenInfo = new LabelTextPanel(
                new JLabel(UploadViewModel.DATE_TAKEN_LABEL), dateTakenInputField);
        dateTakenInputField.setText(uploadViewModel.getState().getDateTaken());

        final JButton back = new JButton(UploadViewModel.BACK_BUTTON_LABEL);
        final JButton submit = new JButton(UploadViewModel.SUBMIT_BUTTON_LABEL);
        final JPanel buttons = new JPanel();
        buttons.add(back);
        buttons.add(submit);

        chooseImage.addActionListener(evt -> chooseImage());

        submit.addActionListener(evt -> {
            final UploadState state = uploadViewModel.getState();
            uploadController.execute(
                    loggedInViewModel.getState().getUsername(),
                    state.getImagePath(),
                    state.getTitle(),
                    state.getCelestialObject(),
                    state.getDateTaken());
        });

        back.addActionListener(evt -> viewSwitchController.switchTo(LoggedInViewModel.VIEW_NAME));

        addTextListener(titleInputField, text -> uploadViewModel.getState().setTitle(text));
        addTextListener(celestialObjectInputField, text -> uploadViewModel.getState().setCelestialObject(text));
        addTextListener(dateTakenInputField, text -> uploadViewModel.getState().setDateTaken(text));

        this.setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
        this.add(title);
        this.add(imagePanel);
        this.add(previewPanel);
        this.add(titleInfo);
        this.add(celestialObjectInfo);
        this.add(dateTakenInfo);
        this.add(buttons);
    }

    /**
     * Opens a file chooser that only shows JPG and PNG images, and stores the chosen file in the state.
     */
    private void chooseImage() {
        final JFileChooser chooser = new JFileChooser();
        chooser.setFileFilter(new FileNameExtensionFilter("Images (JPG, PNG)", "jpg", "jpeg", "png"));
        if (chooser.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
            final File file = chooser.getSelectedFile();
            uploadViewModel.getState().setImagePath(file.getAbsolutePath());
            selectedImageLabel.setText(file.getName());
            showPreview(file);
        }
    }

    /**
     * Shows a preview of the chosen image. If the file cannot be read as an image, shows a message instead.
     * @param file The image file the user chose.
     */
    private void showPreview(File file) {
        BufferedImage image = null;
        try {
            image = ImageIO.read(file);
        }
        catch (IOException ex) {
            // Handled below: image stays null.
        }
        if (image == null) {
            preview.setMessage(UploadViewModel.PREVIEW_ERROR_LABEL);
        }
        else {
            preview.setImage(image);
        }
    }

    /**
     * Copies the text of the field into the state every time the user types.
     * @param field The text field to listen to.
     * @param updateState The action that stores the new text in the state.
     */
    private static void addTextListener(JTextField field, Consumer<String> updateState) {
        field.getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) {
                updateState.accept(field.getText());
            }

            @Override
            public void removeUpdate(DocumentEvent e) {
                updateState.accept(field.getText());
            }

            @Override
            public void changedUpdate(DocumentEvent e) {
                updateState.accept(field.getText());
            }
        });
    }

    /**
     * Shows the error or success message from the presenter, then clears it.
     * After a successful upload, also clears the form.
     */
    @Override
    public void stateChanged() {
        final UploadState state = uploadViewModel.getState();
        if (state.getError() != null) {
            JOptionPane.showMessageDialog(this, state.getError());
            // Clear the error so it isn't shown again on the next update.
            state.setError(null);
        }
        if (state.getSuccessMessage() != null) {
            JOptionPane.showMessageDialog(this, state.getSuccessMessage());
            state.setSuccessMessage(null);
            // The presenter replaced the state with an empty one; show it in the fields.
            selectedImageLabel.setText(UploadViewModel.NO_IMAGE_LABEL);
            preview.clear();
            titleInputField.setText(state.getTitle());
            celestialObjectInputField.setText(state.getCelestialObject());
            dateTakenInputField.setText(state.getDateTaken());
        }
    }

    /**
     * Sets the controller used when the user clicks Upload.
     * @param uploadController The controller for the Upload Use Case.
     */
    public void setUploadController(UploadController uploadController) {
        this.uploadController = uploadController;
    }

    /**
     * Sets the controller used when the user clicks Back.
     * @param viewSwitchController The controller for switching views.
     */
    public void setViewSwitchController(ViewSwitchController viewSwitchController) {
        this.viewSwitchController = viewSwitchController;
    }
}
