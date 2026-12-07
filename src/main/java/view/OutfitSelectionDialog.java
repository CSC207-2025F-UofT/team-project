package view;

import adapters.outfit.addOutfit.AddOutfitController;
import adapters.outfitSelection.OutfitSelectionState;
import adapters.outfitSelection.OutfitSelectionViewModel;
import adapters.outfitSelection.getOutfitSelection.GetOutfitSelectionController;
import adapters.outfitSelection.saveOutfitSelection.SaveOutfitSelectionController;

import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Frame;
import java.beans.PropertyChangeEvent;
import java.beans.PropertyChangeListener;
import java.util.LinkedHashMap;
import java.util.Map;

/** The outfit picker: tick the collections a product belongs in, or create a new one. */
public class OutfitSelectionDialog extends JDialog implements PropertyChangeListener {
  private final GetOutfitSelectionController getController;
  private final SaveOutfitSelectionController saveController;
  private final AddOutfitController addOutfitController;
  private final JButton confirm = Theme.primaryButton(OutfitSelectionViewModel.CONFIRM_BUTTON_LABEL);
  private final JButton create = Theme.secondaryButton("Create");
  private final JPanel checkboxPanel = new JPanel();
  private final JTextField newOutfitField = Theme.field(new HintTextField("New collection name", 14));
  private final JLabel createErrorLabel = new JLabel(" ");
  private final Map<String, Boolean> working = new LinkedHashMap<>();  // local edits
  private String productID;
  private String pendingOutfitName;   // being created, ticked once the create succeeds

