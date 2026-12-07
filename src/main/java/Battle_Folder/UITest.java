package Battle_Folder;

import Battle_Folder.Entities.Board;
import Battle_Folder.Entities.PrepTurn;
import Battle_Folder.UseCase.BattleInteractor;
import Battle_Folder.InterfaceAdapter.*;
import Battle_Folder.Interface.BattleView;

import javax.swing.*;
import java.awt.*;

/** Opens the board with Flint in the blue (bottom) hand. */
public class UITest {

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            BattleViewModel viewModel = new BattleViewModel();
            BattlePresenter presenter = new BattlePresenter(viewModel);
            BattleInteractor interactor = new BattleInteractor(new Board(), presenter);
            BattleController controller = new BattleController(interactor);
            BattleView panel = new BattleView(viewModel, controller);


            PrepTurn prepTurn = new PrepTurn(true, 1);
            // row 12, col 2; placeholder stats: HP 200, ATK 150, cost 1
            controller.placeHandCard(prepTurn, 12, 2, "Eliza", true);
            controller.placeHandCard(prepTurn, 0, 1, "Flint", true);
            controller.placeHandCard(prepTurn, 12, 3, "Nathaniel", true);
            controller.showMana(prepTurn, true);

            JFrame frame = new JFrame("Battle UI Test");
            frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            frame.add(new JScrollPane(panel));
            frame.setSize(600, 900);
            frame.setLocationRelativeTo(null);
            JButton endTurn = new JButton("End Turn");
            endTurn.addActionListener(e -> controller.endTurn());
            frame.add(endTurn, BorderLayout.SOUTH);
            frame.setVisible(true);

        });
    }
}