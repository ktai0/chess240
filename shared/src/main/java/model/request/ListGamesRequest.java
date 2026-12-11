package model.request;

public class ListGamesRequest {
    public String authToken;

    public ListGamesRequest(String authToken){
        this.authToken = authToken;
    }
}
