package view;

import interface_adapter.ViewManagerModel;
import interface_adapter.folder.FolderViewModel;
import interface_adapter.new_deck.NewDeckViewModel;
import interface_adapter.study.StudyViewModel;
import view.components.CardSummary;
import view.components.DeckDialogs;
import view.components.TileButton;

import javax.swing.*;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * TEMPORARY. This does what MyFrame used to do for features that are not use cases yet.
 * Delete each part as its use case (add_deck, add_folder, explore_decks, start_study,
 * ask_assistant) is implemented, with a controller called from the view instead.
 */
public class TemporaryWiring {
    private final int width;
    private final ViewManagerModel viewManagerModel;
    private final SlidingViewManager viewManager;
    private final NewDeckViewModel newDeckViewModel;
    private final MainPanel mainPanel;
    private final FreeAccessDecksPanel freeAccessPanel;
    private final NewDeckPanel newDeckPanel;
    private final ChatbotPanel chatbotPanel;
    private final StudyPanel studyPanel;

    private java.util.function.Consumer<TileButton> onDeckOpened;   // set by AppBuilder once the use cases exist

    private java.util.function.Function<Integer, List<CardSummary>> cardsOfDeck;   // set by AppBuilder

    private final Map<TileButton, String> folderViewNames = new HashMap<>();
    private final Map<String, FolderPanel> folderPanels = new HashMap<>();
    private int nextFolderId = 1;

    public TemporaryWiring(int width, ViewManagerModel viewManagerModel, SlidingViewManager viewManager,
                           NewDeckViewModel newDeckViewModel, MainPanel mainPanel,
                           FreeAccessDecksPanel freeAccessPanel, NewDeckPanel newDeckPanel,
                           ChatbotPanel chatbotPanel, StudyPanel studyPanel) {
        this.width = width;
        this.viewManagerModel = viewManagerModel;
        this.viewManager = viewManager;
        this.newDeckViewModel = newDeckViewModel;
        this.mainPanel = mainPanel;
        this.freeAccessPanel = freeAccessPanel;
        this.newDeckPanel = newDeckPanel;
        this.chatbotPanel = chatbotPanel;
        this.studyPanel = studyPanel;
    }

    public void install() {
        // home menu
        mainPanel.setOnMenuClicked(name -> {
            if (name.equals("Study Mode")) startStudyFlow();
            else System.out.println(name);                       // Import Deck / Export Deck for now
        });

        // clicking a deck tile (home or inside a folder) opens that deck
        mainPanel.setOnDeckOpened(this::deckOpened);

        // folders
        mainPanel.setOnFolderOpened(this::openFolder);
        mainPanel.setOnNewFolderClicked(() -> {
            String name = JOptionPane.showInputDialog(mainPanel, "Name your new folder:", "New folder");
            if (name == null || name.trim().isEmpty()) return;      // cancelled: stay on the home screen
            openFolder(mainPanel.addFolder(name.trim()));
        });

        // new deck: AppBuilder.addAddDeckUseCase() sends the Create choice to the Add Deck use case,
        // and calls deckCreated(...) below once the deck has been saved.
        newDeckPanel.setOnAccessDeck(code ->
                System.out.println("Access deck with permission: " + code));   // replace once decks have data behind them

        // assistant
        chatbotPanel.setOnPromptSubmitted(text -> System.out.println("Prompt: " + text));
    }

    /** Set by AppBuilder: what to do when the user clicks a deck tile. */
    public void setOnDeckOpened(java.util.function.Consumer<TileButton> c) {
        this.onDeckOpened = c;
    }

    /** Set by AppBuilder: how to get the cards of a deck, for Study Mode. */
    public void setCardLookup(java.util.function.Function<Integer, List<CardSummary>> lookup) {
        this.cardsOfDeck = lookup;
    }

    /** A deck was renamed: update its tile on the home screen and in every folder. */
    public void renameDeck(int deckId, String name) {
        mainPanel.renameDeck(deckId, name);
        for (FolderPanel panel : folderPanels.values()) panel.renameDeck(deckId, name);
    }

    private void deckOpened(TileButton tile) {
        if (onDeckOpened != null) onDeckOpened.accept(tile);
    }

    /**
     * Called after the Add Deck use case has saved a deck: puts a tile for it where the user came from
     * (home or a folder), lists it on the free page if public, and goes back there.
     */
    public void deckCreated(int deckId, DeckDialogs.NewDeck info) {
        String origin = newDeckViewModel.getState().getOriginView();
        FolderPanel folder = folderPanels.get(origin);
        if (folder != null) folder.addDeck(info, deckId);
        else mainPanel.addDeck(info, deckId);

        if (info.isPublic) freeAccessPanel.addDeck(info.name);

        viewManagerModel.navigate(origin, false);
    }

    // one FolderPanel per folder tile, created on first open and registered under its own view name
    private void openFolder(TileButton tile) {
        String viewName = folderViewNames.computeIfAbsent(tile, t -> {
            String name = FolderViewModel.viewNameFor(nextFolderId++);
            FolderPanel panel = new FolderPanel(width, viewManagerModel, newDeckViewModel, name);
            panel.setOnDeckOpened(this::deckOpened);
            viewManager.register(name, panel);
            folderPanels.put(name, panel);
            return name;
        });
        viewManagerModel.navigate(viewName, true);
    }

