package view;

import interface_adapter.find_matches.FindMatchesViewModel;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.DefaultListModel;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JPanel;
import javax.swing.JScrollPane;

import java.awt.Component;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.event.ActionListener;
import java.beans.PropertyChangeEvent;
import java.beans.PropertyChangeListener;

/**
 * Displays potential matches ranked by quiz answer similarity.
 */
public class FindMatchesView extends JPanel
        implements PropertyChangeListener {

    private static final int PADDING = 16;
    private static final float TITLE_SIZE = 24f;

    private final FindMatchesViewModel viewModel;

    private final JLabel titleLabel =
            new JLabel("Your Library Matches");

    private final JLabel libraryLabel = new JLabel(" ");
    private final JLabel messageLabel = new JLabel(" ");

    private final DefaultListModel<String> matchRows =
            new DefaultListModel<>();

    private final JList<String> matchList =
            new JList<>(matchRows);

    private final JButton backButton =
            new JButton("Back");

    public FindMatchesView(FindMatchesViewModel viewModel) {
        this.viewModel = viewModel;
        viewModel.addPropertyChangeListener(this);

        setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));

        setBorder(BorderFactory.createEmptyBorder(
                PADDING, PADDING, PADDING, PADDING));

        titleLabel.setFont(titleLabel.getFont()
                .deriveFont(Font.BOLD, TITLE_SIZE));

        JScrollPane matchScroll = new JScrollPane(matchList);

        matchScroll.setBorder(
                BorderFactory.createTitledBorder(
                        "Ranked matches"));

        matchScroll.setPreferredSize(
                new Dimension(340, 200));

        titleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        libraryLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        messageLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        matchScroll.setAlignmentX(Component.CENTER_ALIGNMENT);
        backButton.setAlignmentX(Component.CENTER_ALIGNMENT);

        add(titleLabel);
        add(Box.createVerticalStrut(PADDING));

        add(libraryLabel);
        add(Box.createVerticalStrut(PADDING));

        add(messageLabel);
        add(Box.createVerticalStrut(PADDING));

        add(matchScroll);
        add(Box.createVerticalStrut(PADDING));

        add(backButton);
    }

    public void addBackListener(ActionListener listener) {
        backButton.addActionListener(listener);
    }

    @Override
    public void propertyChange(PropertyChangeEvent evt) {
        matchRows.clear();

        if (viewModel.getError() != null) {
            libraryLabel.setText(" ");
            messageLabel.setText(viewModel.getError());
        } else {
            libraryLabel.setText(
                    viewModel.getLibraryName());

            if (viewModel.getRows().isEmpty()) {
                messageLabel.setText(
                        "No matches found yet.");
            } else {
                messageLabel.setText(
                        "Meet others who matched with your library!");

                for (String row : viewModel.getRows()) {
                    matchRows.addElement(row);
                }
            }
        }

        revalidate();
        repaint();
    }
}
