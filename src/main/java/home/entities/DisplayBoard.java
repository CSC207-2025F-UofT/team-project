package home.entities;

import java.util.ArrayList;
import java.util.List;

/**
 * Entity: the deck being built on the deck screen, and the rules for which card goes in which slot.
 * No Swing or AWT here.
 */
public class DisplayBoard {

    // 'M' = a monster slot, 'S' = a spell slot, '.' = a gap (nothing can go there).
    // 10 monster slots and 5 spell slots.
    private static final String[] LAYOUT = {
            "MMS.S",
            "MM...",
            "MM.S.",
            "MM...",
            "MMS.S"
    };

    public static final int ROWS = LAYOUT.length;
    public static final int COLS = LAYOUT[0].length();

    // null where a slot is empty, a gap, or the other kind of slot
    private final CardInfo[][] monsters = new CardInfo[ROWS][COLS];
    private final SpellInfo[][] spells = new SpellInfo[ROWS][COLS];

    public int addMonster(int row, int col, CardInfo card) {
        char tile = LAYOUT[row].charAt(col);
        int result = 2;
        if (tile == 'M') {
            monsters[row][col] = card;
            result = 0;
        } else if (tile == 'S') {
            result = 1;
        }
        return result;
    }


    public int addSpell(int row, int col, SpellInfo spell) {
        char tile = LAYOUT[row].charAt(col);
        int result = 2;
        if (tile == 'S') {
            spells[row][col] = spell;
            result = 0;
        } else if (tile == 'M') {
            result = 1;
        }
        return result;
    }

    public void removeCard(int row, int col) {
        monsters[row][col] = null;
        spells[row][col] = null;
    }

    public String[] getLayout() {
        return LAYOUT.clone(); // so we dont edit the layout
    }


    public CardInfo getMonster(int row, int col) {
        return monsters[row][col];
    }


    public SpellInfo getSpell(int row, int col) {
        return spells[row][col];
    }

    /** Every monster in the deck so far. */
    public List<CardInfo> getMonsters() {
        List<CardInfo> found = new ArrayList<>();
        for (int r = 0; r < ROWS; r++) {
            for (int c = 0; c < COLS; c++) {
                if (monsters[r][c] != null) {
                    found.add(monsters[r][c]);
                }
            }
        }
        return found;
    }

    /** Every spell in the deck so far. */
    public List<SpellInfo> getSpells() {
        List<SpellInfo> found = new ArrayList<>();
        for (int r = 0; r < ROWS; r++) {
            for (int c = 0; c < COLS; c++) {
                if (spells[r][c] != null) {
                    found.add(spells[r][c]);
                }
            }
        }
        return found;
    }
}