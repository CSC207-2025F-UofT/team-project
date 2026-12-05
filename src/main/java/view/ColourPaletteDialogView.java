package view;

import interface_adapter.colour_palette.ColourPaletteState;
import interface_adapter.colour_palette.ColourPaletteViewModel;
import interface_adapter.colour_palette.ColourPaletteViewModelListener;
import interface_adapter.colour_palette.GeneratePaletteController;
import interface_adapter.colour_palette.SavePaletteController;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * The dialog for building a colour palette: pick a base colour and a scheme, generate colours with
 * The Color API, preview them as swatches, then save the palette to the open project.
 * The base colour can be typed, chosen in the colour picker, or picked from the canvas with the eyedropper.
 */
public class ColourPaletteDialogView extends JDialog implements ActionListener, ColourPaletteViewModelListener {

    /** Dropdown labels are mapped to the scheme modes The Color API expects. */
    private static final Map<String, String> SCHEMES = new LinkedHashMap<>();

    static {
        SCHEMES.put("Monochrome", "monochrome");
        SCHEMES.put("Monochrome (dark)", "monochrome-dark");
        SCHEMES.put("Monochrome (light)", "monochrome-light");
        SCHEMES.put("Analogic", "analogic");
        SCHEMES.put("Complement", "complement");
        SCHEMES.put("Analogic + complement", "analogic-complement");
        SCHEMES.put("Triad", "triad");
        SCHEMES.put("Quad", "quad");
    }

    private final ColourPaletteViewModel colourPaletteViewModel;
    private final GeneratePaletteController generatePaletteController;
    private final SavePaletteController savePaletteController;
    private final FreeDrawingPanel canvasPanel;

    // Top section
    private final ColourSwatchButton baseColourButton = new ColourSwatchButton(30);
    private final JButton eyedropperButton = new JButton(new EyedropperIcon());
    private final JTextField hexField = new JTextField(8);
    private final JComboBox<String> schemeBox = new JComboBox<>(SCHEMES.keySet().toArray(new String[0]));
    private final JButton generateButton = new JButton("Generate");

