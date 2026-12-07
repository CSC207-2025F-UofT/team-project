package usecase.savegame;

import entity.Game;
import entity.SavedGameResult;
import entity.SavedGameResult.TileSnapshot;
import entity.card.Card;
import entity.card.CharacterCard;

import java.util.ArrayList;
import java.util.List;

public class SaveGameInteractor implements SaveGameInputBoundary {
    private final SaveGameDataAccess dataAccess;
    private final SaveGameOutputBoundary presenter;

    public SaveGameInteractor(SaveGameDataAccess dataAccess,
                              SaveGameOutputBoundary presenter) {
        this.dataAccess = dataAccess;
        this.presenter = presenter;
    }

    @Override
    public void saveGame(Game game, String slotName) {
        if (slotName == null || slotName.isBlank()) {
            presenter.presentSaveFailure(slotName, "Save name cannot be empty.");
            return;
        }
        String slot = slotName.trim();
        if (game == null) {
            presenter.presentSaveFailure(slot, "No active game to save.");
            return;
        }

        try {
            SavedGameResult saved = snapshot(game);
            dataAccess.save(saved, slot);
            presenter.presentSaveSuccess(slot);
        } catch (Exception e) {
            String message = e.getMessage();
            presenter.presentSaveFailure(slot, message != null ? message : "Could not save game.");
        }
    }

    public static SavedGameResult snapshot(Game game) {
        synchronized (game) {
            List<TileSnapshot> tiles = new ArrayList<>();
            for (int y = 0; y < 6; y++) {
                for (int x = 0; x < 6; x++) {
                    var tile = game.getBoard().getTile(x, y);
                    CharacterCard character = tile.getCharacterCard();
                    var sorcery = tile.getSorceryCard();
                    List<String> spells = tile.getSpells() == null ? List.of()
                            : tile.getSpells().stream()
                            .filter(spell -> spell != null)
                            .map(Card::getName)
                            .toList();
                    tiles.add(new TileSnapshot(
                            x, y,
                            character == null ? null : character.getName(),
                            character == null || character.getOwner() == null
                                    ? null : character.getOwner().getName(),
                            character == null ? null : character.getHP(),
                            sorcery == null ? null : sorcery.getName(),
                            spells, sorcery == null ? null : sorcery.getOwner().getName(),
                            sorcery == null ? null : sorcery.getFacing(),
                            character != null && character.hasMovedThisTurn(),
                            character != null && character.hasCastThisTurn(),
                            character != null && character.isStunned()));
                }
            }
            return new SavedGameResult(game.finish(), tiles);
        }
    }
}