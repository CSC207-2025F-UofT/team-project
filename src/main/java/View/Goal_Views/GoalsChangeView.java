package View.Goal_Views;

import interface_adapter.MasterViewListener;
import interface_adapter.MasterViewManager;
import interface_adapter.Search_exercise.SearchExerciseController;
import interface_adapter.Search_exercise.SearchExerciseViewModel;
import interface_adapter.Workout.Workout_HomePage.Goals_Change.*;
import interface_adapter.Workout.Workout_HomePage.Goals_Access.GoalsAccessController;
import interface_adapter.Workout.Workout_HomePage.Goal_Access.GoalAccessController;
import interface_adapter.Workout.Workout_HomePage.Goal_Creation.*;
import use_case.goal.GoalData;
import javax.swing.*;
import java.awt.*;
import java.util.List;
import java.util.Objects;

public final class GoalsChangeView extends JPanel implements MasterViewListener, GoalsChangeViewModelListener {
    public static final String VIEW_NAME = GoalsChangeViewModel.VIEW_NAME;
    private final MasterViewManager manager;
    private final GoalsChangeViewModel viewModel;
    private final GoalCreationView creationView;
    private GoalsAccessController goalsAccessController;
    private GoalAccessController goalAccessController;
    private final JPanel goalContainer = new GoalListPanel();
    private final JButton back = GoalViewSupport.link("\u2190 Back");
    private final JButton create = GoalViewSupport.primary("+ Create Goal");
    private boolean refreshing;

