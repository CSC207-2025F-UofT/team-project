package UseCases.SpotifyAuthorization.CompleteSpotifyAuth;

import BoundaryData.OutputData;

public class CompleteSpotifyAuthOutputData extends OutputData{

    private final String userId;
    private String topSongName;
    private String topSongArtist;
    private String topArtistName;
    private String topArtistGenre;

    public CompleteSpotifyAuthOutputData(String userId, String topSongName, String topSongArtist,
                                         String topArtistName, String topArtistGenre) {
        this.userId = userId;
        this.topSongName = topSongName;
        this.topSongArtist = topSongArtist;
        this.topArtistName = topArtistName;
        this.topArtistGenre = topArtistGenre;
    }

    public String getUserId() {return userId;}

    public String getTopSongName() {return topSongName;}

    public String getTopSongArtist() {return topSongArtist;}

    public String getTopArtistName() {return topArtistName;}

    public String getTopArtistGenre() {return topArtistGenre;}
}