  public OutfitSelectionDialog(Frame owner, OutfitSelectionViewModel viewModel,
                               GetOutfitSelectionController getController,
                               SaveOutfitSelectionController saveController,
                               AddOutfitController addOutfitController) {
    super(owner, OutfitSelectionViewModel.TITLE_LABEL, true);   // true = modal
    this.getController = getController;
    this.saveController = saveController;
    this.addOutfitController = addOutfitController;
    viewModel.addPropertyChangeListener(this);

    confirm.addActionListener(e -> {
      // The save runs in the background; block a second save and new outfits until it ends.
      setSaving(true);
      saveController.execute(new LinkedHashMap<>(working), productID);
    });
    JButton cancel = Theme.ghostButton(OutfitSelectionViewModel.CANCEL_BUTTON_LABEL);
    cancel.addActionListener(e -> setVisible(false));

    checkboxPanel.setLayout(new BoxLayout(checkboxPanel, BoxLayout.Y_AXIS));
    checkboxPanel.setBorder(BorderFactory.createEmptyBorder(4, 20, 10, 20));
    checkboxPanel.setBackground(Theme.SURFACE);
    JScrollPane scroll = Theme.flatScroll(new JScrollPane(checkboxPanel));
    scroll.getViewport().setBackground(Theme.SURFACE);
    scroll.setPreferredSize(new Dimension(300, 250));

    JLabel heading = Theme.heading(OutfitSelectionViewModel.TITLE_LABEL);
    heading.setBorder(BorderFactory.createEmptyBorder(18, 20, 10, 20));

    JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
    buttons.setBackground(Theme.SURFACE);
    buttons.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createMatteBorder(1, 0, 0, 0, Theme.BORDER),
            BorderFactory.createEmptyBorder(12, 16, 12, 16)));
    buttons.add(cancel);
    buttons.add(confirm);

    JPanel center = new JPanel(new BorderLayout());
    center.setBackground(Theme.SURFACE);
    center.add(scroll, BorderLayout.CENTER);
    center.add(createNewOutfitRow(), BorderLayout.SOUTH);

    getContentPane().setLayout(new BorderLayout());
    getContentPane().setBackground(Theme.SURFACE);
    getContentPane().add(heading, BorderLayout.NORTH);
    getContentPane().add(center, BorderLayout.CENTER);
    getContentPane().add(buttons, BorderLayout.SOUTH);
    setDefaultCloseOperation(HIDE_ON_CLOSE);   // the X behaves like Cancel
    pack();
  }

  /** Called by the product view's "add to outfit" button. */
  public void open(String productID) {
    pendingOutfitName = null;
    newOutfitField.setText("");
    createErrorLabel.setText(" ");
    setSaving(false);
    getController.execute(productID);   // fills the checkboxes via propertyChange
    setLocationRelativeTo(getOwner());
    setVisible(true);
  }

  @Override
  public void propertyChange(PropertyChangeEvent evt) {
    OutfitSelectionState state = (OutfitSelectionState) evt.getNewValue();
    // Read now: a save fires this on its own thread, and the state object is reused later.
    boolean saved = state.isSaved();
    String error = state.getError();
    String createError = state.getCreateError();
    boolean outfitCreated = state.isOutfitCreated();
    String shownProductID = state.getProductID();
    Map<String, Boolean> selection = new LinkedHashMap<>(state.getSelection());
    Runnable update = () -> {
      if (saved) {
        setSaving(false);
        setVisible(false);
      } else if (error != null) {
        setSaving(false);
        // Keep the user's checkbox edits so they can try again.
        JOptionPane.showMessageDialog(this, error,
                OutfitSelectionViewModel.TITLE_LABEL, JOptionPane.WARNING_MESSAGE);
      } else if (createError != null) {
        pendingOutfitName = null;
        createErrorLabel.setText(createError);
      } else if (outfitCreated) {
        // Tick the new outfit, keeping the user's other unsaved edits.
        if (pendingOutfitName != null) {
          working.put(pendingOutfitName, true);
          pendingOutfitName = null;
        }
        newOutfitField.setText("");
        createErrorLabel.setText(" ");
        rebuildCheckboxes();
      } else {
        productID = shownProductID;
        working.clear();
        working.putAll(selection);
        rebuildCheckboxes();
      }
    };
    // On the Swing thread already: update now, so the size is right before the dialog is shown.
    if (SwingUtilities.isEventDispatchThread()) {
      update.run();
    } else {
      SwingUtilities.invokeLater(update);
    }
  }

  /** A name field and button that create an outfit, which is then ticked for this product. */
  private JPanel createNewOutfitRow() {
    create.addActionListener(e -> createOutfit());
    newOutfitField.addActionListener(e -> createOutfit());   // Enter also creates

    JPanel row = new JPanel(new BorderLayout(8, 0));
    row.setOpaque(false);
    row.add(newOutfitField, BorderLayout.CENTER);
    row.add(create, BorderLayout.EAST);

    createErrorLabel.setFont(Theme.font(Font.PLAIN, 12));
    createErrorLabel.setForeground(Theme.ERROR);

    JPanel panel = new JPanel(new BorderLayout(0, 4));
    panel.setBackground(Theme.SURFACE);
    panel.setBorder(BorderFactory.createEmptyBorder(4, 20, 10, 20));
    panel.add(row, BorderLayout.CENTER);
    panel.add(createErrorLabel, BorderLayout.SOUTH);
    return panel;
  }

  private void setSaving(boolean saving) {
    confirm.setEnabled(!saving);
    create.setEnabled(!saving);
    newOutfitField.setEnabled(!saving);
    confirm.setText(saving ? "Saving..." : OutfitSelectionViewModel.CONFIRM_BUTTON_LABEL);
  }

  private void createOutfit() {
    if (!create.isEnabled()) {
      return;   // Enter in the name field while a save is running
    }
    pendingOutfitName = newOutfitField.getText().trim();
    addOutfitController.execute(pendingOutfitName);   // result arrives via propertyChange
  }

  private void rebuildCheckboxes() {
    checkboxPanel.removeAll();
    working.forEach((name, checked) -> {
      JCheckBox box = new JCheckBox(name, checked);
      box.setOpaque(false);
      box.setFont(Theme.font(Font.PLAIN, 14));
      box.setBorder(BorderFactory.createEmptyBorder(5, 0, 5, 0));
      box.addActionListener(e -> working.put(name, box.isSelected()));
      checkboxPanel.add(box);
    });
    checkboxPanel.revalidate();
    checkboxPanel.repaint();
  }
}
