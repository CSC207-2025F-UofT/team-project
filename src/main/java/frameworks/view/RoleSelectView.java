package frameworks.view;

import java.awt.BorderLayout;

import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;

import interface_adapter.adopter_login.AdopterLoginViewModel;
import interface_adapter.admin_login.AdminLoginViewModel;
import interface_adapter.adopter_signup.AdopterSignupViewModel;
import interface_adapter.navigation.NavigationController;
import interface_adapter.role_select.RoleSelectViewModel;

/**
 * First screen: choose to continue as an adopter or as the admin.
 */
public class RoleSelectView extends JPanel {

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
        add(FormUtils.centerOnPage(form), BorderLayout.CENTER);
    }
}
