package model.request;

public class JoinGameRequest {
    public String playerColor;
    public int gameID;
    public String authToken;

    public JoinGameRequest(String playerColor, int gameID, String authToken) {
        this.playerColor = playerColor;
        this.gameID = gameID;
        this.authToken = authToken;
    }

}
