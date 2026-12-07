package View.Routine_Views;

import View.GlobalNavigationBar;
import interface_adapter.MasterViewListener;
import interface_adapter.MasterViewManager;
import interface_adapter.Routines_Access.RoutinesAccessController;
import interface_adapter.Routines_Access.RoutinesAccessState;
import interface_adapter.Routines_Access.RoutinesAccessViewModel;
import interface_adapter.Routines_Access.RoutinesAccessViewModelListener;
import interface_adapter.Routine_Editing.GetRoutineController;
import interface_adapter.Routine_Creation.RoutineCreationController;
import interface_adapter.Routine_Creation.RoutineCreationViewModel;
import use_case.routine.RoutineData;

import javax.swing.*;
import java.awt.*;
import java.util.List;
import java.util.Objects;
import java.util.logging.Level;
import java.util.logging.Logger;

/** The routine-list card and its in-window creation overlay. */
public class RoutinesAccessView extends JPanel implements MasterViewListener, RoutinesAccessViewModelListener {

    public static final String VIEW_NAME = RoutinesAccessViewModel.VIEW_NAME;
    private static final Color ACCENT = new Color(252, 82, 0);
    private static final Color PAGE_BACKGROUND = new Color(248, 248, 248);

    private final MasterViewManager masterViewManager;
    private final RoutinesAccessViewModel routinesAccessViewModel;
    private final JPanel routineContainer = new JPanel();
    private final JButton addRoutineButton = new JButton("+ Add Routine");
    private final RoutineCreationView routineCreationView;

    private RoutinesAccessController routinesAccessController = null;
    private GetRoutineController getRoutineController;
    private boolean refreshing;
    private boolean openingRoutine;
    private final JLabel accessError = new JLabel();

    public RoutinesAccessView(MasterViewManager masterViewManager,
                              RoutineCreationViewModel creationViewModel,
                              RoutinesAccessViewModel routinesAccessViewModel) {
        this.masterViewManager = masterViewManager;
        this.routinesAccessViewModel = routinesAccessViewModel;
        setLayout(new BorderLayout());

        JPanel mainContent = new JPanel(new BorderLayout());

        mainContent.add(
                buildMainContent(),
                BorderLayout.CENTER
        );

        mainContent.add(
                new GlobalNavigationBar(
                        masterViewManager,
                        VIEW_NAME
                ),
                BorderLayout.SOUTH
        );

        routineCreationView = new RoutineCreationView(creationViewModel, this::closeCreationView);

        // Both children fill the same area; the palette layer is on top.
        JLayeredPane layers = new JLayeredPane() {
            @Override
            public void doLayout() {
                mainContent.setBounds(0, 0, getWidth(), getHeight());
                routineCreationView.setBounds(0, 0, getWidth(), getHeight());
            }

            @Override
            public Dimension getPreferredSize() {
                return mainContent.getPreferredSize();
            }
        };
        layers.add(mainContent, JLayeredPane.DEFAULT_LAYER);
        layers.add(routineCreationView, JLayeredPane.PALETTE_LAYER);
        add(layers, BorderLayout.CENTER);

        addRoutineButton.addActionListener(event -> {
            addRoutineButton.setEnabled(false);
            routineCreationView.open();
            updateRoutineButtons();
        });
        masterViewManager.addListener(this);
        routinesAccessViewModel.addListener(this);
        stateChanged();
    }

    public void setRoutineAccessController(RoutinesAccessController routinesAccessController) {
        this.routinesAccessController = routinesAccessController;
    }

    /** Get one routine, using the controller connected to RoutineAccessPresenter. */
    public void setGetRoutineController(GetRoutineController controller) {
        this.getRoutineController = Objects.requireNonNull(controller);
        updateRoutineButtons();
    }

    public void setRoutineCreationController(
            RoutineCreationController controller) {

        routineCreationView.setRoutineCreationController(controller);
    }

    private JPanel buildMainContent() {
        JPanel content = new JPanel(new BorderLayout(0, 20));
        content.setBackground(PAGE_BACKGROUND);
        content.setBorder(BorderFactory.createEmptyBorder(24, 24, 24, 24));

        JLabel heading = new JLabel(this.routinesAccessViewModel.HEADING_LABEL);
        heading.setFont(heading.getFont().deriveFont(Font.BOLD, 28f));
        content.add(heading, BorderLayout.NORTH);

        routineContainer.setLayout(new BoxLayout(routineContainer, BoxLayout.Y_AXIS));
        routineContainer.setBackground(PAGE_BACKGROUND);
        JScrollPane scrollPane = new JScrollPane(routineContainer);
        scrollPane.setBorder(BorderFactory.createEmptyBorder());
        scrollPane.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        scrollPane.getVerticalScrollBar().setUnitIncrement(16);
        content.add(scrollPane, BorderLayout.CENTER);

        addRoutineButton.setPreferredSize(new Dimension(200, 48));
        addRoutineButton.setBackground(ACCENT);
        addRoutineButton.setForeground(Color.WHITE);
        addRoutineButton.putClientProperty("JButton.buttonType", "roundRect");
        JPanel footer = new JPanel(new BorderLayout(0, 6));
        footer.setOpaque(false);
        accessError.setForeground(new Color(180, 30, 30));
        accessError.setVisible(false);
        footer.add(accessError, BorderLayout.NORTH);
        footer.add(addRoutineButton, BorderLayout.CENTER);
        content.add(footer, BorderLayout.SOUTH);
        return content;
    }

