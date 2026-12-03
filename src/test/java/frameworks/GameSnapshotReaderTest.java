package frameworks;

import adapters.data.MatchSnapshot;
import app.demo.CastDemoGame;
import entity.Game;
import networking.protocol.MessageCodec;
import networking.protocol.MessageType;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class GameSnapshotReaderTest {
    @Test void networkSnapshotCopiesValuesAndIncludesOnlyTheViewersHand() {
        Game game = CastDemoGame.create();
        var player = game.getPlayers().getFirst();
        var snapshot = new GameSnapshotReader(game).snapshot(player, 4, true);
        assertEquals(36, snapshot.board().size());
        assertEquals(5, snapshot.hand().size());
        assertTrue(snapshot.hand().stream().allMatch(card -> player.getName().equals(card.owner())));
        var original = snapshot.board().get(3 * 6 + 2).occupant();
        game.getBoard().getTile(2, 3).getCharacterCard().takeDamage(50);
        assertEquals(original.hp(), snapshot.board().get(3 * 6 + 2).occupant().hp());
        assertNotEquals(original.hp(), game.getBoard().getTile(2, 3).getCharacterCard().getHP());
        assertThrows(UnsupportedOperationException.class, () -> snapshot.board().clear());
        var codec = new MessageCodec();
        String json = codec.encode(MessageType.MATCH_STATE, snapshot);
        assertFalse(json.contains("drawPiles"));
        assertFalse(json.contains("handPiles"));
        assertEquals(snapshot, codec.decodePayload(codec.decode(json), MatchSnapshot.class));
    }
}
