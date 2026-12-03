package entity;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.UUID;

/**
 * Immutable entity representing a named collection of songs (imported or generated).
 */
public class Playlist {

    private final String id;
    private final String name;
    private final List<Song> songs;

    /**
     * Creates a new playlist with a generated UUID.
     *
     * @param name  the playlist name
     * @param songs the songs in the playlist
     */
    public Playlist(String name, List<Song> songs) {
        this(UUID.randomUUID().toString(), name, songs);
    }

    /**
     * Creates a playlist with an explicit ID (e.g., when loading from persistence).
     *
     * @param id    the unique playlist ID
     * @param name  the playlist name
     * @param songs the songs in the playlist
     * @throws IllegalArgumentException if id or name are null or empty
     */
    public Playlist(String id, String name, List<Song> songs) {
        if (id == null || id.trim().isEmpty()) {
            throw new IllegalArgumentException("Playlist ID cannot be empty");
        }
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("Playlist name cannot be empty");
        }

        this.id = id.trim();
        this.name = name.trim();
        this.songs = songs == null
                ? Collections.emptyList()
                : Collections.unmodifiableList(new ArrayList<>(songs));
    }

    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public List<Song> getSongs() {
        return songs;
    }

    public int size() {
        return songs.size();
    }

    public boolean isEmpty() {
        return songs.isEmpty();
    }

    /**
     * Checks whether this playlist contains a track with the given Spotify ID.
     *
     * @param spotifyId the Spotify track ID to search for
     * @return true if present, false otherwise
     */
    public boolean containsTrackId(String spotifyId) {
        if (spotifyId == null) {
            return false;
        }
        for (Song song : songs) {
            if (spotifyId.equals(song.getSpotifyId())) {
                return true;
            }
        }
        return false;
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }
        if (!(obj instanceof Playlist)) {
            return false;
        }
        final Playlist other = (Playlist) obj;
        return id.equals(other.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }
}