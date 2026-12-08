package Development.Generators;

import UseCases.Core.MusicProfile;
import java.util.UUID;

public class MusicProfileGenerator {
    public static MusicProfile generate() {
        return generate(generateDemoSpotifyUserId());
    }

    public static MusicProfile generate(String spotifyUserId) {
        if (spotifyUserId == null || spotifyUserId.isEmpty()) {
            throw new IllegalArgumentException("A demo Spotify user ID is required.");
        }
        return new MusicProfile(
                spotifyUserId,
                GeneratorManager.getInstance().generateRandomNoun(),
                GeneratorManager.getInstance().generateRandomName(),
                GeneratorManager.getInstance().generateRandomName(),
                GeneratorManager.getInstance().generateRandomAdjective()
        );
    }

    static String generateDemoSpotifyUserId() {
        return "demo-" + UUID.randomUUID();
    }
}
