package view;

import adapters.outfitSelection.OutfitSelectionState;
import adapters.outfitSelection.OutfitSelectionViewModel;
import adapters.outfitSelection.getOutfitSelection.GetOutfitSelectionController;
import adapters.outfitSelection.saveOutfitSelection.SaveOutfitSelectionController;

import javax.swing.*;
import java.awt.*;
import java.beans.PropertyChangeEvent;
import java.beans.PropertyChangeListener;
import java.util.LinkedHashMap;
import java.util.Map;

public class OutfitSelectionDialog extends JDialog implements PropertyChangeListener {
  private final GetOutfitSelectionController getController;
  private final SaveOutfitSelectionController saveController;
  private final JPanel checkboxPanel = new JPanel();
  private final Map<String, Boolean> working = new LinkedHashMap<>();  // local edits
  private String productID;

  public OutfitSelectionDialog(Frame owner, OutfitSelectionViewModel viewModel,
                               GetOutfitSelectionController getController,
                               SaveOutfitSelectionController saveController) {
    super(owner, OutfitSelectionViewModel.TITLE_LABEL, true);   // true = modal
    this.getController = getController;
    this.saveController = saveController;
    viewModel.addPropertyChangeListener(this);

    JButton confirm = new JButton(OutfitSelectionViewModel.CONFIRM_BUTTON_LABEL);
    confirm.addActionListener(e -> saveController.execute(new LinkedHashMap<>(working), productID));
    JButton cancel = new JButton(OutfitSelectionViewModel.CANCEL_BUTTON_LABEL);
    cancel.addActionListener(e -> setVisible(false));

    checkboxPanel.setLayout(new BoxLayout(checkboxPanel, BoxLayout.Y_AXIS));
    checkboxPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
    JScrollPane scroll = new JScrollPane(checkboxPanel);
    scroll.setPreferredSize(new Dimension(280, 250));

    JPanel buttons = new JPanel();
    buttons.add(confirm);
    buttons.add(cancel);

    getContentPane().setLayout(new BorderLayout());
    getContentPane().add(scroll, BorderLayout.CENTER);
    getContentPane().add(buttons, BorderLayout.SOUTH);
    setDefaultCloseOperation(HIDE_ON_CLOSE);   // the X behaves like Cancel
    pack();
  }

  /** Called by the product view's "add to outfit" button. */
  public void open(String productID) {
    getController.execute(productID);   // fills the checkboxes via propertyChange
    setLocationRelativeTo(getOwner());
    setVisible(true);
  }

  @Override
  public void propertyChange(PropertyChangeEvent evt) {
    OutfitSelectionState state = (OutfitSelectionState) evt.getNewValue();
    Runnable update = () -> {
      if (state.isSaved()) {
        setVisible(false);
      } else if (state.getError() != null) {
        // Keep the user's checkbox edits so they can try again.
        JOptionPane.showMessageDialog(this, state.getError(),
                OutfitSelectionViewModel.TITLE_LABEL, JOptionPane.WARNING_MESSAGE);
      } else {
        productID = state.getProductID();
        working.clear();
        working.putAll(state.getSelection());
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

  private void rebuildCheckboxes() {
    checkboxPanel.removeAll();
    working.forEach((name, checked) -> {
      JCheckBox box = new JCheckBox(name, checked);
      box.addActionListener(e -> working.put(name, box.isSelected()));
      checkboxPanel.add(box);
    });
    checkboxPanel.revalidate();
    checkboxPanel.repaint();
  }
}