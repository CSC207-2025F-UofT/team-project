package UseCases.SpotifyAuthorization.CompleteSpotifyAuth;

import BoundaryData.InputData;

public class CompleteSpotifyAuthInputData extends InputData {
    private final String code;
    private final String returnedState;
    private final String expectedState;

    public CompleteSpotifyAuthInputData(String code, String returnedState, String expectedState) {
        this.code = code;
        this.returnedState = returnedState;
        this.expectedState = expectedState;
    }

    public String getCode() {return code;}

    public String getReturnedState() {return returnedState;}

    public String getExpectedState() {return expectedState;}


}