    public GoalsChangeView(MasterViewManager manager, GoalsChangeViewModel viewModel, GoalCreationViewModel creationModel) {
        this.manager = Objects.requireNonNull(manager); this.viewModel = Objects.requireNonNull(viewModel);
        setLayout(new BorderLayout());
        JPanel content = buildMainContent();
        creationView = new GoalCreationView(creationModel, this::closeCreationView);
        JLayeredPane layers = new JLayeredPane() {
            @Override public void doLayout() {
                content.setBounds(0,0,getWidth(),getHeight()); creationView.setBounds(0,0,getWidth(),getHeight());
            }
            @Override public Dimension getPreferredSize() { return content.getPreferredSize(); }
        };
        layers.add(content,JLayeredPane.DEFAULT_LAYER); layers.add(creationView,JLayeredPane.PALETTE_LAYER);
        add(layers,BorderLayout.CENTER);
        create.addActionListener(e -> { back.setEnabled(false); create.setEnabled(false); setGoalCardsEnabled(false); creationView.open(); });
        back.addActionListener(e -> GoalViewSupport.home(manager));
        manager.addListener(this); viewModel.addListener(this); stateChanged();
    }
    private JPanel buildMainContent() {
        JPanel page = GoalViewSupport.page();
        page.add(GoalViewSupport.header(new JLabel(GoalsChangeViewModel.GOALS_HEADER),back,null),BorderLayout.NORTH);
        goalContainer.setLayout(new BoxLayout(goalContainer,BoxLayout.Y_AXIS)); goalContainer.setBackground(GoalViewSupport.PAGE);
        JScrollPane scroll = new JScrollPane(goalContainer); scroll.setBorder(BorderFactory.createEmptyBorder());
        scroll.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        scroll.getVerticalScrollBar().setUnitIncrement(16);
        page.add(scroll,BorderLayout.CENTER); page.add(create,BorderLayout.SOUTH); return page;
    }
    public void setGoalsAccessController(GoalsAccessController controller) { goalsAccessController = Objects.requireNonNull(controller); }
    public void setGoalAccessController(GoalAccessController controller) { goalAccessController = Objects.requireNonNull(controller); setGoalCardsEnabled(!creationView.isVisible()); }
    public void setGoalCreationController(GoalCreationController controller) { creationView.setGoalCreationController(controller); }
    public void setSearchExerciseUseCase(SearchExerciseController controller, SearchExerciseViewModel searchExerciseViewModel) {
        this.creationView.setSearchExerciseUseCase(controller, searchExerciseViewModel);
    }
    public void renderGoals(List<GoalData> goals) {
        goalContainer.removeAll();
        if (goals != null) for (GoalData goal : goals) {
            if (goal == null) continue;
            JButton card = createGoalCard(goal);
            card.addActionListener(e -> { if (goalAccessController != null) goalAccessController.execute(goal.getId()); });
            card.setEnabled(goalAccessController != null && !creationView.isVisible());
            goalContainer.add(card); goalContainer.add(Box.createVerticalStrut(10));
        }
        if (goalContainer.getComponentCount() == 0) goalContainer.add(new JLabel("No goals yet."));
        goalContainer.revalidate(); goalContainer.repaint();
    }
    private JButton createGoalCard(GoalData goal) {
        String text = "<html><b>" + GoalViewSupport.html(GoalViewSupport.name(goal)) + "</b><br><span style='color:#666666'>"
                + GoalViewSupport.type(goal) + "<br>" + GoalViewSupport.firstLabel(goal) + ": " + GoalViewSupport.firstValue(goal)
                + "<br>" + GoalViewSupport.secondLabel(goal) + ": " + GoalViewSupport.secondValue(goal) + "</span></html>";
        JButton card = new JButton(text) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D p = (Graphics2D) g.create();
                try { p.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                    p.setColor(getModel().isPressed() ? new Color(255,237,227) : Color.WHITE);
                    p.fillRoundRect(0,0,getWidth()-1,getHeight()-1,18,18);
                    p.setColor(new Color(230,230,230)); p.drawRoundRect(0,0,getWidth()-1,getHeight()-1,18,18);
                } finally { p.dispose(); }
                super.paintComponent(g);
                Graphics2D icon = (Graphics2D) g.create();
                try { icon.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                    icon.translate(getWidth()-32,getHeight()/2-10); icon.setColor(GoalViewSupport.ACCENT);
                    icon.setStroke(new BasicStroke(1.7f,BasicStroke.CAP_ROUND,BasicStroke.JOIN_ROUND));
                    // Pencil outline, nib and eraser seam.
                    icon.drawPolygon(new int[]{2,3,15,19,6},new int[]{18,13,1,5,17},5);
                    icon.drawLine(12,4,16,8); icon.drawLine(3,13,6,17);
                } finally { icon.dispose(); }
            }
        };
        card.setOpaque(false); card.setContentAreaFilled(false); card.setHorizontalAlignment(SwingConstants.LEFT);
        card.setBorder(BorderFactory.createEmptyBorder(12,16,12,42)); card.setAlignmentX(Component.LEFT_ALIGNMENT);
        int h = Math.max(100,card.getPreferredSize().height); card.setPreferredSize(new Dimension(240,h));
        card.setMaximumSize(new Dimension(Integer.MAX_VALUE,h)); card.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        card.getAccessibleContext().setAccessibleName("Open goal: " + GoalViewSupport.name(goal)); return card;
    }
    private void setGoalCardsEnabled(boolean enabled) {
        for (Component c : goalContainer.getComponents()) if (c instanceof JButton) c.setEnabled(enabled && goalAccessController != null);
    }
    private void closeCreationView() {
        creationView.close(); back.setEnabled(true); create.setEnabled(true); setGoalCardsEnabled(true);
        if (isShowing()) create.requestFocusInWindow();
    }
    @Override public void viewChanged() {
        if (!VIEW_NAME.equals(manager.getCurrentViewName())) { closeCreationView(); return; }
        if (goalsAccessController != null && !refreshing) {
            refreshing = true; try { goalsAccessController.execute(); } finally { refreshing = false; }
        }
    }
    @Override public void stateChanged() { renderGoals(viewModel.getState().getGoals()); }
    private static final class GoalListPanel extends JPanel implements Scrollable {
        public Dimension getPreferredScrollableViewportSize() { return new Dimension(320,300); }
        public int getScrollableUnitIncrement(Rectangle r,int o,int d) { return 16; }
        public int getScrollableBlockIncrement(Rectangle r,int o,int d) { return Math.max(16,r.height-16); }
        public boolean getScrollableTracksViewportWidth() { return true; }
        public boolean getScrollableTracksViewportHeight() { return false; }
    }
}

