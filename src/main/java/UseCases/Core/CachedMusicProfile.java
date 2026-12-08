package UseCases.Core;

import java.time.Instant;

public class CachedMusicProfile {
    private final MusicProfile musicProfile;
    private final Instant fetchedAt;

    public CachedMusicProfile(MusicProfile musicProfile, Instant fetchedAt) {
        this.musicProfile = musicProfile;
        this.fetchedAt = fetchedAt;
    }

    public MusicProfile getMusicProfile() {
        return musicProfile;
    }

    public Instant getFetchedAt() {
        return fetchedAt;
    }
}
