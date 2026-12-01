package view;

import interface_adapter.track_score.TrackScoreState;
import interface_adapter.track_score.TrackScoreViewModel;
import interface_adapter.track_score.TrackScoreViewModelListener;
import javax.swing.*;
import java.awt.*;

public class ScorePanel extends JPanel implements TrackScoreViewModelListener {

    private final TrackScoreViewModel trackScoreViewModel;

    private final JLabel teamOneLabel = new JLabel("Team 1: 0");
    private final JLabel teamTwoLabel = new JLabel("Team 2: 0");

    public ScorePanel(TrackScoreViewModel trackScoreViewModel) {
        this.trackScoreViewModel = trackScoreViewModel;
        trackScoreViewModel.addListener(this);

        this.setLayout(new FlowLayout(FlowLayout.CENTER, 100, 5));
        this.setMaximumSize(new Dimension(1000, 50));
        teamOneLabel.setFont(new Font("Franklin Gothic Demi", Font.PLAIN, 24));
        teamTwoLabel.setFont(new Font("Franklin Gothic Demi", Font.PLAIN, 24));
        this.add(teamOneLabel);
        this.add(teamTwoLabel);
    }

    @Override
    public void stateChanged() {
        final TrackScoreState state = trackScoreViewModel.getState();

        if (state.getError() != null) {
            JOptionPane.showMessageDialog(this, state.getError());
            return;
        }

        teamOneLabel.setText(state.getTeamOneName() + ": " + state.getTeamOneScore());
        teamTwoLabel.setText(state.getTeamTwoName() + ": " + state.getTeamTwoScore());

        if (state.isGameEnded()) {
            teamOneLabel.setText("FINAL - " + teamOneLabel.getText());
            teamTwoLabel.setText("FINAL - " + teamTwoLabel.getText());
        }
    }



}
