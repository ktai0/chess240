package server;

import com.google.gson.Gson;
import exception.ResponseException;
import model.request.ListGamesRequest;
import model.request.LoginRequest;
import model.request.LogoutRequest;
import model.request.RegisterRequest;
import model.result.ListGameResult;
import model.result.LoginResult;
import model.result.LogoutResult;
import model.result.RegisterResult;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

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
        HttpRequest request = buildRequest("/user","POST",body);
        HttpResponse<String> response = sendRequest(request);
        return null;
    }

    public LoginResult login(String username, String password) throws ResponseException{
        String body = GSON.toJson(new LoginRequest(username, password));
        HttpRequest request = buildRequest("/session","POST",body);
        HttpResponse<String> response = sendRequest(request);
        return handleResponse(response, LoginResult.class) ;
    }

    public LogoutResult logout(String authToken) throws ResponseException{
        String body = GSON.toJson(new LogoutRequest(authToken));
        HttpRequest request = buildRequest("/session","DELETE",body);
        HttpResponse<String> response = sendRequest(request);
        return handleResponse(response, LogoutResult.class) ;
    }
    public ListGameResult listGames(String authToken) throws ResponseException{
        String body = GSON.toJson(new ListGamesRequest(authToken));
        HttpRequest request = buildRequest("/game","GET",body);
        HttpResponse<String> response = sendRequest(request);
        return handleResponse(response, ListGameResult.class) ;
    }

    private HttpRequest buildRequest(String path, String method, Object body) {
        var request = HttpRequest.newBuilder()
                .uri(URI.create(serverUrl + path))
                .method(method, buildRequestBody(body));
        if (body != null) {
            request.setHeader("Content-Type", "application/json");
        }
        return request.build();
    }
    private HttpRequest.BodyPublisher buildRequestBody(Object request) {
        if (request != null) {
            return HttpRequest.BodyPublishers.ofString(new Gson().toJson(request));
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

}
