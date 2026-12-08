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
            String[] cards1 = {"Skit and Biscuit", "Flint", "Eliza", "Boris", "Eir", "Heathrow"};
            String [] cards2 = {"Nathaniel", "Henry", "Jax", "Cleo", "Joey", "Melany"};
            String[] cards3 = {"Battle Training", "Chain Lightning", "Hex"};
            String[] cards4 = {"Healing Spring", "Smite", "Firebolt"};
            BattleView panel = new BattleView(viewModel, controller, cards1, cards2, cards3, cards4);


            PrepTurn prepTurn = new PrepTurn(true, 1);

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