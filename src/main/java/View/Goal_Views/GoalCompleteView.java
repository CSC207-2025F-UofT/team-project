package View.Goal_Views;

import interface_adapter.MasterViewManager;
import interface_adapter.Workout.Workout_HomePage.Goal_Complete.*;
import javax.swing.*;
import java.awt.*;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

/** The Kudos card receives its completion timestamp from the presenter. */
public final class GoalCompleteView extends JPanel implements GoalCompleteViewModelListener {
    public static final String VIEW_NAME = GoalCompleteViewModel.VIEW_NAME;
    private final GoalCompleteViewModel viewModel;
    private final JLabel exercise = new JLabel();
    private final JLabel type = new JLabel();
    private final JLabel first = new JLabel();
    private final JLabel second = new JLabel();
    private final JLabel completedAt = new JLabel();
    public GoalCompleteView(MasterViewManager manager, GoalCompleteViewModel viewModel) {
        this.viewModel = viewModel;
        setLayout(new BorderLayout());
        JPanel page = GoalViewSupport.page();
        JButton back = GoalViewSupport.link("\u2190 Back");
        back.addActionListener(e -> GoalViewSupport.home(manager));
        JPanel navigation = new JPanel(new FlowLayout(FlowLayout.LEFT,0,0)); navigation.setOpaque(false); navigation.add(back);
        page.add(navigation, BorderLayout.NORTH);
        JPanel halves = new JPanel(new GridLayout(2,1,0,16)); halves.setOpaque(false);
        JPanel celebration = new JPanel(new GridBagLayout()); celebration.setOpaque(false);
        JLabel kudos = new JLabel(GoalCompleteViewModel.KUDOS_LABEL, SwingConstants.CENTER);
        kudos.setForeground(GoalViewSupport.ACCENT); kudos.setFont(kudos.getFont().deriveFont(Font.BOLD, 58f));
        celebration.add(kudos); halves.add(celebration);
        exercise.setFont(exercise.getFont().deriveFont(Font.BOLD,22f));
        JPanel details = GoalViewSupport.detailCard(exercise,type,first,second,completedAt);
        JPanel lower = new JPanel(new BorderLayout()); lower.setOpaque(false); lower.add(details, BorderLayout.NORTH);
        halves.add(lower); page.add(halves, BorderLayout.CENTER); add(page);
        viewModel.addListener(this); stateChanged();
    }
    @Override public void stateChanged() {
        GoalCompleteState state = viewModel.getState();
        GoalViewSupport.fill(state.getGoalData(), exercise,type,first,second);
        completedAt.setText(state.getCompletedAt() == null ? "" : "Completed: " +
                state.getCompletedAt().format(DateTimeFormatter.ofPattern("MMM d, uuuu 'at' h:mm a", Locale.ENGLISH)));
    }
}

