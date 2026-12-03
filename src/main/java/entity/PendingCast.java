package entity;

import entity.board.Direction;
import entity.board.BoardPosition;
import entity.card.SorceryCard;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import entity.card.CharacterCard;
import entity.card.SpellCard;

public class PendingCast {
    private final Player player;
    private final CharacterCard character;
    private final int x;
    private final int y;
    private final SpellCard spell;
    private final Direction direction;
    private final List<Reaction> reactions = new ArrayList<>();

    public record Reaction(SorceryCard card, BoardPosition tile, Direction direction, Integer target) { }

    public void addReaction(SorceryCard card, BoardPosition tile, Direction direction, Integer target) {
        reactions.add(new Reaction(card, tile, direction, target));
    }

    public List<Reaction> reactions() {
        return List.copyOf(reactions);
    }

    public Set<Integer> negatedReactions() {
        Set<Integer> negated = new HashSet<>();
        // Resolve counters newest first so a countered Deflect cannot negate its target.
        for (int index = reactions.size() - 1; index >= 0; index--) {
            Integer target = reactions.get(index).target();
            if (target != null && !negated.contains(index)) negated.add(target);
        }
        return negated;
    }

    public Integer activeRedirect(Set<Integer> negated) {
        for (int index = reactions.size() - 1; index >= 0; index--) {
            if (!negated.contains(index) && reactions.get(index).card().getName().equals("Redirect")) return index;
        }
        return null;
    }

    public Direction effectiveDirection(Set<Integer> negated) {
        Integer redirect = activeRedirect(negated);
        return redirect == null ? direction : reactions.get(redirect).direction();
    }

    public PendingCast(Player player, CharacterCard character,
                       int x, int y, SpellCard spell,
                       Direction direction) {
        this.player = player;
        this.character = character;
        this.x = x;
        this.y = y;
        this.spell = spell;
        this.direction = direction;
    }

    public Player getPlayer() {
        return player;
    }

    public CharacterCard getCharacter() {
        return character;
    }

    public int getX() {
        return x;
    }

    public int getY() {
        return y;
    }

    public SpellCard getSpell() {
        return spell;
    }

    public Direction getDirection() {
        return direction;
    }
}
