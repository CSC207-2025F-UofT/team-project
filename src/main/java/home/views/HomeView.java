package home.views;

import home.interface_adapter.editDecks.EnterDeckController;
import home.interface_adapter.queue.EnterQueueController;
import home.socket.Client;

import javax.swing.*;

public class HomeView extends JPanel {
    private final JButton battleButton;
    public final static String VIEW_NAME = "home";
    private final JButton editDeckButton;

    public HomeView() {
//        this.setLayout(new GridBagLayout());
        this.add(new JLabel("The Home Page"));

        JButton editDeckButton = new JButton("Edit deck");
        this.battleButton = new JButton("Battle");
        this.editDeckButton = editDeckButton;
        this.add(this.editDeckButton);
        this.add(battleButton);

    }

    public void addEnterQueueUseCase(EnterQueueController controller) {
        battleButton.addActionListener(e -> {
            controller.execute();
        });
    }

    public void addEnterDeckUseCase(EnterDeckController controller, String userID){
        editDeckButton.addActionListener(e -> controller.execute(userID));
    }
}
