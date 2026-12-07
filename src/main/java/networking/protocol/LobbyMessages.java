package networking.protocol;

import java.util.List;

public final class LobbyMessages {
    private LobbyMessages() { }

    public record Join(String code, String nickname) { }

    public record Roster(String code, List<String> names, boolean host) { }
}
