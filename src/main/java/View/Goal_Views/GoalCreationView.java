package View.Goal_Views;

import View.WheelPicker;
import View.Exercise_Views.ExerciseSearchView;
import interface_adapter.Search_exercise.SearchExerciseController;
import interface_adapter.Search_exercise.SearchExerciseViewModel;
import entity.GoalType;
import interface_adapter.Workout.Workout_HomePage.Goal_Creation.*;
import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.util.Locale;
import java.util.Objects;

/** In-window overlay; not an independent CardLayout destination. */
public final class GoalCreationView extends JPanel implements GoalCreationViewModelListener {
    private final GoalCreationViewModel viewModel;
    private GoalCreationController controller;
    private final JTextField exerciseField = new JTextField(22);
    private final ExerciseSearchView exerciseSearchView = new ExerciseSearchView(
            "goal creation", GoalCreationViewModel.EXERCISE_INPUT_LABEL, exerciseField);
    private final JComboBox<GoalType> typeSelector = new JComboBox<>(GoalType.values());
    private final WheelPicker reps = integerWheel("Reps");
    private final WheelPicker weight = integerWheel("Weight");
    private final WheelPicker weightUnit = unitWheel("Weight unit", "kg", "lbs");
    private final WheelPicker distance = integerWheel("Distance whole units");
    private final WheelPicker fraction = new WheelPicker("Distance hundredths",99,true,48,GoalCreationView::twoDigits);
    private final WheelPicker distanceUnit = unitWheel("Distance unit", "km", "miles");
    private final WheelPicker hours = integerWheel("Hours");
    private final WheelPicker minutes = new WheelPicker("Minutes",59,true,48,GoalCreationView::twoDigits);
    private final WheelPicker seconds = new WheelPicker("Seconds",59,true,48,GoalCreationView::twoDigits);
    private final CardLayout firstLayout = new CardLayout();
    private final CardLayout secondLayout = new CardLayout();
    private final JPanel firstCards = new JPanel(firstLayout);
    private final JPanel secondCards = new JPanel(secondLayout);
    private final JLabel firstLabel = new JLabel("Reps");
    private final JLabel secondLabel = new JLabel("Weight");
    private final JLabel error = new JLabel(" ");
    private final JButton submit = GoalViewSupport.primary("Create Goal");
    private boolean rendering;

