package usecase.resolvecast;

import entity.Game;
import entity.Player;
import entity.PendingCast;
import entity.board.BoardPosition;
import entity.board.Directions;
import entity.board.GridTransform;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;

public final class ResolveCastInteractor implements ResolveCastInputBoundary {
    private final Game game;
    private final Player actingPlayer;
    private final ResolveCastOutputBoundary output;

    public ResolveCastInteractor(Game game, Player actingPlayer, ResolveCastOutputBoundary output) {
        this.game = Objects.requireNonNull(game);
        this.actingPlayer = Objects.requireNonNull(actingPlayer);
        this.output = Objects.requireNonNull(output);
    }

    @Override
    public void execute(ResolveCastInput input) {
        ResolveCastResult result;
        synchronized (game) {
            if (game.isGameOver()) {
                throw new IllegalStateException("The game has ended.");
            }
            if (game.getPendingCast() == null) {
                throw new IllegalStateException("There is no cast awaiting a response.");
            }
            if (actingPlayer != game.getCastResponder()) {
                throw new IllegalStateException("Only the current responder can resolve this cast.");
            }
            result = resolve();
            game.finishCast();
        }
        output.present(result);
    }

    private ResolveCastResult resolve() {
        var cast = game.getPendingCast();
        var spell = cast.getSpell();
        var board = game.getBoard();
        var origin = new BoardPosition(cast.getX(), cast.getY());
        var negated = cast.negatedReactions();
        var reactions = cast.reactions();
        var inactiveTiles = new HashSet<BoardPosition>();
        for (int index : negated) {
            var tile = reactions.get(index).tile();
            if (tile != null) inactiveTiles.add(tile);
        }
        var flight = new GridTransform(origin.x(), origin.y(), cast.effectiveDirection(negated));
        var steps = new ArrayList<ResolveCastResult.Step>();
        var departures = new HashMap<GridTransform, Integer>();
        if (spell.getName().equals("Aurora")) {
            boolean hit = applyEffect(cast, origin, spell.getDamage());
            var pulse = new ResolveCastResult.Step(origin, hit, blast(cast, origin));
            return new ResolveCastResult(origin, List.of(pulse), List.of(), false);
        }
        int remaining = flight.direction().reach(spell.getRange());
        while (remaining > 0) {
            flight = flight.step();
            if (!board.isInBounds(flight.x(), flight.y())) break;
            remaining--;
            var tile = board.getTile(flight.x(), flight.y());
            var position = new BoardPosition(flight.x(), flight.y());
            boolean hit = applyEffect(cast, position, spell.getDamage());
            steps.add(new ResolveCastResult.Step(position, hit, hit ? blast(cast, position) : List.of()));
            if (hit && !spell.isPiercing()) {
                return new ResolveCastResult(origin, steps, List.of(), false);
            }

            var mirror = tile.getSorceryCard();
            if (mirror != null && mirror.getFacing() != null && !inactiveTiles.contains(position)) {
                var outgoing = mirror.getFacing() == flight.direction()
                        ? Directions.reverse(flight.direction()) : mirror.getFacing();
                flight = new GridTransform(flight.x(), flight.y(), outgoing);
                remaining = outgoing.reach(spell.getRange());
                // A repeated departure has the same direction and full range.
                Integer earlier = departures.putIfAbsent(flight, steps.size());
                if (earlier != null) {
                    List<BoardPosition> knockouts = spell.isPiercing() && spell.getDamage() > 0
                            ? steps.subList(earlier, steps.size()).stream()
                                .filter(ResolveCastResult.Step::hit)
                                .flatMap(ResolveCastResult.Step::affectedTiles)
                                .distinct().filter(p -> applyEffect(cast, p, Integer.MAX_VALUE)).toList()
                            : List.of();
                    detonateAtEnd(cast, origin, steps);
                    return new ResolveCastResult(origin, steps, knockouts, true);
                }
            }
        }
        detonateAtEnd(cast, origin, steps);
        return new ResolveCastResult(origin, steps, List.of(), false);
    }

    private void detonateAtEnd(PendingCast cast, BoardPosition origin, List<ResolveCastResult.Step> steps) {
        if (cast.getSpell().getAoE() <= 0) return;
        // The last in-bounds square is the center even if the projectile stopped at a wall.
        if (steps.isEmpty()) {
            applyEffect(cast, origin, cast.getSpell().splashDamage(cast.getCharacter()));
            steps.add(new ResolveCastResult.Step(origin, false, blast(cast, origin)));
        } else {
            var last = steps.getLast();
            if (last.shockwave().isEmpty()) {
                steps.set(steps.size() - 1, new ResolveCastResult.Step(last.position(), last.hit(),
                        blast(cast, last.position())));
            }
        }
    }

    private List<List<BoardPosition>> blast(PendingCast cast, BoardPosition center) {
        var spell = cast.getSpell();
        var rings = game.getBoard().blastRings(center, spell.getAoE());
        int damage = spell.splashDamage(cast.getCharacter());
        for (var ring : rings) {
            for (var position : ring) applyEffect(cast, position, damage);
        }
        return rings;
    }

    private boolean applyEffect(PendingCast cast, BoardPosition position, int damage) {
        var target = game.getBoard().getTile(position.x(), position.y()).getCharacterCard();
        if (target == null || !cast.getSpell().affects(cast.getCharacter(), target)) return false;
        game.damageCharacterAt(position, damage);
        if (cast.getSpell().stuns() && target.getHP() > 0) target.stun();
        return true;
    }
}
