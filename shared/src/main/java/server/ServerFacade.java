package server;

import com.google.gson.Gson;
import exception.ResponseException;
import model.GameData;
import model.request.*;
import model.result.*;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.Collection;

public class ServerFacade {
    private static final Gson GSON = new Gson();
    private final HttpClient client = HttpClient.newHttpClient();
    private final String serverUrl;

    public ServerFacade(String url) {
        serverUrl = url;
    }

    public RegisterResult register(String username, String password, String email) throws ResponseException{
        //turn into json ->build http request -> send -> get response ->manage errors
        String body = GSON.toJson(new RegisterRequest(username, password, email));
        HttpRequest request = buildRequest("/user","POST",body, null);
        HttpResponse<String> response = sendRequest(request);
        return handleResponse(response, RegisterResult.class);
    }
    public LoginResult login(String username, String password) throws ResponseException{
        String body = GSON.toJson(new LoginRequest(username, password));
        HttpRequest request = buildRequest("/session","POST",body,null);
        HttpResponse<String> response = sendRequest(request);
        return handleResponse(response, LoginResult.class) ;
    }
    public LogoutResult logout(String authToken) throws ResponseException{
        String body = GSON.toJson(new LogoutRequest(authToken));
        HttpRequest request = buildRequest("/session","DELETE",null, authToken);
        HttpResponse<String> response = sendRequest(request);
        return handleResponse(response, LogoutResult.class) ;
    }
    public ListGameResult listGames(Collection<GameData> games, String authToken) throws ResponseException{
        String body = GSON.toJson(new ListGamesRequest(authToken));
        HttpRequest request = buildRequest("/game","GET",null, authToken);
        HttpResponse<String> response = sendRequest(request);
        return handleResponse(response, ListGameResult.class) ;
    }
//    public CreateGameResult createGame(int gameID, String authToken, String gameName) throws ResponseException {
//        String body = GSON.toJson(new CreateGameRequest(gameName, authToken));
//        HttpRequest request = buildRequest("/game","POST",body,authToken);
//        HttpResponse<String> response = sendRequest(request);
//        return handleResponse(response, CreateGameResult.class) ;
//    }
//
//    public JoinGameResult joinGame(String authToken){
//        String body = GSON.toJson(new JoinGameRequest(null, gameID, authToken);
//        HttpRequest request = buildRequest("/game","POST",body,authToken);
//        HttpResponse<String> response = sendRequest(request);
//        return handleResponse(response, JoinGameResult.class) ;
//    }

    private HttpRequest buildRequest(String path, String method, Object body, String authToken) {
        var request = HttpRequest.newBuilder()
                .uri(URI.create(serverUrl + path))
                .method(method, buildRequestBody(body));
        if (body != null) {
            request.setHeader("Content-Type", "application/json");
        }
        if (authToken != null) {
            request.setHeader("authorization", authToken);
        }
        return request.build();
    }
    private HttpRequest.BodyPublisher buildRequestBody(Object request) {
        if (request != null) {
            return HttpRequest.BodyPublishers.ofString(request.toString());
        } else {
            return HttpRequest.BodyPublishers.noBody();
        }
    }
    private HttpResponse<String> sendRequest(HttpRequest request) throws ResponseException {
        try {
            return client.send(request, HttpResponse.BodyHandlers.ofString());
        } catch (Exception ex) {
            throw new ResponseException(ResponseException.Code.ServerError, ex.getMessage());
        }
    }
    private <T> T handleResponse(HttpResponse<String> response, Class<T> responseClass) throws ResponseException {
        var status = response.statusCode();
        if (status/100 != 2) {
            throw errorFrom(response);
        }
        if (responseClass != null) {
            return new Gson().fromJson(response.body(), responseClass);
        }

        return null;
    }
    private ResponseException errorFrom(HttpResponse<String> response) {
        var status = response.statusCode();
        try {
            return ResponseException.fromJson(response.body());
        } catch (RuntimeException ignored) {
            return new ResponseException(ResponseException.fromHttpStatusCode(status), "other failure: " + status);
        }
    }

    public void clear() throws ResponseException{
        HttpRequest request = buildRequest("/db", "DELETE", null, null);
        HttpResponse<String> response = sendRequest(request);
        handleResponse(response, null);
    }
}
