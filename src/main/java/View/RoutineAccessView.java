package View;

import interface_adapter.MasterViewListener;
import interface_adapter.MasterViewManager;
import interface_adapter.Routine_Access.RoutineAccessController;
import interface_adapter.Routine_Access.RoutineAccessState;
import interface_adapter.Routine_Access.RoutineAccessViewModel;
import interface_adapter.Routine_Access.RoutineAccessViewModelListener;
import interface_adapter.Routine_Creation.RoutineCreationController;
import interface_adapter.Routine_Creation.RoutineCreationViewModel;

import javax.swing.*;
import java.awt.*;
import java.util.List;

/** The routine-list card and its in-window creation overlay. */
public class RoutineAccessView extends JPanel implements MasterViewListener, RoutineAccessViewModelListener {

    public static final String VIEW_NAME = "routine access";
    private static final Color ACCENT = new Color(252, 82, 0);
    private static final Color PAGE_BACKGROUND = new Color(248, 248, 248);

    private final MasterViewManager masterViewManager;
    private final RoutineAccessViewModel routineAccessViewModel;
    private final JPanel routineContainer = new JPanel();
    private final JButton addRoutineButton = new JButton("+ Add Routine");
    private final RoutineCreationView routineCreationView;

    private RoutineAccessController routineAccessController = null;

    public RoutineAccessView(MasterViewManager masterViewManager,
                           RoutineCreationViewModel creationViewModel,
                             RoutineAccessViewModel routineAccessViewModel) {
        this.masterViewManager = masterViewManager;
        this.routineAccessViewModel = routineAccessViewModel;
        setLayout(new BorderLayout());

        JPanel mainContent = buildMainContent();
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
        });
        masterViewManager.addListener(this);
        routineAccessViewModel.addListener(this);
        renderRoutines(List.of());
    }

    public void setRoutineAccessController(RoutineAccessController routineAccessController) {
        this.routineAccessController = routineAccessController;
    }

    public void setRoutineCreationController(
            RoutineCreationController controller) {

        routineCreationView.setRoutineCreationController(controller);
    }

    private JPanel buildMainContent() {
        JPanel content = new JPanel(new BorderLayout(0, 20));
        content.setBackground(PAGE_BACKGROUND);
        content.setBorder(BorderFactory.createEmptyBorder(24, 24, 24, 24));

        JLabel heading = new JLabel(this.routineAccessViewModel.HEADING_LABEL);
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
        content.add(addRoutineButton, BorderLayout.SOUTH);
        return content;
    }

    /** Render display names from a future routine-list presenter/view model. */
    public void renderRoutines(List<String> routineNames) {
        routineContainer.removeAll();
        if (routineNames.isEmpty()) {
            JLabel empty = new JLabel("No routines yet.");
            empty.setAlignmentX(Component.LEFT_ALIGNMENT);
            routineContainer.add(empty);
        }
        for (String routineName : routineNames) {
            JPanel card = new JPanel(new BorderLayout()) {
                @Override
                protected void paintComponent(Graphics g) {
                    Graphics2D copy = (Graphics2D) g.create();
                    copy.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                            RenderingHints.VALUE_ANTIALIAS_ON);
                    copy.setColor(Color.WHITE);
                    copy.fillRoundRect(0, 0, getWidth(), getHeight(), 18, 18);
                    copy.dispose();
                    super.paintComponent(g);
                }
            };
            card.setOpaque(false);
            card.setBorder(BorderFactory.createEmptyBorder(12, 16, 12, 16));
            card.setAlignmentX(Component.LEFT_ALIGNMENT);
            card.setMaximumSize(new Dimension(Integer.MAX_VALUE, 72));
            card.setPreferredSize(new Dimension(240, 72));
            card.add(new JLabel(routineName), BorderLayout.CENTER);
            routineContainer.add(card);
            routineContainer.add(Box.createVerticalStrut(12));
        }
        routineContainer.revalidate();
        routineContainer.repaint();
    }

    private void closeCreationView() {
        routineCreationView.close();
        addRoutineButton.setEnabled(true);
        if (isShowing()) {
            addRoutineButton.requestFocusInWindow();
        }
    }

    @Override
    public void viewChanged() {
        // The presenter requests navigation on success; close the local overlay.
        if (!VIEW_NAME.equals(masterViewManager.getCurrentViewName())) {
            closeCreationView();
        } else {
            this.routineAccessController.execute();
        }
    }

    @Override
    public void stateChanged() {
        // The state of routine access view model was updated, i.e. routines where added.
        final RoutineAccessState state = routineAccessViewModel.getState();
        renderRoutines(state.getRoutines());
    }
}
