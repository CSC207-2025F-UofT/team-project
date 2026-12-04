package View;

import entity.Routine;

import interface_adapter.Log_Workout.UseRoutineController;
import interface_adapter.MasterViewListener;
import interface_adapter.MasterViewManager;
import interface_adapter.Routine_Creation.RoutineCreationController;
import interface_adapter.Routine_Creation.RoutineCreationViewModel;

import javax.swing.*;
import java.awt.*;
import java.util.List;

/** The routine-list card and its in-window creation overlay. */
public class RoutineAccessView extends JPanel implements MasterViewListener {

    public static final String VIEW_NAME = "routine access";
    private static final Color ACCENT = new Color(252, 82, 0);
    private static final Color PAGE_BACKGROUND = new Color(248, 248, 248);

    private final MasterViewManager masterViewManager;
    private final JPanel routineContainer = new JPanel();
    private final JButton addRoutineButton = new JButton("+ Add Routine");
    private final RoutineCreationView routineCreationView;

    private UseRoutineController useRoutineController;

    public RoutineAccessView(MasterViewManager masterViewManager,
                           RoutineCreationViewModel creationViewModel) {
        this.masterViewManager = masterViewManager;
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
        renderRoutines(List.of());
    }

    public void setRoutineCreationController(
            RoutineCreationController controller) {

        routineCreationView.setRoutineCreationController(controller);
    }

    public void setUseRoutineController(UseRoutineController controller) {
        this.useRoutineController = controller;
    }

    private JPanel buildMainContent() {
        JPanel content = new JPanel(new BorderLayout(0, 20));
        content.setBackground(PAGE_BACKGROUND);
        content.setBorder(BorderFactory.createEmptyBorder(24, 24, 24, 24));

        JLabel heading = new JLabel("My Routines");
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
    public void renderRoutines(List<Routine> routines) {
        routineContainer.removeAll();
        if (routines.isEmpty()) {
            JLabel empty = new JLabel("No routines yet.");
            empty.setAlignmentX(Component.LEFT_ALIGNMENT);
            routineContainer.add(empty);
        }
        for (Routine routine : routines) {
            String routineName = routine.getName();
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
            JButton useRoutineButton = new JButton("Use Routine");
            useRoutineButton.addActionListener(event -> {
                if (useRoutineController != null) {
                    useRoutineController.execute(routine.getId());
                }
            });
            card.add(useRoutineButton, BorderLayout.EAST);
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
        }
    }
}
