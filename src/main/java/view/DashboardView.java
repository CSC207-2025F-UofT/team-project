package view;

import entity.Prediction;
import entity.PredictionOption;
import interface_adapter.ViewManagerModel;
import interface_adapter.create_prediction.CreatePredictionViewModel;
import interface_adapter.dashboard.*;
import interface_adapter.login.LoginViewModel;
import interface_adapter.signup.SignupState;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.List;
import java.util.Objects;

public class DashboardView extends JPanel implements ActionListener, DashboardViewModelListener {

    private final DashboardViewModel dashboardViewModel;
    private final JPanel board = new JPanel();
    private final JLabel greetings = new JLabel();
    private final JLabel tBucksLabel = new JLabel("tBucks: ");
    private final JPanel field = new JPanel();
    private DashboardController controller = null;
    private DeletePredictionController deleteController = null;
    private final JButton addPrediction;
    private final JButton refreshPredictions;
    private final JButton logout;
    private final JScrollPane scrollFrame = new JScrollPane(field);

    public DashboardView(DashboardViewModel dashboardViewModel){
        this.dashboardViewModel = dashboardViewModel;
        this.dashboardViewModel.addListener(this);

        final JLabel title = new JLabel(DashboardViewModel.DASHBOARD_TITLE);

        addPrediction = new JButton("Create prediction");

        refreshPredictions = new JButton("Refresh");

        logout = new JButton("Logout");

        addPrediction.addActionListener(e ->{
            controller.switchToCreatePredictionView();
        });

        refreshPredictions.addActionListener(e ->{
            controller.execute();
            System.out.println("clicked refresh");
        });

        logout.addActionListener(e ->{
            controller.switchToLoginView();
        });

        field.setAutoscrolls(true);
        field.setMaximumSize(new Dimension(500,10000));
        scrollFrame.setPreferredSize(new Dimension(500,1000));

        //board.add(title);
        //board.add(addPrediction);
        //board.add(refreshPredictions);
        //board.add(logout);


        board.setLayout(new BorderLayout());

        // Put's all of interative buttons together
        JPanel buttonsPanel = new JPanel();
        buttonsPanel.add(title);
        buttonsPanel.add(addPrediction);
        buttonsPanel.add(refreshPredictions);
        buttonsPanel.add(logout);

        //Put all profile information together
        JPanel profilePanel = new JPanel();
        profilePanel.setLayout(new BoxLayout(profilePanel, BoxLayout.Y_AXIS));
        profilePanel.setBorder(BorderFactory.createEmptyBorder(5, 15, 5, 10));

        greetings.setAlignmentX(Component.LEFT_ALIGNMENT);
        tBucksLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        profilePanel.add(greetings);
        profilePanel.add(tBucksLabel);

        board.add(profilePanel, BorderLayout.WEST);
        board.add(buttonsPanel, BorderLayout.EAST);

        this.setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));

        this.add(board);
        this.add(scrollFrame);

    }

    @Override
    public void stateChanged(){
        final DashboardState currentState = dashboardViewModel.getState();
        greetings.setText("Hi, " + currentState.getUsername());
        tBucksLabel.setText("<html><b>tBucks:</b> <span style='font-weight: normal;'>"
                + currentState.getTBucks() + "</span></html>");
        if (!Objects.equals(currentState.getFetchError(), "")) {
            JOptionPane.showMessageDialog(this, currentState.getFetchError());
            currentState.setFetchError("");
        }

        setFields(currentState);
    }

    private void setFields(DashboardState state){
        field.removeAll();
        field.setLayout(new BoxLayout(field, BoxLayout.Y_AXIS));
        for (Prediction p : state.getPredictions()){
            System.out.println("theres a prediction");
            JPanel prediction = new JPanel();
            prediction.setLayout(new BoxLayout(prediction, BoxLayout.Y_AXIS));
            JLabel title = new JLabel(p.getTitle());
            JLabel description = new JLabel("<html><table><tr><td width='500'>" + p.getDescription() + "</td></tr></table></html>");
            List<PredictionOption> options = p.getOptions();
            JButton option1 = new JButton(options.get(0).getText());
            JButton option2 = new JButton(options.get(1).getText());
            title.setAlignmentX(Component.LEFT_ALIGNMENT);
            description.setAlignmentX(Component.LEFT_ALIGNMENT);
            prediction.add(title);
            prediction.add(description);
            JPanel optionsPanel = new JPanel();
            optionsPanel.add(option1);
            optionsPanel.add(option2);
            optionsPanel.setAlignmentX(Component.LEFT_ALIGNMENT);

            if (Objects.equals(p.getAuthor(), state.getUsername()) || state.getIsAdmin()) {
                JButton delete = new JButton("Delete");
                delete.setBackground(Color.red);
                delete.addActionListener(e -> {
                    deleteController.execute(p.getTitle());
                    controller.execute();
                });

                optionsPanel.add(delete);
            }
            prediction.add(optionsPanel);
            prediction.setAlignmentX(Component.LEFT_ALIGNMENT);
            prediction.setBorder(BorderFactory.createLineBorder(Color.black));
            field.add(prediction);
        }
        field.repaint();
        field.revalidate();
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        System.out.println("Click: " + e);
    }

    public void setDashboardController(DashboardController controller) { this.controller = controller; }

    public void setDeleteController(DeletePredictionController controller) { this.deleteController = controller; }
}
