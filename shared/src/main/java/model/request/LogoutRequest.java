package model.request;

public class LogoutRequest {
    public String auth;

    public LogoutRequest() {
    }

    public LogoutRequest(String auth) {
        this.auth = auth;
    }
}
