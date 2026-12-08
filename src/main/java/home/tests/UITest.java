package home.tests;
import entity.User;
import entity.UserFactory;
import home.entities.DisplayBoard;
import home.interface_adapter.editDecks.EnterDeckController;
import home.use_case.editDeck.EditDeckInteractor;
import home.views.HomeView;
import interface_adapter.data_access.DeckDataAccessObject;

import javax.swing.*;

public class UITest {

    public static void main(String[] args) {
        JFrame frame = new JFrame("Intro JFrame Example");
        frame.setMinimumSize(new java.awt.Dimension(666, 1000));
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.pack();



        frame.setVisible(true);
    }
}
