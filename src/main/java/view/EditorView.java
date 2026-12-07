package view;

import entity.TextStyle;
import interface_adapter.editor.EditorViewModel;
import interface_adapter.format_text.FormatTextController;
import interface_adapter.load_fonts.LoadFontsController;

// Added for data persistence use cases
import interface_adapter.open_document.OpenDocumentState;
import interface_adapter.save_document.SavingController;
import interface_adapter.create_document.CreationController;
import interface_adapter.open_document.OpeningViewModelListener;
import interface_adapter.open_document.OpeningViewModel;
import interface_adapter.open_document.OpeningController;
// End
import interface_adapter.logout.LogoutController;

import interface_adapter.spellcheck.SpellcheckController;
import interface_adapter.spellcheck.SpellcheckViewModel;
import view.spellcheck.SpellcheckView;

import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import javax.swing.*;
import javax.swing.text.*;
import java.awt.*;
import java.util.List;

/**/

public class EditorView extends JPanel implements EditorViewModel.Listener, OpeningViewModelListener {
    private final EditorViewModel viewModel;
    private final JTextPane textPane = new JTextPane();
    private final JToggleButton boldBtn = new JToggleButton("B");
    private final JToggleButton italicBtn = new JToggleButton("I");
    private final JComboBox<String> fontBox = new JComboBox<>(new String[]{"Serif"});

    private FormatTextController formatController;
    private LoadFontsController loadFontsController;

    private boolean updatingToolbar = false;

    // Added
    private final JButton saveBtn = new JButton("Save Document");
    private final JButton createDocBtn = new JButton("Create Document");
    private final JComboBox<String> openDocBox = new JComboBox<>(new String[]{"Open Document"});

    private final JButton spellcheckBtn = new JButton("Spellcheck");
    private SpellcheckController spellcheckController;
    private SpellcheckView spellcheckView;

    private String currentDocumentName;
    private String currentUser;
    private SavingController savingController;
    private CreationController creationController;
    private OpeningController openingController;
    private final OpeningViewModel openingViewModel;
    private boolean updatingDocuments = false;
    // End

    // Added for logout
    private final JButton logoutBtn = new JButton("Log out");
    private LogoutController logoutController;
    // End

