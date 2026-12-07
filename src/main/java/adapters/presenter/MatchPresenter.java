package adapters.presenter;

import adapters.data.MatchSnapshot;
import adapters.viewmodel.CastReactionViewModel;
import adapters.viewmodel.CastReactionViewModel.Arrow;
import adapters.viewmodel.GameViewModel;
import entity.board.BoardPosition;
import java.util.ArrayList;
import java.util.HashSet;
import adapters.viewmodel.GameViewModel.CardType;
import adapters.viewmodel.GameViewModel.CardViewData;
import adapters.viewmodel.GameViewModel.TileViewData;
import adapters.viewmodel.ViewState;

/** Converts a server snapshot into local-player display data. */
public final class MatchPresenter {
    private final ViewState<GameViewModel> state;
    private String departureNotice;

    public MatchPresenter(ViewState<GameViewModel> state) { this.state = state; }

    public void opponentLeft(String notice) {
        departureNotice = notice;
        var current = state.getState();
        state.setState(current.withGameStatus(departureStatus(current.gameOver())));
    }

    private String departureStatus(boolean gameOver) {
        return gameOver ? "Game over · " + departureNotice : departureNotice + " Waiting for them to rejoin.";
    }

    public void present(MatchSnapshot snapshot) {
        present(snapshot, "");
    }

    public void present(MatchSnapshot snapshot, String boardFeedback) {
        if (snapshot.ready()) departureNotice = null;
        String status = snapshot.gameOver() ? "Game over" : !snapshot.ready() ? "Waiting for the other player"
                : snapshot.localPlayer().equals(snapshot.currentPlayer())
                ? "Your turn" : snapshot.currentPlayer() + "'s turn";
        String heading = departureNotice == null ? snapshot.localPlayer() + " · " + status
                : departureStatus(snapshot.gameOver());
        var board = snapshot.board().stream().map(tile -> new TileViewData(
                card(tile.occupant()), tile.spells().stream().map(this::card).toList(),
                tile.occupant() != null
                        && !snapshot.localPlayer().equals(tile.occupant().owner()))).toList();
        var discard = snapshot.discard();
        state.setState(new GameViewModel(heading,
                snapshot.gameOver() ? 0 : state.getState().remainingTurnSeconds(), board, snapshot.hand().stream().map(this::card).toList(),
                snapshot.drawCount(), discard.size(),
                discard.isEmpty() ? null : card(discard.getLast()), snapshot.revision(), boardFeedback, snapshot.gameOver(),
                snapshot.pendingCast() != null, snapshot.perspective()));
    }

    public CastReactionViewModel castReaction(MatchSnapshot snapshot) {
        var arrows = new ArrayList<Arrow>();
        var destinations = new HashSet<BoardPosition>();
        var mirrors = new HashSet<Integer>();
        var redirects = new HashSet<Integer>();
        var deflects = new HashSet<Integer>();
        var perspective = snapshot.perspective();
        var reactions = snapshot.reactions().stream().map(entry -> new CastReactionViewModel.Reaction(
                entry.id(), entry.name(), entry.owner(), entry.tile(), perspective.orient(entry.direction()),
                entry.target(), entry.negated())).toList();
        var pending = snapshot.pendingCast();
        boolean canRespond = !snapshot.gameOver() && pending != null && snapshot.ready()
                && snapshot.localPlayer().equals(snapshot.castResponder());
        String status = "";
        for (var tile : snapshot.board()) {
            if (tile.facing() != null && reactions.stream().noneMatch(entry -> entry.negated()
                    && new BoardPosition(tile.x(), tile.y()).equals(entry.tile()))) {
                arrows.add(new Arrow(tile.x(), tile.y(), perspective.orient(tile.facing())));
            }
            if (canRespond && tile.occupant() == null && tile.spells().isEmpty()) {
                destinations.add(new BoardPosition(tile.x(), tile.y()));
            }
        }
        if (pending != null) {
            var direction = perspective.orient(pending.getDirection());
            arrows.add(new Arrow(pending.getX(), pending.getY(), direction));
            if (snapshot.ready()) {
                status = pending.getPlayerName() + " · " + pending.getSpellName() + " · " + direction + " · "
                        + (canRespond ? "Play Sorcery or Pass" : "Waiting for " + snapshot.castResponder());
            }
        }
        if (canRespond) {
            for (int index = 0; index < snapshot.hand().size(); index++) {
                var card = snapshot.hand().get(index);
                if (card.kind() != MatchSnapshot.Kind.SORCERY) continue;
                switch (card.name()) {
                    case "Mirror" -> mirrors.add(index);
                    case "Redirect" -> redirects.add(index);
                    case "Deflect" -> {
                        if (reactions.stream().anyMatch(entry -> !entry.negated())) deflects.add(index);
                    }
                }
            }
        }
        if (snapshot.gameOver()) status = "Game over";
        return new CastReactionViewModel(snapshot.revision(), canRespond, status,
                java.util.List.copyOf(arrows), java.util.Set.copyOf(mirrors), java.util.Set.copyOf(destinations),
                java.util.Set.copyOf(redirects), java.util.Set.copyOf(deflects), reactions);
    }

    static String characterDescription(boolean moved, boolean cast, boolean stunned) {
        if (stunned) return "Character · Stunned";
        return "Character" + (moved ? " · Moved" : "") + (cast ? " · Cast this turn" : "");
    }

    private CardViewData card(MatchSnapshot.CardData card) {
        if (card == null) return null;
        CardType type = CardType.valueOf(card.kind().name());
        String description = switch (card.kind()) {
            case SPELL -> "Spell · " + card.damage() + " damage · Range " + card.range();
            case CHARACTER -> characterDescription(card.moved(), card.cast(), card.stunned());
            case SORCERY -> "Sorcery";
        };
        return new CardViewData(card.name(), type, description,
                card.kind() == MatchSnapshot.Kind.CHARACTER ? card.hp() : null);
    }
}