    // Preview of the generated colours
    private final JPanel swatchPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 8, 8));

    // Bottom section
    private final JButton cancelButton = new JButton("Cancel");
    private final JButton saveButton = new JButton("Save Palette");

    public ColourPaletteDialogView(Window owner, ColourPaletteViewModel colourPaletteViewModel,
                                   GeneratePaletteController generatePaletteController,
                                   SavePaletteController savePaletteController,
                                   FreeDrawingPanel canvasPanel) {
        super(owner, "Create Colour Palette", ModalityType.MODELESS);
        this.canvasPanel = canvasPanel;
        this.colourPaletteViewModel = colourPaletteViewModel;
        this.generatePaletteController = generatePaletteController;
        this.savePaletteController = savePaletteController;
        colourPaletteViewModel.addListener(this);

        final ColourPaletteState state = colourPaletteViewModel.getState();
        hexField.setText(state.getBaseColour());
        selectScheme(state.getSchemeType());
        updateBaseColourButton();

        final JPanel mainPanel = new JPanel(new BorderLayout(0, 12));
        mainPanel.setBorder(new EmptyBorder(16, 20, 16, 20));
        mainPanel.add(createTopPanel(), BorderLayout.NORTH);

        swatchPanel.setBorder(BorderFactory.createTitledBorder("Preview"));
        swatchPanel.setPreferredSize(new Dimension(460, 110));
        showSwatches(state.getPreviewColours());
        mainPanel.add(swatchPanel, BorderLayout.CENTER);

        final JPanel bottomPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        bottomPanel.add(cancelButton);
        bottomPanel.add(saveButton);
        mainPanel.add(bottomPanel, BorderLayout.SOUTH);

        baseColourButton.addActionListener(this);
        eyedropperButton.addActionListener(this);
        setDefaultCloseOperation(DO_NOTHING_ON_CLOSE);
        addWindowListener(new java.awt.event.WindowAdapter() {
            @Override
            public void windowClosing(java.awt.event.WindowEvent e) {
                close();
            }
        });
        hexField.addActionListener(this);
        hexField.getDocument().addDocumentListener(new javax.swing.event.DocumentListener() {
            @Override
            public void insertUpdate(javax.swing.event.DocumentEvent e) {
                updateBaseColourButton();
            }

            @Override
            public void removeUpdate(javax.swing.event.DocumentEvent e) {
                updateBaseColourButton();
            }

            @Override
            public void changedUpdate(javax.swing.event.DocumentEvent e) {
                updateBaseColourButton();
            }
        });
        generateButton.addActionListener(this);
        cancelButton.addActionListener(this);
        saveButton.addActionListener(this);

        setContentPane(mainPanel);
        pack();
        setLocationRelativeTo(owner);
    }

    private JPanel createTopPanel() {
        final JPanel topPanel = new JPanel(new GridBagLayout());
        final GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(4, 4, 4, 4);
        c.anchor = GridBagConstraints.WEST;

        baseColourButton.setToolTipText("Choose a colour");
        eyedropperButton.setToolTipText("Pick a colour from the canvas");
        eyedropperButton.setPreferredSize(new Dimension(34, 30));
        eyedropperButton.setEnabled(canvasPanel != null);

        // Base colour, swatch, hex, eyedropper
        c.gridy = 0;
        c.gridx = 0;
        topPanel.add(new JLabel("Base colour:"), c);
        c.gridx = 1;
        topPanel.add(baseColourButton, c);
        c.gridx = 2;
        topPanel.add(hexField, c);
        c.gridx = 3;
        topPanel.add(eyedropperButton, c);

        // Scheme dropdown, generate
        c.gridy = 1;
        c.gridx = 0;
        topPanel.add(new JLabel("Scheme:"), c);
        c.gridx = 1;
        c.gridwidth = 2;
        topPanel.add(schemeBox, c);
        c.gridx = 3;
        c.gridwidth = 1;
        topPanel.add(generateButton, c);

        return topPanel;
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        final Object source = e.getSource();
        if (source == baseColourButton) {
            final Color chosen = ColourPickerDialog.pickColour(this, currentBaseColour());
            if (chosen != null) {
                hexField.setText(ColourPickerDialog.toHex(chosen));
                updateBaseColourButton();
            }
        }
        else if (source == eyedropperButton) {
            setVisible(false);
            canvasPanel.pickColourOnce(picked -> {
                if (picked != null) {
                    hexField.setText(ColourPickerDialog.toHex(picked));
                    updateBaseColourButton();
                }
                setVisible(true);
                toFront();
            });
        }
        else if (source == hexField) {
            updateBaseColourButton();
        }
        else if (source == generateButton) {
            updateBaseColourButton();
            setCursor(Cursor.getPredefinedCursor(Cursor.WAIT_CURSOR));
            generatePaletteController.execute(hexField.getText().trim(), selectedScheme());
            setCursor(Cursor.getDefaultCursor());
        }
        else if (source == saveButton) {
            final ColourPaletteState state = colourPaletteViewModel.getState();
            savePaletteController.execute(state.getBaseColour(), state.getSchemeType(),
                    state.getPreviewColours());
        }
        else if (source == cancelButton) {
            close();
        }
    }

    @Override
    public void stateChanged() {
        final ColourPaletteState state = colourPaletteViewModel.getState();
        if (state.getError() != null) {
            JOptionPane.showMessageDialog(this, state.getError(), "Colour palette", JOptionPane.WARNING_MESSAGE);
            state.setError(null);
            return;
        }
        if (state.getMessage() != null) {
            state.setMessage(null);
            close();
            return;
        }
        showSwatches(state.getPreviewColours());
    }

    private void close() {
        colourPaletteViewModel.removeListener(this);
        dispose();
    }

    /**
     * Shows each colour as a square swatch with its hex code underneath.
     */
    private void showSwatches(List<String> colours) {
        swatchPanel.removeAll();
        if (colours.isEmpty()) {
            swatchPanel.add(new JLabel("Pick a base colour and scheme, then click Generate."));
        }
        for (String hex : colours) {
            final JPanel swatch = new JPanel(new BorderLayout(0, 2));
            final JPanel colour = new JPanel();
            colour.setBackground(Color.decode(hex));
            colour.setPreferredSize(new Dimension(50, 50));
            colour.setBorder(BorderFactory.createLineBorder(Color.GRAY));
            swatch.add(colour, BorderLayout.CENTER);
            final JLabel label = new JLabel(hex, SwingConstants.CENTER);
            label.setFont(label.getFont().deriveFont(10f));
            swatch.add(label, BorderLayout.SOUTH);
            swatchPanel.add(swatch);
        }
        saveButton.setEnabled(!colours.isEmpty());
        swatchPanel.revalidate();
        swatchPanel.repaint();
    }

    private void updateBaseColourButton() {
        baseColourButton.setColour(currentBaseColour());
    }

    /**
     * @return the colour typed in the hex box, or white if it isn't a valid hex code yet
     */
    private Color currentBaseColour() {
        final String text = hexField.getText().trim();
        return text.matches("#[0-9A-Fa-f]{6}") ? Color.decode(text) : Color.WHITE;
    }

    private String selectedScheme() {
        return SCHEMES.get((String) schemeBox.getSelectedItem());
    }

    private void selectScheme(String schemeType) {
        for (Map.Entry<String, String> entry : SCHEMES.entrySet()) {
            if (entry.getValue().equals(schemeType)) {
                schemeBox.setSelectedItem(entry.getKey());
            }
        }
    }
}