    public EditorView(EditorViewModel viewModel, OpeningViewModel openingViewModel){
        this.viewModel = viewModel;
        this.openingViewModel = openingViewModel;
        viewModel.setListener(this);
        openingViewModel.addListener(this);
        setLayout(new BorderLayout());

        /*Default*/
        Style defaultStyle = textPane.getStyledDocument().getStyle(StyleContext.DEFAULT_STYLE);
        StyleConstants.setFontFamily(defaultStyle, "Serif");
        StyleConstants.setFontSize(defaultStyle, 16);

        boldBtn.setFont(boldBtn.getFont().deriveFont(Font.BOLD));
        italicBtn.setFont(italicBtn.getFont().deriveFont(Font.ITALIC));
        fontBox.setPrototypeDisplayValue("Abcdefghijklmnopqrstuvwxyz");
        fontBox.setMaximumSize(new Dimension(240, 30));
        boldBtn.setFocusable(false);
        italicBtn.setFocusable(false);
        fontBox.setFocusable(false);
        openDocBox.setPreferredSize(new Dimension(160, 30));
        openDocBox.setMaximumSize(new Dimension(160, 30));

        boldBtn.addActionListener(e -> {
            int[] r = targetRange();
            formatController.toggleBold(r[0], r[1], styleAt(r));
        });
        italicBtn.addActionListener(e -> {
            int[] r = targetRange();
            formatController.toggleItalic(r[0], r[1], styleAt(r));
        });
        fontBox.addActionListener(e -> {
            if(updatingToolbar){
                return;
            }
            int[] r = targetRange();
            TextStyle current = styleAt(r);
            String chosen = (String) fontBox.getSelectedItem();
            runInBackground(() -> formatController.changeFont(r[0], r[1], current, chosen));
        });

        // Added
        saveBtn.addActionListener(e -> {
            if (savingController == null || currentDocumentName == null) {
                JOptionPane.showMessageDialog(
                        this,
                        "Unable to save: controller or document name is missing.",
                        "Save Error",
                        JOptionPane.ERROR_MESSAGE
                );
                return;
            }

            String contents = textPane.getText();

            savingController.execute(currentDocumentName, contents);

            JOptionPane.showMessageDialog(
                    this,
                    "Document saved successfully.",
                    "Save Successful",
                    JOptionPane.INFORMATION_MESSAGE
            );
        });

        createDocBtn.addActionListener(e -> {
            if (savingController == null || currentUser == null) {
                JOptionPane.showMessageDialog(
                        this,
                        "Unable to save: controller or current user is missing.",
                        "Save Error",
                        JOptionPane.ERROR_MESSAGE
                );
                return;
            }
            String documentName = JOptionPane.showInputDialog(
                    this,
                    "Enter a name for your new document:",
                    "Create New Document",
                    JOptionPane.PLAIN_MESSAGE
            );

            if (documentName == null) {
                return; // User clicked Cancel
            }

            documentName = documentName.trim();

            if (documentName.isEmpty()) {
                JOptionPane.showMessageDialog(
                        this,
                        "Document name cannot be empty.",
                        "Invalid Name",
                        JOptionPane.ERROR_MESSAGE
                );
                return;
            }

            creationController.execute(documentName, currentUser);
        });

        openDocBox.addActionListener(e -> {
            if (updatingDocuments) {
                return;
            }

            String selectedDocument =
                    (String) openDocBox.getSelectedItem();

            if (selectedDocument != null
                    && !selectedDocument.equals("Open Document")
                    && openingController != null
                    && currentUser != null) {

                openingController.execute(selectedDocument, currentUser);
            }
        });
        //

        logoutBtn.addActionListener(e -> {
            if (logoutController != null) {
                logoutController.execute();
            }
        });

        spellcheckBtn.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                if (spellcheckController != null) {
                    spellcheckController.execute(textPane.getText());
                }
            }
        });

        textPane.addCaretListener(e -> SwingUtilities.invokeLater(this::reportStyle));

        JToolBar bar = new JToolBar();
        bar.setFloatable(false);
        bar.add(boldBtn);
        bar.add(italicBtn);
        bar.addSeparator();
        bar.add(fontBox);

        // Added
        bar.add(saveBtn);
        bar.add(createDocBtn);
        bar.add(openDocBox);
        //

        bar.add(spellcheckBtn);
        bar.addSeparator();
        bar.add(logoutBtn);

        add(bar, BorderLayout.NORTH);
        add(new JScrollPane(textPane), BorderLayout.CENTER);
    }

    public void setFormatController(FormatTextController c){
        this.formatController = c;
    }

    public void setLoadFontsController(LoadFontsController c){
        this.loadFontsController = c;
    }

    // Added
    public void setSavingController(SavingController savingController) {
        this.savingController = savingController;
    }

    public void setCreationController(CreationController creationController) {
        this.creationController = creationController;
    }

    public void setOpeningController(OpeningController openingController) {
        this.openingController = openingController;

        if (openingController != null && currentUser != null) {
            openingController.loadAccessibleDocuments(currentUser);
        }
    }

    public void setLogoutController(LogoutController logoutController) {
        this.logoutController = logoutController;
    }

    public void setSpellcheckController(SpellcheckController spellcheckController,
                                        SpellcheckViewModel spellcheckViewModel) {
        this.spellcheckController = spellcheckController;
        this.spellcheckView = new SpellcheckView(spellcheckViewModel, this.textPane);
        this.spellcheckView.setVisible(false);
        add(this.spellcheckView, BorderLayout.EAST);
        revalidate();
    }

    public void setCurrentDocumentName(String currentDocumentName) {
        this.currentDocumentName = currentDocumentName;
    }

    public void setCurrentUser(String currentUser) {
        this.currentUser = currentUser;

        if (openingController != null && currentUser != null) {
            openingController.loadAccessibleDocuments(currentUser);
        }
    }

    public void onAccessibleDocumentsLoaded(List<String> documentNames) {
        SwingUtilities.invokeLater(() -> {
            updatingDocuments = true;

            DefaultComboBoxModel<String> model = new DefaultComboBoxModel<>();
            model.addElement("Open Document");

            for (String name : documentNames) {
                model.addElement(name);
            }

            openDocBox.setModel(model);
            openDocBox.setSelectedIndex(0);

            updatingDocuments = false;
        });
    }

    @Override
    public void accessibleDocumentsChanged() {
        SwingUtilities.invokeLater(() -> {
            updatingDocuments = true;

            DefaultComboBoxModel<String> model =
                    new DefaultComboBoxModel<>();

            model.addElement("Open Document");

            for (String name :
                    openingViewModel.getAccessibleDocumentNames()) {
                model.addElement(name);
            }

            openDocBox.setModel(model);
            openDocBox.setSelectedIndex(0);

            updatingDocuments = false;
        });
    }

    @Override
    public void stateChanged() {
        SwingUtilities.invokeLater(() -> {
            OpenDocumentState state = openingViewModel.getState();

            textPane.setText(state.getContents());
            currentDocumentName = state.getName();
        });
    }
    //

    public void loadFonts(){
        runInBackground(() -> loadFontsController.execute());
    }

    /*The selection, otherwise the word under the cursor, otherwise an empty range at the cursor*/
    private int[] targetRange(){
        int start = textPane.getSelectionStart();
        int end = textPane.getSelectionEnd();
        if(start != end){
            return new int[]{start, end};
        }
        int caret = textPane.getCaretPosition();
        try{
            int ws = Utilities.getWordStart(textPane, caret);
            int we = Utilities.getWordEnd(textPane, caret);
            String raw = textPane.getDocument().getText(ws, we - ws);
            int lead = raw.length() - raw.stripLeading().length();
            int trail = raw.length() - raw.stripTrailing().length();
            if(lead + trail < raw.length()){ //the range contains a real word
                return new int[]{ws + lead, we - trail};
            }
        }catch(BadLocationException ex){
            //use the cursor only
        }
        return new int[]{caret, caret};
    }

    private TextStyle styleAt(int[] range){
        AttributeSet a;
        if(range[0] != range[1]){
            a = textPane.getStyledDocument().getCharacterElement(range[0]).getAttributes();
        } else{
            a = textPane.getInputAttributes(); //style of the next typed character
        }
        return new TextStyle(StyleConstants.isBold(a), StyleConstants.isItalic(a),
                StyleConstants.getFontFamily(a));
    }

    private void reportStyle(){
        if(formatController == null){
            return;
        }
        int[] r = targetRange();
        formatController.reportStyle(r[0], r[1], styleAt(r));
    }

    private void runInBackground(Runnable task){
        new SwingWorker<Void, Void>(){
            @Override
            protected Void doInBackground(){
                task.run();
                return null;
            }
        }.execute();
    }

    @Override
    public void onFormatChanged(){
        SwingUtilities.invokeLater(() -> { //UI changes must happen on the Swing thread
            SimpleAttributeSet attrs = new SimpleAttributeSet();
            boolean hasChange = false;
            if(viewModel.getApplyBold() != null){
                StyleConstants.setBold(attrs, viewModel.getApplyBold());
                hasChange = true;
            }
            if(viewModel.getApplyItalic() != null){
                StyleConstants.setItalic(attrs, viewModel.getApplyItalic());
                hasChange = true;
            }
            if(viewModel.getApplyFont() != null){
                StyleConstants.setFontFamily(attrs, viewModel.getApplyFont());
                hasChange = true;
            }
            if(hasChange){
                int length = viewModel.getEnd() - viewModel.getStart();
                if(length > 0){
                    textPane.getStyledDocument().setCharacterAttributes(
                            viewModel.getStart(), length, attrs, false); //false = merge, don't reset
                }
                if(textPane.getSelectionStart() == textPane.getSelectionEnd()){
                    textPane.getInputAttributes().addAttributes(attrs); //style the next typed text
                }
            }
            TextStyle shown = viewModel.getShownStyle(); //light up the toolbar
            updatingToolbar = true;
            boldBtn.setSelected(shown.isBold());
            italicBtn.setSelected(shown.isItalic());
            fontBox.setSelectedItem(shown.getFontFamily());
            updatingToolbar = false;
        });
    }

    @Override
    public void onFontsLoaded(){
        SwingUtilities.invokeLater(() -> {
            updatingToolbar = true;
            DefaultComboBoxModel<String> model = new DefaultComboBoxModel<>();
            model.addElement("Serif");
            for(String family : viewModel.getFonts()){
                if(!family.equals("Serif")){
                    model.addElement(family);
                }
            }
            fontBox.setModel(model);
            fontBox.setSelectedItem("Serif");
            updatingToolbar = false;
        });
    }
}