package usecase.resolvecast;

import app.demo.CastDemoGame;
import entity.Game;
import entity.PendingCast;
import entity.board.BoardPosition;
import entity.board.Direction;
import entity.card.CharacterCard;
import entity.card.SorceryCard;
import entity.card.SpellCard;
import entity.card.SpellCardFactory;
import org.junit.jupiter.api.Test;
import usecase.castresponse.CastResponseInput;
import usecase.castresponse.CastResponseInteractor;

import java.util.List;
import java.util.Set;
import java.util.concurrent.atomic.AtomicReference;
import java.util.stream.IntStream;

import static org.junit.jupiter.api.Assertions.*;

class CastReactionTest {
    private final Game game = CastDemoGame.createResponseDemo();
    private final entity.Player caster = game.getPlayers().getFirst();
    private final entity.Player opponent = game.getPlayers().getLast();

    @Test void consumesExactMirrorAndHandsResponseToOtherSeat() {
        start(2, 3, 4, false);
        var response = new CastResponseInteractor(game, opponent);
        int firstIndex = mirrorIndex(opponent);
        var firstMirror = game.getHandCards(opponent).get(firstIndex);
        response.execute(new CastResponseInput(firstIndex, 4, 3, Direction.UP, 2));
        assertSame(firstMirror, game.getBoard().getTile(4, 3).getSorceryCard());
        assertFalse(game.getHandCards(opponent).contains(firstMirror));
        assertSame(caster, game.getCastResponder());
        assertSame(caster, game.getCurrentPlayer());
        assertFalse(game.isOrdinaryCardPlayAllowed());

        new CastResponseInteractor(game, caster)
                .execute(new CastResponseInput(mirrorIndex(caster), 4, 1, Direction.LEFT, 3));
        assertSame(opponent, game.getCastResponder());
        assertEquals(Direction.LEFT, game.getBoard().getTile(4, 1).getSorceryCard().getFacing());
    }

    @Test void reflectionResetsFullRangeAndCanTurnPerpendicular() {
        start(2, 3, 3, false);
        addMirror(4, 3, Direction.UP);
        var target = new CharacterCard(opponent, "Kia", 100, 2);
        game.getBoard().playCard(4, 0, target);
        var result = resolve();
        assertEquals(new BoardPosition(4, 0), result.steps().getLast().position());
        assertTrue(result.steps().getLast().hit());
        assertEquals(90, target.getHP());
        assertNull(game.getPendingCast());
        assertNull(game.getCastResponder());
        assertTrue(game.isOrdinaryCardPlayAllowed());
        assertSame(caster, game.getCurrentPlayer());
        assertNotNull(game.getBoard().getTile(4, 3).getSorceryCard());
    }

    @Test void sameDirectionReflectsBackAndNonPiercingStopsAtFirstCharacter() {
        var character = start(2, 3, 4, false);
        addMirror(4, 3, Direction.RIGHT);
        var result = resolve();
        assertEquals(new BoardPosition(2, 3), result.steps().getLast().position());
        assertEquals(90, character.getHP());
        assertFalse(result.loop());
    }

    @Test void piercingCycleKnocksOutCharactersAndDiscardsEquipment() {
        var character = start(2, 3, 4, true);
        var spell = game.getPendingCast().getSpell();
        addMirror(4, 3, Direction.RIGHT);
        addMirror(0, 3, Direction.LEFT);
        var secondCharacter = new CharacterCard(opponent, "Kia", 100, 2);
        game.getBoard().playCard(3, 3, secondCharacter);
        var result = resolve();
        assertTrue(result.loop());
        assertEquals(10, result.steps().size());
        assertEquals(java.util.List.of(new BoardPosition(3, 3), new BoardPosition(2, 3)), result.loopKnockouts());
        assertEquals(0, secondCharacter.getHP());
        assertTrue(game.getDiscard(opponent).contains(secondCharacter));
        assertEquals(0, character.getHP());
        assertTrue(game.getBoard().getTile(2, 3).isEmpty());
        assertTrue(game.getDiscard(caster).containsAll(java.util.List.of(character, spell)));
    }

    @Test void emptyLoopTerminatesEvenForNonPiercingSpell() {
        start(2, 1, 4, false);
        addMirror(4, 1, Direction.DOWN);
        addMirror(4, 4, Direction.DOWN);
        var result = resolve();
        assertTrue(result.loop());
        assertTrue(result.loopKnockouts().isEmpty());
        assertEquals(8, result.steps().size());
    }

    @Test void flightCanLeaveBoardWithoutHittingTheCaster() {
        var character = start(5, 0, 4, true);
        assertTrue(resolve().steps().isEmpty());
        assertEquals(100, character.getHP());
    }

