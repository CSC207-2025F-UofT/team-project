package Entities;

import java.awt.*;

public class MusicProfile {
    private final String userId;
    private String topTrack;
    private String topArtist;
    private String topTrackArtist;
    private String topGenre;

    public MusicProfile(String userId, String topTrack, String topArtist, String topTrackArtist, List topGenre) {
        this.userId = userId;
        this.topTrack = topTrack;
        this.topArtist = topArtist;
        this.topTrackArtist = topTrackArtist;
        this.topGenre = topGenre;
    }

    public String getUserId() {return userId;}

    public String getTopTrack() {return topTrack;}

    public String getTopArtist() {return topArtist;}

    public String getTopTrackArtist() {return topTrackArtist;}

    public String getTopGenre() {return topGenre;}
}


