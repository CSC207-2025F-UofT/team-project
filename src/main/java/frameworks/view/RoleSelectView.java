package frameworks.view;

import java.awt.BorderLayout;
import java.awt.event.ActionListener;

import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;

import interface_adapter.adopter_login.AdopterLoginViewModel;
import interface_adapter.admin_login.AdminLoginViewModel;
import interface_adapter.adopter_signup.AdopterSignupViewModel;
import interface_adapter.navigation.NavigationController;
import interface_adapter.role_select.RoleSelectViewModel;

/**
 * Login home page: choose to continue as an adopter or as the admin,
 * or go back to browsing the pet gallery without logging in.
 */
public class RoleSelectView extends JPanel {

    private final JButton backToGalleryButton = FormUtils.linkButton("\u2190 Back to Pet Gallery");

    public RoleSelectView(NavigationController navigationController) {
        setLayout(new BorderLayout());
        setName(RoleSelectViewModel.VIEW_NAME);

        final JButton adopterButton = FormUtils.primaryButton("Log in as Adopter");
        final JButton adminButton = FormUtils.primaryButton("Log in as Admin");
        final JButton signupLink = FormUtils.linkButton("New adopter? Create an account");

        adopterButton.addActionListener(e -> navigationController.goTo(AdopterLoginViewModel.VIEW_NAME));
        adminButton.addActionListener(e -> navigationController.goTo(AdminLoginViewModel.VIEW_NAME));
        signupLink.addActionListener(e -> navigationController.goTo(AdopterSignupViewModel.VIEW_NAME));

        final JLabel or = FormUtils.authSubtitle("or");
        // What this button does is set from Main (same pattern as PetGalleryView's buttons),
        // so this view doesn't need to know about the gallery.

        final JPanel form = FormUtils.authForm();
        form.add(FormUtils.authTitle("Pet Adoption"));
        form.add(FormUtils.gap(6));
        form.add(FormUtils.authSubtitle("Choose how you want to continue"));
        form.add(FormUtils.gap(28));
        form.add(adopterButton);
        form.add(FormUtils.gap(8));
        form.add(signupLink);
        form.add(FormUtils.gap(10));
        form.add(or);
        form.add(FormUtils.gap(10));
        form.add(adminButton);
        form.add(FormUtils.gap(24));
        form.add(backToGalleryButton);
        add(FormUtils.centerOnPage(form), BorderLayout.CENTER);
    }

    /** Sets what happens when the user clicks "Back to Pet Gallery". */
    public void setBackToGalleryAction(ActionListener listener) {
        for (ActionListener existing : backToGalleryButton.getActionListeners()) {
            backToGalleryButton.removeActionListener(existing);
        }
        if (listener != null) {
            backToGalleryButton.addActionListener(listener);
        }
    }
}
