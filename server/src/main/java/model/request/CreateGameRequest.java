package model.request;

public class CreateGameRequest {
    public String gameName;
    public String authToken;

    public CreateGameRequest(String gameName, String authToken) {
        this.gameName = gameName;
        this.authToken = authToken;
    }

}
