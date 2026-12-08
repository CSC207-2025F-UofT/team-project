
package home.use_case.editDeck;

import home.entities.CardInfo;
import home.entities.CardInfoFactory;
import home.entities.DisplayBoard;
import home.entities.SpellInfo;
import home.entities.SpellInfoFactory;
import use_case.data_access.DeckDataAccessInterface;

import java.util.ArrayList;

public class EditDeckInteractor implements EditDeckInputBoundary {

    private final DisplayBoard board;
    private final DeckDataAccessInterface dataAccess;
    private final EditDeckOutputBoundary presenter;
    private final EditDeckOutputData.CardData[] monsterChoices;
    private final EditDeckOutputData.CardData[] spellChoices;

    public EditDeckInteractor(DisplayBoard board,
                              DeckDataAccessInterface dataAccess,
                              EditDeckOutputBoundary presenter) {
        this.board = board;
        this.dataAccess = dataAccess;
        this.presenter = presenter;

        String[] monsterNames = CardInfoFactory.allNames();
        monsterChoices = new EditDeckOutputData.CardData[monsterNames.length];

        for (int i = 0; i < monsterNames.length; i++) {
            monsterChoices[i] = monsterData(
                    CardInfoFactory.makeInfo(monsterNames[i])
            );
        }

        String[] spellNames = SpellInfoFactory.allNames();
        spellChoices = new EditDeckOutputData.CardData[spellNames.length];

        for (int i = 0; i < spellNames.length; i++) {
            spellChoices[i] = spellData(
                    SpellInfoFactory.makeInfo(spellNames[i])
            );
        }
    }

    @Override
    public void execute(String userID) {
        retrieveDeck(userID);
        present(-1, null);
        presenter.switchToDeckView();
    }

    @Override
    public ArrayList<String> retrieveDeck(String userID) {

        ArrayList<String> saved = dataAccess.getDeck(userID);

        if (saved == null) {
            saved = new ArrayList<>();
        }

        // Clear the existing board.
        String[] layout = board.getLayout();

        for (int r = 0; r < layout.length; r++) {
            for (int c = 0; c < layout[r].length(); c++) {
                board.removeCard(r, c);
            }
        }

        // Place each saved card in the first free slot of its kind.
        for (String quickName : saved) {
            placeInFirstFreeSlot(quickName);
        }

        return saved;
    }

    @Override
    public void addCard(int row, int col, String quickName) {

        int result;
        EditDeckOutputData.CardData attempted;

        if (SpellInfoFactory.exists(quickName)) {

            SpellInfo spell = SpellInfoFactory.makeInfo(quickName);
            result = board.addSpell(row, col, spell);
            attempted = spellData(spell);

        } else {

            CardInfo card = CardInfoFactory.makeInfo(quickName);
            result = board.addMonster(row, col, card);
            attempted = monsterData(card);
        }

        present(result, attempted);
    }

    @Override
    public void removeCard(int row, int col) {
        board.removeCard(row, col);
        present(-1, null);
    }

    /**
     * Saves the user's completed deck and returns to the home screen.
     */
    @Override
    public void saveDeck(String userID) {

        if (!isDeckFull()) {
            return;
        }

        ArrayList<String> deck = new ArrayList<>();

        for (CardInfo monster : board.getMonsters()) {
            deck.add(monster.getQuickName());
        }

        for (SpellInfo spell : board.getSpells()) {
            deck.add(spell.getQuickName());
        }

        dataAccess.saveDeck(userID, deck);

        presenter.returnHome();
    }

    /**
     * Checks whether every monster and spell slot is filled.
     */
    private boolean isDeckFull() {

        String[] layout = board.getLayout();

        for (int r = 0; r < layout.length; r++) {
            for (int c = 0; c < layout[r].length(); c++) {

                char tile = layout[r].charAt(c);

                if (tile == 'M' && board.getMonster(r, c) == null) {
                    return false;
                }

                if (tile == 'S' && board.getSpell(r, c) == null) {
                    return false;
                }
            }
        }

        return true;
    }

    /**
     * Puts a saved card in the first empty slot of its kind.
     * A name that no longer exists is skipped.
     */
    private void placeInFirstFreeSlot(String quickName) {

        boolean spell = SpellInfoFactory.exists(quickName);
        char tile = spell ? 'S' : 'M';
        String[] layout = board.getLayout();

        try {
            for (int r = 0; r < layout.length; r++) {
                for (int c = 0; c < layout[r].length(); c++) {

                    if (layout[r].charAt(c) == tile
                            && board.getMonster(r, c) == null
                            && board.getSpell(r, c) == null) {

                        if (spell) {
                            board.addSpell(
                                    r, c,
                                    SpellInfoFactory.makeInfo(quickName)
                            );
                        } else {
                            board.addMonster(
                                    r, c,
                                    CardInfoFactory.makeInfo(quickName)
                            );
                        }

                        return;
                    }
                }
            }
        } catch (IllegalArgumentException e) {
            // The saved card no longer exists in the factories.
        }
    }

    /**
     * Sends the current board and available cards to the presenter.
     */
    private void present(int result,
                         EditDeckOutputData.CardData attempted) {

        EditDeckOutputData.CardData[][] slots =
                new EditDeckOutputData.CardData
                        [DisplayBoard.ROWS][DisplayBoard.COLS];

        for (int r = 0; r < DisplayBoard.ROWS; r++) {
            for (int c = 0; c < DisplayBoard.COLS; c++) {

                CardInfo monster = board.getMonster(r, c);
                SpellInfo spell = board.getSpell(r, c);

                if (monster != null) {
                    slots[r][c] = monsterData(monster);
                } else if (spell != null) {
                    slots[r][c] = spellData(spell);
                }
            }
        }

        presenter.present(new EditDeckOutputData(
                board.getLayout(),
                slots,
                monsterChoices,
                spellChoices,
                result,
                attempted
        ));
    }

    private static EditDeckOutputData.CardData monsterData(CardInfo card) {

        return new EditDeckOutputData.CardData(
                card.getQuickName(),
                card.getFullName(),
                false,
                card.getAbilityCost(),
                card.getHp(),
                card.getAtk(),
                card.getAbilityDescription(),
                false
        );
    }

    private static EditDeckOutputData.CardData spellData(SpellInfo spell) {

        return new EditDeckOutputData.CardData(
                spell.getQuickName(),
                spell.getFullName(),
                true,
                0,
                0,
                0,
                spell.getDescription(),
                spell.isHarmful()
        );
    }
}
