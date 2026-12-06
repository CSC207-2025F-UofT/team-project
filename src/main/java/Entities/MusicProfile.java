package Entities;

import java.awt.*;

public class MusicProfile {
    private final List<String> topTracks;
    private final List<String> topArtists;
    private final List<String> topGenres;

    public MusicProfile(List topTrack, List topArtist, List topGenres) {
        this.topTracks = topTracks;
        this.topArtists = topArtists;
        this.topGenres = topGenres;
    }

    public List getTopTracks() {return topTracks;}

    public List getTopArtists() {return topArtists;}

    public List getTopGenres() {return topGenres;}
}