    // ----- study flow -----
    /** One deck the user can study, and where it lives. toString() is what the picker shows. */
    private static final class StudyChoice {
        final int deckId;
        final String deckName;
        final String label;

        StudyChoice(int deckId, String deckName, String folderName) {
            this.deckId = deckId;
            this.deckName = deckName;
            this.label = folderName == null ? deckName : deckName + "  (in " + folderName + ")";
        }

        @Override
        public String toString() {
            return label;
        }
    }

    /** Every deck on the home screen, then every deck inside each folder that still exists. */
    private List<StudyChoice> collectStudyChoices() {
        List<StudyChoice> choices = new java.util.ArrayList<>();
        for (TileButton deck : mainPanel.getDeckTiles()) {
            choices.add(new StudyChoice(deck.getDeckId(), deck.getText(), null));
        }
        for (Map.Entry<TileButton, String> entry : folderViewNames.entrySet()) {
            TileButton folderTile = entry.getKey();
            if (!mainPanel.hasTile(folderTile)) continue;          // folder was deleted
            FolderPanel panel = folderPanels.get(entry.getValue());
            if (panel == null) continue;
            for (TileButton deck : panel.getDeckTiles()) {
                choices.add(new StudyChoice(deck.getDeckId(), deck.getText(), folderTile.getText()));
            }
        }
        return choices;
    }

    private void startStudyFlow() {
        List<StudyChoice> decks = collectStudyChoices();
        if (decks.isEmpty()) {
            JOptionPane.showMessageDialog(mainPanel, "Create a deck first.");
            return;
        }

        // step 1: pick a deck (home screen or inside a folder)
        Object picked = JOptionPane.showInputDialog(mainPanel, "Choose a deck to study:", "Study Mode",
                JOptionPane.QUESTION_MESSAGE, null, decks.toArray(), decks.get(0));
        if (picked == null) return;
        StudyChoice choice = (StudyChoice) picked;
        String deck = choice.deckName;

        List<CardSummary> cards = cardsOfDeck == null ? List.of() : cardsOfDeck.apply(choice.deckId);
        int total = cards.size();
        if (total <= 0) {
            JOptionPane.showMessageDialog(mainPanel, "\"" + deck + "\" has no cards yet.");
            return;
        }

        // step 2: standard mode or card select
        String[] modes = {"Standard", "Card select", "Cancel"};
        int mode = JOptionPane.showOptionDialog(mainPanel,
                "How do you want to study \"" + deck + "\"?", "Study mode",
                JOptionPane.DEFAULT_OPTION, JOptionPane.QUESTION_MESSAGE, null, modes, modes[0]);
        if (mode == JOptionPane.CLOSED_OPTION || mode == 2) return;

        // step 3: card select asks which cards
        List<Integer> positions;
        if (mode == 0) {
            positions = new java.util.ArrayList<>();
            for (int i = 1; i <= total; i++) positions.add(i);       // standard: every card
        } else {
            positions = askCardPositions(total);
            if (positions == null) return;
        }

        // step 4: go to the study view
        List<CardSummary> selected = new java.util.ArrayList<>();
        for (int position : positions) selected.add(cards.get(position - 1));
        studyPanel.startSession(choice.deckId, deck, modes[mode], selected);
        viewManagerModel.navigate(StudyViewModel.VIEW_NAME, true);
    }

    private List<Integer> askCardPositions(int total) {
        String prompt = "Enter card positions (1-" + total + "), e.g. 1, 3, 5-8:";
        String input = "";
        while (true) {
            input = JOptionPane.showInputDialog(mainPanel, prompt, input);
            if (input == null) return null;
            List<Integer> parsed = parsePositions(input, total);
            if (parsed != null) return parsed;
            JOptionPane.showMessageDialog(mainPanel,
                    "Please enter numbers from 1 to " + total + ", like 1, 3, 5-8.",
                    "Invalid selection", JOptionPane.WARNING_MESSAGE);
        }
    }

    /** "1, 3, 5-8" -> [1, 3, 5, 6, 7, 8]; null if anything is invalid or out of range. */
    static List<Integer> parsePositions(String input, int total) {
        java.util.Set<Integer> result = new java.util.LinkedHashSet<>();
        try {
            for (String part : input.split(",")) {
                part = part.trim();
                if (part.isEmpty()) continue;
                if (part.contains("-")) {
                    String[] r = part.split("-");
                    if (r.length != 2) return null;
                    int a = Integer.parseInt(r[0].trim());
                    int b = Integer.parseInt(r[1].trim());
                    if (a > b) { int t = a; a = b; b = t; }
                    if (a < 1 || b > total) return null;
                    for (int i = a; i <= b; i++) result.add(i);
                } else {
                    int n = Integer.parseInt(part);
                    if (n < 1 || n > total) return null;
                    result.add(n);
                }
            }
        } catch (NumberFormatException e) {
            return null;
        }
        return result.isEmpty() ? null : new java.util.ArrayList<>(result);
    }
}