    @Test void latestRedirectIsDisplayedAndDeflectRestoresPreviousDirection() {
        start(2, 3, 3, false);
        play(opponent, "Redirect", Direction.UP, null);
        play(caster, "Redirect", Direction.DOWN, null);
        var reader = new frameworks.GameSnapshotReader(game);
        var snapshot = reader.snapshot(opponent, 2, true);
        assertEquals(Direction.DOWN, snapshot.pendingCast().getDirection());
        assertEquals(1, snapshot.reactions().size(), "Previous Redirect is hidden");

        play(opponent, "Deflect", null, 1);
        assertEquals(Direction.UP, reader.snapshot(caster, 3, true).pendingCast().getDirection());
        assertEquals(new BoardPosition(2, 2), resolve().steps().getFirst().position());
        assertEquals(2, game.getDiscard(opponent).size());
        assertEquals(1, game.getDiscard(caster).size());
    }

    @Test void counteringDeflectReactivatesRedirect() {
        start(2, 3, 3, false);
        play(opponent, "Redirect", Direction.UP, null);
        play(caster, "Deflect", null, 0);
        assertEquals(Direction.RIGHT, game.getPendingCast().effectiveDirection(game.getPendingCast().negatedReactions()));
        play(opponent, "Deflect", null, 1);
        assertEquals(new BoardPosition(2, 2), resolve().steps().getFirst().position());
    }

    @Test void deflectSuppressesMirrorForThisCastWithoutRemovingIt() {
        start(2, 3, 3, false);
        new CastResponseInteractor(game, opponent).execute(
                new CastResponseInput(mirrorIndex(opponent), 3, 3, Direction.UP, 2));
        play(caster, "Deflect", null, 0);
        assertEquals(new BoardPosition(5, 3), resolve().steps().getLast().position());
        assertEquals(Direction.UP, game.getBoard().getTile(3, 3).getSorceryCard().getFacing());
    }

    @Test void oneTileBlastIsACrossAndCenterIsHitOnlyOnce() {
        var source = start(2, 3, 4, false);
        game.getPendingCast().getSpell().setAoE(1);
        var direct = place(opponent, "Target", 3, 3);
        var diagonal = place(opponent, "Outside", 4, 4);
        var ally = place(caster, "Ally", 3, 2);
        var ring = resolve().steps().getLast().shockwave().getFirst();
        assertEquals(java.util.Set.of(new BoardPosition(2, 3), new BoardPosition(4, 3),
                new BoardPosition(3, 2), new BoardPosition(3, 4)), java.util.Set.copyOf(ring));
        assertEquals(90, source.getHP());
        assertEquals(290, direct.getHP());
        assertEquals(290, ally.getHP());
        assertEquals(300, diagonal.getHP());
    }

    @Test void emptyFlightDetonatesAtTheEndOfRangeAndHitsANearbyCharacter() {
        start(0, 1, 2, false);
        game.getPendingCast().getSpell().setAoE(1);
        var nearby = place(opponent, "Nearby", 2, 0);
        var beyondTheBlast = place(opponent, "Too far", 4, 1);
        var result = resolve();
        assertFalse(result.steps().getFirst().hasImpact());
        var impact = result.steps().getLast();
        assertEquals(new BoardPosition(2, 1), impact.position());
        assertFalse(impact.hit());
        assertTrue(impact.hasImpact());
        assertEquals(290, nearby.getHP());
        assertEquals(300, beyondTheBlast.getHP());
    }

    @Test void wallDetonatesOnTheLastInBoundsTileAfterAReflection() {
        start(2, 3, 4, false);
        game.getPendingCast().getSpell().setAoE(1);
        addMirror(4, 3, Direction.UP);
        var nearby = place(opponent, "By the wall", 5, 0);
        var result = resolve();
        var impact = result.steps().getLast();
        assertEquals(new BoardPosition(4, 0), impact.position());
        assertFalse(impact.hit());
        assertEquals(Set.of(new BoardPosition(3, 0), new BoardPosition(5, 0), new BoardPosition(4, 1)),
                Set.copyOf(impact.shockwave().getFirst()));
        assertEquals(290, nearby.getHP());
    }

    @Test void castingStraightAtAnAdjacentWallExplodesOnTheCastersTile() {
        var character = start(5, 0, 4, false);
        game.getPendingCast().getSpell().setAoE(1);
        var nearby = place(opponent, "By the wall", 4, 0);
        var result = resolve();
        assertEquals(List.of(new BoardPosition(5, 0)),
                result.steps().stream().map(ResolveCastResult.Step::position).toList());
        assertTrue(result.steps().getFirst().hasImpact());
        assertEquals(90, character.getHP());
        assertEquals(290, nearby.getHP());
    }

    @Test void aBlastStillAnimatesWhenThereIsNobodyInItsRadius() {
        start(0, 0, 2, false);
        game.getPendingCast().getSpell().setAoE(1);
        var impact = resolve().steps().getLast();
        assertFalse(impact.hit());
        assertTrue(impact.hasImpact());
        assertFalse(impact.shockwave().isEmpty());
    }

