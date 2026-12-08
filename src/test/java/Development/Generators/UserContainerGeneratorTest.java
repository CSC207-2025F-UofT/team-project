package Development.Generators;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import UseCases.Core.UserContainer;
import org.junit.Test;

public class UserContainerGeneratorTest {
    @Test
    public void generatedUserAndMusicProfileShareDemoSpotifyId() {
        UserContainer userContainer = UserContainerGenerator.generate();
        String spotifyUserId = userContainer.getUser().getUserProfile().getSpotifyUserId();

        assertTrue(spotifyUserId.startsWith("demo-"));
        assertEquals(spotifyUserId, userContainer.getMusicProfile().getUserId());
    }
}
