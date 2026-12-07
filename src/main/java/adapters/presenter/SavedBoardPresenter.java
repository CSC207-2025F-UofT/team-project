package adapters.presenter;

import adapters.viewmodel.GameViewModel;
import adapters.viewmodel.GameViewModel.CardType;
import adapters.viewmodel.GameViewModel.CardViewData;
import adapters.viewmodel.GameViewModel.TileViewData;
import entity.SavedGameResult;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/** Presents both current and legacy save slots from the first player's perspective. */
public final class SavedBoardPresenter {
    private SavedBoardPresenter() { }

    public static GameViewModel present(SavedGameResult saved) {
        var result = saved.result();
        var tiles = new ArrayList<>(GameViewModel.emptyBoard());
        for (var tile : saved.tiles()) {
            var spells = tile.spellNames().stream().map(name -> new CardViewData(name, CardType.SPELL, "Spell")).toList();
            var owner = tile.characterName() == null ? tile.sorceryOwner() : tile.characterOwnerName();
            tiles.set(GameViewModel.tileIndex(tile.x(), tile.y()), new TileViewData(occupant(tile), spells,
                    result.getPlayer2Name().equals(owner)));
        }
        String standing = result.getPlayer1Name() + "  " + result.getPlayer1Score() + "   ·   "
                + result.getPlayer2Name() + "  " + result.getPlayer2Score();
        return new GameViewModel(standing, 0, tiles, List.of(), 0, 0, null);
    }

    private static CardViewData occupant(SavedGameResult.TileSnapshot tile) {
        if (tile.characterName() != null) {
            var details = MatchPresenter.characterDescription(tile.moved(), tile.cast(), tile.stunned());
            if (tile.characterOwnerName() != null) details = tile.characterOwnerName() + " · " + details;
            return new CardViewData(tile.characterName(), CardType.CHARACTER, details, tile.characterHp());
        }
        if (tile.sorceryName() == null) return null;
        var details = Objects.toString(tile.sorceryOwner(), "Sorcery");
        if (tile.facing() != null) details += " · Facing " + tile.facing();
        return new CardViewData(tile.sorceryName(), CardType.SORCERY, details);
    }
}
