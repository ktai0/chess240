package server;

import model.request.CreateGameRequest;
import model.request.JoinGameRequest;
import model.request.LoginRequest;
import model.request.RegisterRequest;
import com.google.gson.Gson;
import dataaccess.*;
import dataaccess.sql.AuthSQL;
import dataaccess.sql.GameSQL;
import dataaccess.sql.UserSQL;
import io.javalin.*;
import model.result.*;
import service.ClearService;
import service.GameService;
import service.UserService;

import java.util.Map;


public class Server {
    private static final Gson GSON = new Gson();
    private final Javalin javalin;

    public Server() {
        javalin = Javalin.create(config -> config.staticFiles.add("web"));
        UserDAO userDAO;
        GameDAO gameDAO;
        AuthDAO authDAO;
        try {
            userDAO = new UserSQL();
            gameDAO = new GameSQL();
            authDAO = new AuthSQL();
        } catch (DataAccessException e){
            throw new RuntimeException("Error", e);
        }
        ClearService clearService = new ClearService(userDAO, gameDAO, authDAO);
        UserService userService = new UserService(userDAO, gameDAO, authDAO);
        GameService gameService = new GameService(userDAO, gameDAO, authDAO);
        setUpAPI(clearService, userService, gameService);
    }

    private void setUpAPI(ClearService clearService, UserService userService, GameService gameService) {
        javalin.delete("/db", ctx ->{
            try{
                clearService.clear();
                ctx.status(200).result("{}");
            } catch (DataAccessException e) {
                ctx.status(500).result(GSON.toJson(Map.of("message", "Error: Database error")));
            }
        });
        javalin.post("/user", ctx -> {
            //ctx body (as a class)-> register request class ->
            try {
                RegisterRequest request = GSON.fromJson(ctx.body(), RegisterRequest.class);
                RegisterResult result = userService.register(request);
                ctx.status(200).result(GSON.toJson(result));
            } catch (AlreadyTakenException e) {
                ctx.status(403).result(GSON.toJson(Map.of("message", "Error: already taken")));
            } catch (InvalidRequestException e) {
                ctx.status(400).result(GSON.toJson(Map.of("message", "Error: bad request")));
            } catch (DataAccessException e) {
                ctx.status(500).result(GSON.toJson(Map.of("message", "Error: Database down")));
            }
        });
        javalin.post("/session", ctx -> {
            try {
                LoginRequest request = GSON.fromJson(ctx.body(), LoginRequest.class);
                LoginResult result = userService.login(request);
                ctx.status(200).result(GSON.toJson(result));
            } catch (InvalidRequestException e) {
                ctx.status(400).result(GSON.toJson(Map.of("message", "Error: bad request")));
            } catch (DataAccessException e) {
                ctx.status(500).result(GSON.toJson(Map.of("message", "Error: Database down")));
            } catch (UnauthException e) {
                ctx.status(401).result(GSON.toJson(Map.of("message", "Error: unauthorized")));
            }
        });
        javalin.delete("/session", ctx -> {
            try {
                String authToken = ctx.header("authorization");
                LogoutResult result = userService.logout(authToken);
                ctx.status(200).result(GSON.toJson(result));
            } catch (UnauthException e) {
                ctx.status(401).result(GSON.toJson(Map.of("message", "Error: unauthorized")));
            } catch (DataAccessException e) {
                ctx.status(500).result(GSON.toJson(Map.of("message", "Error: Database down")));
            }

        });
        javalin.get("/game", ctx -> {
            try {
                String request = ctx.header("authorization");
                ListGameResult result = gameService.listGame(request);
                ctx.status(200).result(GSON.toJson(result));
            } catch (UnauthException e) {
                ctx.status(401).result(GSON.toJson(Map.of("message", "Error: unauthorized")));
            } catch (DataAccessException e) {
                ctx.status(500).result(GSON.toJson(Map.of("message", "Error: Database down")));
            }
        });
        javalin.post("/game", ctx -> {
            try {
                String authToken = ctx.header("authorization");
                CreateGameRequest gameName = GSON.fromJson(ctx.body(), CreateGameRequest.class);
                CreateGameResult result = gameService.createGame(gameName, authToken);
                ctx.status(200).result(GSON.toJson(result));
            } catch (UnauthException e) {
                ctx.status(401).result(GSON.toJson(Map.of("message", "Error: unauthorized")));
            } catch (InvalidRequestException e) {
                ctx.status(400).result(GSON.toJson(Map.of("message", "Error: bad request")));
            } catch (DataAccessException e) {
                ctx.status(500).result(GSON.toJson(Map.of("message", "Error: Database down")));
            }
        });
        javalin.put("/game", ctx -> {
            try {
                String authToken = ctx.header("authorization");
                JoinGameRequest request = GSON.fromJson(ctx.body(), JoinGameRequest.class);
                JoinGameResult result = gameService.joinGame(request, authToken);
                ctx.status(200).result(GSON.toJson(result));
            } catch (UnauthException e) {
                ctx.status(401).result(GSON.toJson(Map.of("message", "Error: unauthorized")));
            } catch (InvalidRequestException e) {
                ctx.status(400).result(GSON.toJson(Map.of("message", "Error: bad request")));
            } catch (AlreadyTakenException e) {
                ctx.status(403).result(GSON.toJson(Map.of("message", "Error: Already Taken")));
            } catch (DataAccessException e) {
                ctx.status(500).result(GSON.toJson(Map.of("message", "Error: Database down")));
            }
        });
    }

    public int run(int desiredPort) {
        javalin.start(desiredPort);
        return javalin.port();
    }
    public void stop() {
        javalin.stop();
    }
}
