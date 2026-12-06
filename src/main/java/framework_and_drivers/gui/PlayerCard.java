package framework_and_drivers.GUI;

import java.awt.*;
import javax.swing.ImageIcon;
import javax.swing.JLabel;
import javax.swing.JPanel;

public class PlayerCard extends JPanel {
    private final JLabel photoCard;
    private final JLabel usernameDisplay;
    private final JLabel ratingDisplay;
    private final JPanel textBox = new JPanel();

    /**
     * Creates an empty card, shown before any game is loaded.
     */
    public PlayerCard() {
        photoCard = new JLabel();
        usernameDisplay = new JLabel("No user loaded");
        ratingDisplay = new JLabel("Rating: 0");

        setLayout(new FlowLayout(FlowLayout.LEFT));

        textBox.setLayout(new BorderLayout());
        textBox.setBackground(new Color(100, 100, 100));

        textBox.add(usernameDisplay, BorderLayout.NORTH);
        textBox.add(ratingDisplay, BorderLayout.SOUTH);

        add(photoCard, BorderLayout.WEST);
        add(textBox);
    }

    /**
     * Sets the player's username.
     * @param name the username to show
     */
    public void setUsername(String name) {
        usernameDisplay.setText(name);
    }

    /**
     * Sets the player's rating.
     * @param rating the rating to show
     */
    public void setRating(int rating) {
        ratingDisplay.setText("Rating: " + rating);
    }

    /**
     * Sets the player's profile picture.
     * @param photo the picture to show
     */
    public void setPhoto(ImageIcon photo) {
        photoCard.setIcon(photo);
    }

    /**
     * Sets the background color of the whole card.
     * @param color the background color
     */
    public void setBackgroundColor(Color color) {
        super.setBackground(color);
        textBox.setBackground(color);
    }

    /**
     * Sets the font of the text within the card.
     * @param font the desired <code>Font</code> for this component
     */
    public void setTextFont(Font font) {
        usernameDisplay.setFont(font);
        ratingDisplay.setFont(font);
    }

    /**
     * Sets the text color within the card.
     * @param color The desired <code>Color</code> for this component
     */
    public void setTextColor(Color color){
        usernameDisplay.setForeground(color);
        ratingDisplay.setForeground(color);
    }
}