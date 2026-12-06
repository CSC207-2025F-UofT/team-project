package view;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.awt.Component;
import java.awt.Container;
import java.util.ArrayList;
import java.util.List;

import javax.swing.JButton;
import javax.swing.JTable;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import interface_adapter.track_applications.ApplicationRow;
import interface_adapter.track_applications.TrackApplicationsViewModel;
import interface_adapter.withdraw_application.WithdrawApplicationController;

class MyApplicationsViewWithdrawTest {

    private final TrackApplicationsViewModel viewModel = new TrackApplicationsViewModel();
    private final List<String> requests = new ArrayList<>();
    private MyApplicationsView view;

    @BeforeEach
    void setUp() {
        view = new MyApplicationsView(viewModel);
        view.setWithdrawApplicationController(new WithdrawApplicationController(
                inputData -> requests.add(inputData.getApplicationId() + ":" + inputData.getAdopterId())));
        view.setConfirmWithdraw(petName -> true);

        final List<ApplicationRow> rows = new ArrayList<>();
        rows.add(new ApplicationRow("a1", "Mochi", "2026-11-16", "PENDING", "(no note from the shelter yet)"));
        rows.add(new ApplicationRow("a2", "Tofu", "2026-11-17", "INTERVIEW", "Call us on Friday"));
        viewModel.getState().setAdopterId("alice");
        viewModel.getState().setRows(rows);
        viewModel.notifyStateChanged();
    }

    private static List<Component> allComponents(Container container) {
        final List<Component> found = new ArrayList<>();
        for (Component child : container.getComponents()) {
            found.add(child);
            if (child instanceof Container) {
                found.addAll(allComponents((Container) child));
            }
        }
        return found;
    }

    private <T> T find(Class<T> type, String text) {
        for (Component component : allComponents(view)) {
            if (type.isInstance(component)
                    && (text == null || text.equals(((JButton) component).getText()))) {
                return type.cast(component);
            }
        }
        throw new AssertionError("component not found: " + text);
    }

    private JButton withdrawButton() {
        return find(JButton.class, "Withdraw");
    }

    private void select(int row) {
        final JTable table = find(JTable.class, null);
        table.setRowSelectionInterval(row, row);
    }

    @Test
    void withdrawIsOffUntilAPendingApplicationIsSelected() {
        assertFalse(withdrawButton().isEnabled());

        select(1);
        assertFalse(withdrawButton().isEnabled());

        select(0);
        assertTrue(withdrawButton().isEnabled());
    }

    @Test
    void withdrawSendsTheSelectedApplicationAndTheAdopter() {
        select(0);
        withdrawButton().doClick();

        assertEquals(List.of("a1:alice"), requests);
    }

    @Test
    void nothingIsSentWhenTheAdopterSaysNo() {
        view.setConfirmWithdraw(petName -> false);
        select(0);
        withdrawButton().doClick();

        assertTrue(requests.isEmpty());
    }

    @Test
    void newListTurnsWithdrawOffAgain() {
        select(0);
        viewModel.notifyStateChanged();

        assertFalse(withdrawButton().isEnabled());
    }
}
