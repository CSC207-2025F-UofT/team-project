package view;

import interface_adapter.cloud.CloudController;
import interface_adapter.login.LoginViewModel;
import java.util.function.BooleanSupplier;
import javax.swing.JButton;

import javax.swing.JPanel;

/** Explicit cloud actions; local study-set controls stay in their existing views. */
public final class CloudPanel extends JPanel {
  public CloudPanel(LoginViewModel model, CloudController controller, BooleanSupplier confirmRefresh) {
    JButton refresh = new JButton("Refresh");
<<<<<<< HEAD
    JButton save = new JButton("Save open set");
    save.setToolTipText("Save the open study set to your account");
    StudyStyle.primary(save);
=======
    JButton save = new JButton("Save All");
    add(new JLabel("Work locally, then click Save All to commit changes to your account."));
>>>>>>> main
    add(refresh); add(save);
    refresh.addActionListener(event -> controller.refresh(confirmRefresh));
    save.addActionListener(event -> controller.saveAll());
    Runnable update = () -> {
      boolean enabled = model.getUser() != null && !model.isBusy();
      refresh.setEnabled(enabled); save.setEnabled(enabled);
    };
    model.addPropertyChangeListener(event -> update.run()); update.run();
  }
}
