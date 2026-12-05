package view;

import entities.CountryGraph;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.Insets;
import java.net.URL;
import java.util.Locale;
import javax.swing.ImageIcon;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSeparator;
import javax.swing.JTextArea;
import javax.swing.JTextPane;
import javax.swing.UIManager;
import javax.swing.text.AbstractDocument;
import javax.swing.text.AttributeSet;
import javax.swing.text.BadLocationException;
import javax.swing.text.DefaultStyledDocument;
import javax.swing.text.LabelView;
import javax.swing.text.SimpleAttributeSet;
import javax.swing.text.StyleConstants;
import javax.swing.text.StyleContext;
import javax.swing.text.StyledEditorKit;
import javax.swing.text.View;
import javax.swing.text.ViewFactory;
import use_case.open_world_map.CountryStampSummary;

/** Displays the active passport's stamps for the selected map shape. */
public class WorldMapSideBarPanel extends JPanel {
    private final JLabel flag = new JLabel();
    private final JTextArea name = textArea();
    private static final AttributeSet BOLD =
            StyleContext.getDefaultStyleContext()
                    .addAttribute(SimpleAttributeSet.EMPTY, StyleConstants.Bold, true);
    private final JPanel countryHeader = new JPanel(new BorderLayout(0, 6));
    private final JPanel overview = new JPanel(new GridLayout(0, 1, 0, 2));
    private final JTextPane details = detailPane();
    private final JSeparator recordDivider = new JSeparator();

    /** Builds the side panel, empty until a country is selected. */
    public WorldMapSideBarPanel() {
        super(new BorderLayout(0, 8));
        setPreferredSize(new Dimension(220, 450));
        name.setFont(name.getFont().deriveFont(Font.BOLD, 16f));
        JPanel heading = new JPanel(new BorderLayout(6, 6));
        heading.add(flag, BorderLayout.WEST);
        heading.add(name, BorderLayout.CENTER);
        heading.add(new JSeparator(), BorderLayout.SOUTH);
        countryHeader.add(heading, BorderLayout.NORTH);
        countryHeader.add(overview, BorderLayout.CENTER);
        countryHeader.add(recordDivider, BorderLayout.SOUTH);
        add(countryHeader, BorderLayout.NORTH);
        JScrollPane scroll =
                new JScrollPane(
                        details,
                        JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED,
                        JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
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

    private static JTextPane detailPane() {
        JTextPane pane =
                new JTextPane() {
                    @Override
                    public boolean getScrollableTracksViewportWidth() {
                        return true;
                    }
                };
        pane.setEditorKit(
                new StyledEditorKit() {
                    @Override
                    public ViewFactory getViewFactory() {
                        ViewFactory standard = super.getViewFactory();
                        return element -> {
                            if (AbstractDocument.ContentElementName.equals(element.getName())) {
                                return new LabelView(element) {
                                    @Override
                                    public float getMinimumSpan(int axis) {
                                        // Let Swing split a word or URL longer than a whole line.
                                        return axis == View.X_AXIS ? 0 : super.getMinimumSpan(axis);
                                    }
                                };
                            }
                            return standard.create(element);
                        };
                    }
                });
        pane.setEditable(false);
        pane.setOpaque(false);
        pane.setMargin(new Insets(0, 0, 0, 0));
        pane.setFont(UIManager.getFont("Label.font").deriveFont(Font.PLAIN));
        return pane;
    }

    void clearSelection() {
        countryHeader.setVisible(false);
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

        countryHeader.setVisible(true);
        overview.removeAll();
        if (!country.getRegion().isBlank()) {
            addSummaryRow("Region", country.getRegion());
        }
        if (icon == null) {
            overview.add(new JLabel("Flag unavailable"));
        }
        addSummaryRow("Dish stamps", Integer.toString(summary.getStampCount()));
        recordDivider.setVisible(!summary.stamps.isEmpty());
        if (summary.stamps.isEmpty()) {
            details.setText("Not tried yet");
        } else {
            addSummaryRow(
                    "Average rating",
                    String.format(Locale.ROOT, "%.2f / 5", summary.averageRating.orElseThrow()));
            addSummaryRow("First tried", summary.firstTriedDate.orElseThrow().toString());
            addSummaryRow("Last tried", summary.lastTriedDate.orElseThrow().toString());
            DefaultStyledDocument records = new DefaultStyledDocument();
            for (CountryStampSummary.Stamp stamp : summary.stamps) {
                if (records.getLength() > 0) {
                    append(records, "\n", SimpleAttributeSet.EMPTY);
                }
                append(records, stamp.dish.name + "\n", BOLD);
                field(records, "Date", stamp.date.toString());
                field(records, "Rating", stamp.rating + "/5");
                String place = stamp.placeType.name();
                field(
                        records,
                        "Place",
                        place.charAt(0) + place.substring(1).toLowerCase(Locale.ROOT));
                if (stamp.restaurantName != null && !stamp.restaurantName.isBlank()) {
                    field(records, "Restaurant", stamp.restaurantName);
                }
                if (stamp.notes != null && !stamp.notes.isBlank()) {
                    field(records, "Notes", stamp.notes);
                }
            }
            details.setStyledDocument(records);
        }
        details.setCaretPosition(0);
        revalidate();
        repaint();
    }

    private void addSummaryRow(String label, String value) {
        JPanel row = new JPanel(new FlowLayout(FlowLayout.LEADING, 0, 0));
        JLabel caption = new JLabel(label + ": ");
        caption.setFont(caption.getFont().deriveFont(Font.BOLD));
        JLabel content = new JLabel(value);
        content.setFont(content.getFont().deriveFont(Font.PLAIN));
        row.add(caption);
        row.add(content);
        overview.add(row);
    }

    private static void field(DefaultStyledDocument document, String label, String value) {
        append(document, label + ": ", BOLD);
        append(document, value + "\n", SimpleAttributeSet.EMPTY);
    }

    private static void append(DefaultStyledDocument document, String text, AttributeSet style) {
        try {
            document.insertString(document.getLength(), text, style);
        } catch (BadLocationException ex) {
            throw new IllegalStateException(ex);
        }
    }

    private static ImageIcon flagFor(CountryGraph country) {
        String flagCode = country.getFlagCode();
        if (!flagCode.matches("[A-Z]{2,3}")) {
            return null;
        }
        URL image =
                WorldMapSideBarPanel.class.getResource(
                        "/flags/" + flagCode.toLowerCase(Locale.ROOT) + ".png");
        return image == null ? null : new ImageIcon(image, country.getName() + " flag");
    }
}
