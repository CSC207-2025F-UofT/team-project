package framework_and_drivers.gui;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;

import java.awt.Color;
import java.awt.Component;
import java.awt.Container;
import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.List;
import javax.swing.ImageIcon;
import javax.swing.JLabel;

import framework_and_drivers.gui.PlayerCard;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class PlayerCardTest {

    private PlayerCard card;

    @BeforeEach
    void setUp() {
        card = new PlayerCard();
    }

    static List<JLabel> labels(Container container) {
        List<JLabel> found = new ArrayList<>();
        for (Component child : container.getComponents()) {
            if (child instanceof JLabel) {
                found.add((JLabel) child);
            } else if (child instanceof Container) {
                found.addAll(labels((Container) child));
            }
        }
        return found;
    }

    @Test
    void startsWithPlaceholderText() {
        List<JLabel> labels = labels(card);

        assertNull(labels.get(0).getIcon());
        assertEquals("No user loaded", labels.get(1).getText());
        assertEquals("Rating: 0", labels.get(2).getText());
    }

    @Test
    void setUsernameShowsTheName() {
        card.setUsername("enoch");

        assertEquals("enoch", labels(card).get(1).getText());
    }

    @Test
    void setRatingShowsTheRatingWithLabel() {
        card.setRating(1500);

        assertEquals("Rating: 1500", labels(card).get(2).getText());
    }

    @Test
    void setPhotoShowsThePicture() {
        ImageIcon photo = new ImageIcon(new BufferedImage(10, 10, BufferedImage.TYPE_INT_RGB));

        card.setPhoto(photo);

        assertSame(photo, labels(card).get(0).getIcon());
    }

    @Test
    void setBackgroundColorColorsTheWholeCard() {
        card.setBackgroundColor(Color.BLACK);

        assertEquals(Color.BLACK, card.getBackground());
        assertEquals(Color.BLACK, labels(card).get(1).getParent().getBackground());
    }
}