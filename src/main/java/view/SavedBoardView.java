package view;

import adapters.viewmodel.GameViewModel;

import javax.swing.JLabel;
import javax.swing.JPanel;
import java.awt.BorderLayout;

/** Inspection shares the board artwork and hover targets with the live game. */
public final class SavedBoardView extends JPanel {
    public SavedBoardView(GameViewModel snapshot) {
        super(new BorderLayout());
        var details = new JLabel("Hover over a character or an equipped spell to inspect it.");
        var board = new BoardPanel((position, spell) -> {
            var tile = snapshot.tileAt(position.x, position.y);
            var card = spell < 0 ? tile.occupant() : tile.spells().get(spell);
            details.setText(card == null ? "Empty tile" : card.accessibleDescription());
        });
        board.showBoard(snapshot, new GameArtwork());
        add(new JLabel(snapshot.gameStatus()), BorderLayout.NORTH);
        add(board, BorderLayout.CENTER);
        add(details, BorderLayout.SOUTH);
    }
}
