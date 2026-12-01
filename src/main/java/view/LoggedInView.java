package view;

import javax.swing.*;
import java.awt.*;

public class LoggedInView extends JPanel {
    public static final String VIEW_NAME = "logged in";

    public LoggedInView() {
        setLayout(new GridBagLayout());
        add(new JLabel("You are logged in."));
    }
}