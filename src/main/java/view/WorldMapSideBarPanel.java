package view;

import entities.CountryGraph;
import use_case.open_world_map.CountryStampSummary;

import javax.swing.*;
import java.awt.*;
import java.net.URL;
import java.util.Locale;

/** Displays the active passport's stamps for the selected map shape. */
public class WorldMapSideBarPanel extends JPanel {
    private final JLabel flag = new JLabel();
    private final JTextArea name = textArea();
    private final JTextArea details = textArea();

    public WorldMapSideBarPanel() {
        super(new BorderLayout(0, 8));
        setPreferredSize(new Dimension(220, 450));
        name.setFont(name.getFont().deriveFont(Font.BOLD, 16f));
        JPanel heading = new JPanel(new BorderLayout(6, 0));
        heading.add(flag, BorderLayout.WEST);
        heading.add(name, BorderLayout.CENTER);
        add(heading, BorderLayout.NORTH);
        JScrollPane scroll = new JScrollPane(details);
        scroll.setBorder(null);
        scroll.setOpaque(false);
        scroll.getViewport().setOpaque(false);
        add(scroll, BorderLayout.CENTER);
        clearSelection();
    }

    private static JTextArea textArea() {
        JTextArea text = new JTextArea();
        text.setEditable(false);
        text.setLineWrap(true);
        text.setWrapStyleWord(true);
        text.setOpaque(false);
        text.setFont(UIManager.getFont("Label.font"));
        return text;
    }

    void clearSelection() {
        flag.setIcon(null);
        flag.setToolTipText(null);
        name.setText("");
        details.setText("Select a country on the map.");
    }

    void showCountry(CountryGraph country, CountryStampSummary summary) {
        name.setText(country.getName());
        ImageIcon icon = flagFor(country);
        flag.setIcon(icon);
        flag.setToolTipText(icon == null ? null : icon.getDescription());

        StringBuilder text = new StringBuilder();
        if (!country.getRegion().isBlank()) {
            text.append("Region: ").append(country.getRegion()).append('\n');
        }
        if (icon == null) {
            text.append("Flag unavailable\n");
        }
        text.append("Dish stamps: ").append(summary.getStampCount());
        if (summary.stamps.isEmpty()) {
            text.append("\n\nNot tried yet");
        } else {
            text.append("\nAverage rating: ").append(String.format(Locale.ROOT, "%.2f / 5",
                    summary.averageRating.orElseThrow()));
            text.append("\nFirst tried: ").append(summary.firstTriedDate.orElseThrow());
            for (CountryStampSummary.Stamp stamp : summary.stamps) {
                text.append("\n\n").append(stamp.dish.name)
                        .append('\n').append(stamp.date).append(" · ").append(stamp.rating).append("/5")
                        .append('\n').append(stamp.placeType);
                if (stamp.restaurantName != null && !stamp.restaurantName.isBlank()) {
                    text.append(" · ").append(stamp.restaurantName);
                }
                if (stamp.notes != null && !stamp.notes.isBlank()) {
                    text.append('\n').append(stamp.notes);
                }
            }
        }
        details.setText(text.toString());
        details.setCaretPosition(0);
    }

    private static ImageIcon flagFor(CountryGraph country) {
        String flagCode = country.getFlagCode();
        if (!flagCode.matches("[A-Z]{2,3}")) {
            return null;
        }
        URL image = WorldMapSideBarPanel.class.getResource("/flags/" + flagCode.toLowerCase(Locale.ROOT) + ".png");
        return image == null ? null : new ImageIcon(image, country.getName() + " flag");
    }
}