    @Test void twoTileBlastReachesOneDiagonalAndClipsAtTheEdge() {
        var rings = game.getBoard().blastRings(new BoardPosition(0, 0), 2);
        assertEquals(java.util.Set.of(new BoardPosition(1, 0), new BoardPosition(0, 1)),
                java.util.Set.copyOf(rings.getFirst()));
        assertEquals(java.util.Set.of(new BoardPosition(1, 1), new BoardPosition(2, 0), new BoardPosition(0, 2),
                new BoardPosition(1, 2), new BoardPosition(2, 1)), java.util.Set.copyOf(rings.getLast()));
    }

    @Test void flairesFireballPassesThroughAlliesAndSparesThemInItsBlast() {
        start(2, 3, 4, false);
        var flaire = new CharacterCard(caster, "Flaire", 150, 2);
        game.getBoard().getTile(2, 3).setCharacterCard(flaire);
        var spell = new SpellCardFactory().create(caster, "Fireball");
        game.setPendingCast(new PendingCast(caster, flaire, 2, 3, spell, Direction.RIGHT));
        var ally = place(caster, "Ally", 3, 3);
        var enemy = place(opponent, "Enemy", 4, 3);
        var nearby = place(opponent, "Other enemy", 4, 2);
        assertEquals(new BoardPosition(4, 3), resolve().steps().getLast().position());
        assertEquals(150, flaire.getHP());
        assertEquals(300, ally.getHP());
        assertEquals(200, enemy.getHP());
        assertEquals(200, nearby.getHP());
    }

    @Test void freezeLocksMovementAndCastingOnTheTargetsNextTurnOnly() {
        start(2, 3, 1, false);
        var source = game.getPendingCast();
        var freeze = new SpellCardFactory().create(caster, "Freeze");
        game.setPendingCast(new PendingCast(caster, source.getCharacter(), 2, 3, freeze, Direction.RIGHT));
        var target = place(opponent, "Target", 3, 3);
        resolve();
        assertEquals(100, target.getHP());
        game.endTurn();
        assertTrue(target.hasMovedThisTurn());
        assertTrue(target.hasCastThisTurn());
        assertTrue(target.isStunned());
        game.endTurn();
        game.endTurn();
        assertFalse(target.isStunned());
        assertFalse(target.hasMovedThisTurn());
        assertFalse(target.hasCastThisTurn());
    }

    @Test void auroraRestoresEveryAllyIncludingItsCaster() {
        var character = start(0, 0, 1, false);
        var ally = place(caster, "Distant ally", 5, 5);
        var enemy = place(opponent, "Enemy", 0, 1);
        for (var target : java.util.List.of(character, ally, enemy)) target.takeDamage(60);
        var spell = new SpellCardFactory().create(caster, "Aurora");
        game.setPendingCast(new PendingCast(caster, character, 0, 0, spell, Direction.UP));
        resolve();
        assertEquals(90, character.getHP());
        assertEquals(290, ally.getHP());
        assertEquals(240, enemy.getHP());
    }

    @Test void diagonalFlightStopsOneTileEarlier() {
        var character = start(0, 0, 3, false);
        game.setPendingCast(new PendingCast(caster, character, 0, 0, game.getPendingCast().getSpell(),
                Direction.DOWNRIGHT));
        assertEquals(new BoardPosition(2, 2), resolve().steps().getLast().position());
    }

    private CharacterCard place(entity.Player owner, String name, int x, int y) {
        var character = new CharacterCard(owner, name, 300, 2);
        game.getBoard().playCard(x, y, character);
        return character;
    }

    private void play(entity.Player player, String name, Direction direction, Integer target) {
        var hand = game.getHandCards(player);
        int index = IntStream.range(0, hand.size()).filter(i -> hand.get(i).getName().equals(name))
                .findFirst().orElseThrow();
        new CastResponseInteractor(game, player).execute(new CastResponseInput(index, 0, 0, direction, 0, target));
    }

    private CharacterCard start(int x, int y, int range, boolean piercing) {
        game.getBoard().getTile(2, 3).clearTile();
        game.getBoard().getTile(3, 3).clearTile();
        var character = new CharacterCard(caster, "Aki", 100, 2);
        var spell = new SpellCard(caster, "Test");
        spell.setRange(range);
        spell.setDamage(10);
        spell.setPiercing(piercing);
        game.getBoard().playCard(x, y, character);
        game.getBoard().playCard(x, y, spell);
        game.setPendingCast(new PendingCast(caster, character, x, y, spell, Direction.RIGHT));
        return character;
    }

    private void addMirror(int x, int y, Direction direction) {
        var mirror = new SorceryCard(opponent, "Mirror", true);
        mirror.face(direction);
        game.getBoard().playCard(x, y, mirror);
    }

    private int mirrorIndex(entity.Player player) {
        var hand = game.getHandCards(player);
        return IntStream.range(0, hand.size()).filter(i -> hand.get(i).getName().equals("Mirror"))
                .findFirst().orElseThrow();
    }

    private ResolveCastResult resolve() {
        var result = new AtomicReference<ResolveCastResult>();
        new ResolveCastInteractor(game, game.getCastResponder(), result::set).execute(new ResolveCastInput(0));
        return result.get();
    }
}
