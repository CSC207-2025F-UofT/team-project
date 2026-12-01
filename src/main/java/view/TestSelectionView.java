package view;

import interface_adapter.Loggedin.LoggedinState;
import interface_adapter.TestSelection.TestSelectionState;
import interface_adapter.TestSelection.TestSelectionViewModelListener;
import interface_adapter.TestSelection.TestSelectionController;
import interface_adapter.TestSelection.TestSelectionViewModel;
import interface_adapter.Loggedin.LoggedinViewModel; // to keep the username so it wont get lost when doing tests (i implemented this so saveUserAttemptTest saves the data for the correct user)
/**
 *
 * Before implementing TestSelectionView has a loggedinViewModel, the problem was:
 LoggedinState ("jerry")
 ↓   ← the missing link: nothing passed it on here
 TestSelectionView
 ↓
 TestSelectionInteractor      uses it for hasUserDoneTest
 ↓
 TestSelectionPresenter       copies it into MemoryTestState or AttentionTestState
 ↓
 MemorizationView / AttentionTestView
 ↓
 Memory / Attention interactor    uses it for saveUserAttemptTest
 ↓
 Results view

 */

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

/**
 * The View for when the user chooses to do Cognitive Test.
 *
 */

public class TestSelectionView extends JPanel implements ActionListener, TestSelectionViewModelListener {

    private final TestSelectionViewModel testSelectionViewModel;
    private final LoggedinViewModel loggedinViewModel;
    private final JButton memoryTest;
    private final JButton attentionTest;
    private final JButton back;
    private final JLabel testErrorField = new JLabel();
    private TestSelectionController testSelectionController = null;

    public TestSelectionView(TestSelectionViewModel testSelectionViewModel, LoggedinViewModel loggedinViewModel)
    {

        this.testSelectionViewModel = testSelectionViewModel;
        this.loggedinViewModel = loggedinViewModel;
        this.testSelectionViewModel.addListener(this);

        setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));

        final JLabel title = new JLabel("Cognitive Tests");
        title.setAlignmentX(Component.CENTER_ALIGNMENT);

        final JPanel buttons = new JPanel();
        memoryTest = new JButton("Memory Test");
        buttons.add(memoryTest);

        testErrorField.setAlignmentX(Component.CENTER_ALIGNMENT);

        attentionTest = new JButton("Attention Test");
        buttons.add(attentionTest);

        back = new JButton("Back");
        buttons.add(back);

        buttons.setAlignmentX(Component.CENTER_ALIGNMENT);

        memoryTest.addActionListener(
                new ActionListener() {
                    public void actionPerformed(ActionEvent evt) {
                        if (evt.getSource().equals(memoryTest)) {
                            final LoggedinState currentState = loggedinViewModel.getState();
                            testSelectionController.execute(
                                    currentState.getUsername(),
                                    "MEMORY"
                            );
                        }
                    }
                }
        );

        attentionTest.addActionListener(
                new ActionListener() {
                    public void actionPerformed(ActionEvent evt) {
                        if (evt.getSource().equals(attentionTest)) {
                            final LoggedinState currentState = loggedinViewModel.getState();
                            testSelectionController.execute(
                                    currentState.getUsername(),
                                    "ATTENTION"
                            );
                        }
                    }
                }
        );

        back.addActionListener(
                new ActionListener() {
                    public void actionPerformed(ActionEvent evt) {
                        if (evt.getSource().equals(back)) {
                            final LoggedinState currentState = loggedinViewModel.getState();
                            testSelectionController.executeReturnHome(currentState.getUsername());
                        }
                    }
                }
        );

        this.add(title);
        this.add(Box.createVerticalStrut(15));
        this.add(testErrorField);
        this.add(Box.createVerticalStrut(15));
        this.add(buttons);
    }

    /**
     * React to a button click that results in evt.
     * @param evt the ActionEvent to react to
     */
    public void actionPerformed(ActionEvent evt) {
        System.out.println("Click " + evt.getActionCommand());
    }

    @Override
    public void stateChanged() {
        testErrorField.setText(testSelectionViewModel.getState().getTestError());
    }

    public void setTestSelectionController(TestSelectionController loginController) {
        this.testSelectionController = loginController;
    }
}
