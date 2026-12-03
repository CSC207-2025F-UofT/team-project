package adapters.viewmodel;

import entity.board.Direction;

import java.util.List;

/** Everything the cast controls need to render, without a mutable game entity. */
public record CastControlsViewModel(
        List<CharacterChoice> characters, CharacterChoice character,
        List<SpellChoice> spells, SpellChoice spell, Direction direction,
        boolean selectionEnabled, boolean castEnabled, String hint) {
    public CastControlsViewModel {
        characters = List.copyOf(characters);
        spells = List.copyOf(spells);
    }

    public static CastControlsViewModel empty() {
        return new CastControlsViewModel(List.of(), null, List.of(), null,
                Direction.RIGHT, false, false, "Connecting to the match...");
    }

    public record CharacterChoice(int x, int y, String label) {
        @Override public String toString() { return label; }
    }

    public record SpellChoice(int index, String label) {
        @Override public String toString() { return label; }
    }
}