    /** Render one clickable card per routine, preserving the list order. */
    public void renderRoutines(List<RoutineData> routines) {
        routineContainer.removeAll();
        if (routines == null || routines.isEmpty()) {
            JLabel empty = new JLabel("No routines yet.");
            empty.setAlignmentX(Component.LEFT_ALIGNMENT);
            routineContainer.add(empty);
        } else {
            for (RoutineData routine : routines) {
                if (routine == null) continue;
                JButton card = createRoutineCard(routine);
                card.addActionListener(event -> openRoutine(routine));
                routineContainer.add(card);
                routineContainer.add(Box.createVerticalStrut(12));
            }
        }
        updateRoutineButtons();
        routineContainer.revalidate();
        routineContainer.repaint();
    }

    private JButton createRoutineCard(RoutineData routine) {
        JButton card = new JButton(Objects.toString(routine.getName(), "Routine")) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D copy = (Graphics2D) g.create();
                copy.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                        RenderingHints.VALUE_ANTIALIAS_ON);
                copy.setColor(isEnabled() && getModel().isPressed() ? new Color(255, 225, 208)
                        : isEnabled() && getModel().isRollover() ? new Color(255, 241, 233) : Color.WHITE);
                copy.fillRoundRect(0, 0, getWidth(), getHeight(), 18, 18);
                if (isFocusOwner()) {
                    copy.setColor(ACCENT);
                    copy.drawRoundRect(1, 1, getWidth() - 3, getHeight() - 3, 18, 18);
                }
                // Chevron indicates that the card opens a detail page.
                copy.setColor(new Color(150, 150, 150));
                copy.setStroke(new BasicStroke(1.8f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                int x = getWidth() - 20;
                int y = getHeight() / 2;
                copy.drawLine(x - 5, y - 5, x, y);
                copy.drawLine(x, y, x - 5, y + 5);
                copy.dispose();
                super.paintComponent(g);
            }
        };
        card.putClientProperty("html.disable", Boolean.TRUE);
        card.setOpaque(false);
        card.setContentAreaFilled(false);
        card.setBorderPainted(false);
        card.setRolloverEnabled(true);
        card.setHorizontalAlignment(SwingConstants.LEFT);
        card.setFont(card.getFont().deriveFont(Font.BOLD, 15f));
        card.setBorder(BorderFactory.createEmptyBorder(12, 16, 12, 34));
        card.setAlignmentX(Component.LEFT_ALIGNMENT);
        card.setMaximumSize(new Dimension(Integer.MAX_VALUE, 72));
        card.setPreferredSize(new Dimension(240, 72));
        card.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        card.setToolTipText("View routine details");
        return card;
    }

    private void openRoutine(RoutineData routine) {
        if (getRoutineController == null || openingRoutine || routineCreationView.isVisible()
                || !VIEW_NAME.equals(masterViewManager.getCurrentViewName())) return;
        String routineName = routine.getName();
        if (routineName == null || routineName.isBlank()) return;
        openingRoutine = true;
        accessError.setVisible(false);
        updateRoutineButtons();
        try {
            // RoutineAccessPresenter populates the detail state and navigates.
            getRoutineController.execute(routineName);
        } catch (RuntimeException exception) {
            accessError.setText("Unable to open routine. Please try again.");
            accessError.setVisible(true);
            Logger.getLogger(RoutinesAccessView.class.getName())
                    .log(Level.WARNING, "Routine retrieval failed", exception);
        } finally {
            openingRoutine = false;
            updateRoutineButtons();
            revalidate();
            repaint();
        }
    }

    private void updateRoutineButtons() {
        boolean available = !openingRoutine && !routineCreationView.isVisible();
        addRoutineButton.setEnabled(available);
        for (Component component : routineContainer.getComponents()) {
            if (component instanceof JButton card) {
                card.setEnabled(available && getRoutineController != null);
            }
        }
    }

    private void closeCreationView() {
        routineCreationView.close();
        updateRoutineButtons();
        if (isShowing()) {
            addRoutineButton.requestFocusInWindow();
        }
    }

    @Override
    public void viewChanged() {
        // The presenter requests navigation on success; close the local overlay.
        if (!VIEW_NAME.equals(masterViewManager.getCurrentViewName())) {
            closeCreationView();
        } else if (routinesAccessController != null && !refreshing) {
            accessError.setVisible(false);
            refreshing = true;
            try {
                routinesAccessController.execute();
            } finally {
                refreshing = false;
            }
        }
    }

    @Override
    public void stateChanged() {
        // The state of routine access view model was updated, i.e. routines where added.
        final RoutinesAccessState state = routinesAccessViewModel.getState();
        renderRoutines(state.getRoutines());
    }
}