    public GoalCreationView(GoalCreationViewModel viewModel, Runnable onCancel) {
        this.viewModel = Objects.requireNonNull(viewModel);
        setLayout(new GridBagLayout()); setOpaque(false); setFocusCycleRoot(true);
        setFocusTraversalPolicy(new LayoutFocusTraversalPolicy());
        addMouseListener(new MouseAdapter() {}); addMouseMotionListener(new MouseAdapter() {});
        addMouseWheelListener(MouseWheelEvent::consume);
        JPanel form = GoalViewSupport.roundedPanel(Color.WHITE);
        form.setLayout(new BorderLayout(0,14)); form.setBorder(BorderFactory.createEmptyBorder(22,24,22,24));
        JLabel heading = new JLabel("New Goal"); heading.setFont(heading.getFont().deriveFont(Font.BOLD,22f)); form.add(heading,BorderLayout.NORTH);
        JPanel fields = new JPanel(); fields.setOpaque(false); fields.setLayout(new BoxLayout(fields,BoxLayout.Y_AXIS));
        exerciseField.putClientProperty("JTextField.placeholderText","e.g. Bench Press");
        exerciseField.putClientProperty("FlatLaf.style","arc: 12");
        fields.add(exerciseSearchView);
        fields.add(Box.createVerticalStrut(8));
        typeSelector.setRenderer(new DefaultListCellRenderer() {
            @Override public Component getListCellRendererComponent(JList<?> list,Object value,int index,boolean selected,boolean focus) {
                return super.getListCellRendererComponent(list,value == null ? "" : value == GoalType.STRENGTH ? "Strength" : "Running",index,selected,focus);
            }
        });
        addField(fields,new JLabel(GoalCreationViewModel.GOAL_TYPE_LABEL),typeSelector);
        firstCards.setOpaque(false); secondCards.setOpaque(false);
        firstCards.add(row(reps),"Strength"); firstCards.add(row(distance,new JLabel("."),fraction,distanceUnit),"Running");
        secondCards.add(row(weight,weightUnit),"Strength");
        secondCards.add(row(column(hours,"hr"),new JLabel(":"),column(minutes,"min"),new JLabel(":"),column(seconds,"sec")),"Running");
        addField(fields,firstLabel,firstCards); addField(fields,secondLabel,secondCards);
        error.setForeground(new Color(180,30,30)); error.setAlignmentX(Component.LEFT_ALIGNMENT); fields.add(error);
        JScrollPane scroll = new JScrollPane(fields); scroll.setBorder(BorderFactory.createEmptyBorder()); scroll.setOpaque(false);
        scroll.getViewport().setOpaque(false); scroll.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        Dimension size = fields.getPreferredSize(); scroll.setPreferredSize(new Dimension(Math.max(280,size.width+18),size.height));
        scroll.setMinimumSize(new Dimension(0,80)); scroll.getVerticalScrollBar().setUnitIncrement(16); form.add(scroll,BorderLayout.CENTER);
        JPanel actions = new JPanel(new GridLayout(2,1,0,8)); actions.setOpaque(false);
        JButton cancel = new JButton("Cancel"); actions.add(submit); actions.add(cancel); form.add(actions,BorderLayout.SOUTH);
        GridBagConstraints c = new GridBagConstraints(); c.weightx=1; c.weighty=1; c.insets=new Insets(12,12,12,12); add(form,c);
        typeSelector.addActionListener(e -> {
            if (!rendering) updatePickerMode();
        });
        submit.addActionListener(e -> submit()); exerciseField.addActionListener(e -> submit()); cancel.addActionListener(e -> onCancel.run());
        getInputMap(WHEN_ANCESTOR_OF_FOCUSED_COMPONENT).put(KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE,0),"cancel");
        getActionMap().put("cancel",new AbstractAction() { @Override public void actionPerformed(ActionEvent e) { onCancel.run(); } });
        viewModel.addListener(this); stateChanged(); setVisible(false);
    }
    public void setSearchExerciseUseCase(SearchExerciseController controller,
                                         SearchExerciseViewModel searchViewModel) {
        exerciseSearchView.setSearchExerciseUseCase(controller, searchViewModel);
    }

    public void setGoalCreationController(GoalCreationController controller) { this.controller = Objects.requireNonNull(controller); submit.setEnabled(true); }
    private static void addField(JPanel fields,JLabel label,JComponent input) {
        JPanel row = new JPanel(new BorderLayout(0,4)); row.setOpaque(false); label.setLabelFor(input);
        row.add(label,BorderLayout.NORTH); row.add(input,BorderLayout.CENTER); row.setAlignmentX(Component.LEFT_ALIGNMENT);
        row.setMaximumSize(new Dimension(Integer.MAX_VALUE,row.getPreferredSize().height)); fields.add(row); fields.add(Box.createVerticalStrut(8));
    }
    private static JPanel row(Component... children) {
        JPanel p = new JPanel(new FlowLayout(FlowLayout.CENTER,4,0)); p.setOpaque(false);
        for (Component child : children) p.add(child); return p;
    }
    private static JPanel column(WheelPicker wheel,String unit) {
        JPanel p = new JPanel(new BorderLayout()); p.setOpaque(false); p.add(wheel,BorderLayout.CENTER);
        JLabel label = new JLabel(unit,SwingConstants.CENTER); label.setFont(label.getFont().deriveFont(11f)); p.add(label,BorderLayout.SOUTH); return p;
    }
    private static WheelPicker integerWheel(String label) { return new WheelPicker(label,Integer.MAX_VALUE,false,68,Integer::toString); }
    private static WheelPicker unitWheel(String label,String first,String second) { return new WheelPicker(label,1,false,62,i->i==0?first:second); }
    private static String twoDigits(int value) { return String.format(Locale.ROOT,"%02d",value); }
    private GoalType selectedType() { return (GoalType) typeSelector.getSelectedItem(); }
    private GoalType runningType() {
        for (GoalType type : GoalType.values()) if ("RUNNING".equals(type.name())) return type;
        for (GoalType type : GoalType.values()) if (type != GoalType.STRENGTH) return type;
        return GoalType.STRENGTH;
    }
    private void updatePickerMode() {
        boolean strength = selectedType() == GoalType.STRENGTH;
        firstLayout.show(firstCards,strength?"Strength":"Running"); secondLayout.show(secondCards,strength?"Strength":"Running");
        firstLabel.setText(strength?"Reps":"Distance"); secondLabel.setText(strength?"Weight":"Time"); revalidate(); repaint();
    }
    private double metresPerUnit() { return distanceUnit.getValue()==0?1000.0:GoalViewSupport.METRES_PER_MILE; }
    private double kgPerUnit() { return weightUnit.getValue()==0?1.0:GoalViewSupport.KG_PER_LB; }
    private long totalSeconds() { return 3600L*hours.getValue()+60L*minutes.getValue()+seconds.getValue(); }
    private void submit() {
        exerciseSearchView.dismissResults();
        if (controller == null) return;
        GoalType type = selectedType(); if (type == null) return;
        boolean strength = type == GoalType.STRENGTH;
        double first = strength ? reps.getValue() : (distance.getValue()+fraction.getValue()/100.0)*metresPerUnit();
        double second = strength ? weight.getValue()*kgPerUnit() : totalSeconds();
        GoalCreationState state = viewModel.getState();
        // The supplied state names these exercise-name methods get/setRoutineName.
        state.setRoutineName(exerciseField.getText()); state.setGoalType(type);
        state.setTargetRepsOrDistance(first); state.setTargetWeightOrTime(second); state.setErrorMessage(null); error.setText(" ");
        // Business validation is the interactor's responsibility.
        controller.execute(state.getRoutineName(),type,first,second);
    }
    public void open() {
        for (WheelPicker wheel : new WheelPicker[]{reps,weight,weightUnit,distance,fraction,distanceUnit,hours,minutes,seconds}) wheel.setValue(0);
        GoalCreationState state = new GoalCreationState(); state.setGoalType(GoalType.STRENGTH); viewModel.setState(state);
        viewModel.notifyStateChanged(); setVisible(true); SwingUtilities.invokeLater(()-> { if (isShowing()) exerciseField.requestFocusInWindow(); });
    }
    public void close() { exerciseSearchView.dismissResults(); setVisible(false); }
    private static int integer(double value) { return (int)Math.max(0,Math.min(Integer.MAX_VALUE,Math.round(value))); }
    @Override public void stateChanged() {
        GoalCreationState state = viewModel.getState(); rendering=true;
        try {
            exerciseSearchView.setSearchTextSilently(state.getRoutineName());
            boolean strength = !"Running".equalsIgnoreCase(state.getGoalType());
            typeSelector.setSelectedItem(strength?GoalType.STRENGTH:runningType());
            if (strength) { reps.setValue(integer(state.getTargetRepsOrDistance())); weight.setValue(integer(state.getTargetWeightOrTime()/kgPerUnit())); }
            else {
                long hundredths = Math.max(0,Math.min(100L*Integer.MAX_VALUE+99,Math.round(state.getTargetRepsOrDistance()/metresPerUnit()*100)));
                distance.setValue((int)(hundredths/100)); fraction.setValue((int)(hundredths%100));
                long s = Math.max(0,Math.min(3600L*Integer.MAX_VALUE+3599,Math.round(state.getTargetWeightOrTime())));
                hours.setValue((int)(s/3600)); minutes.setValue((int)((s/60)%60)); seconds.setValue((int)(s%60));
            }
            error.setText(state.getErrorMessage()==null||state.getErrorMessage().isEmpty()?" ":state.getErrorMessage());
            submit.setEnabled(controller!=null);
        } finally { rendering=false; }
        updatePickerMode();
    }
    @Override protected void paintComponent(Graphics g) {
        super.paintComponent(g); Graphics2D p=(Graphics2D)g.create();
        try { p.setColor(new Color(0,0,0,100)); p.fillRect(0,0,getWidth(),getHeight()); } finally { p.dispose(); }
    }
}
