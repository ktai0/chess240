package server;

import dataaccess.*;
import io.javalin.*;
import model.request.ListGameRequest;
import model.request.LoginRequest;
import model.request.LogoutRequest;
import model.request.RegisterRequest;
import model.result.ListGameResult;
import model.result.LoginResult;
import model.result.LogoutResult;
import model.result.RegisterResult;
import server.handler.ClearHandler;
import server.handler.UserHandler;
import server.service.ClearService;
import server.service.GameService;
import server.service.UserService;

import java.util.Map;


public class Server {

    private final Javalin javalin;

    public Server() {
        javalin = Javalin.create(config -> config.staticFiles.add("web"));

        UserDAO userDAO = new InCompUserDAO();
        GameDAO gameDAO = new InCompGameDAO();
        AuthDAO authDAO = new InCompAuthDAO();

        ClearService clearService = new ClearService(userDAO,gameDAO, authDAO);
        ClearHandler clearHandler = new ClearHandler(clearService);

        UserService userService = new UserService(userDAO, gameDAO, authDAO);
        UserHandler userHandler = new UserHandler(userService);

        GameService gameService = new GameService(userDAO, gameDAO, authDAO);

        javalin.delete("/db", clearHandler::clear);
        javalin.post("/user", ctx -> {
            //ctx body (as a class)-> register request class ->
            try {
                RegisterRequest request = ctx.bodyAsClass(RegisterRequest.class);
                RegisterResult result = userService.register(request);
                ctx.status(200).json(result);
            } catch(AlreadyTakenException e) {
                ctx.status(403).json(Map.of("message", "Error: already taken"));
            } catch (InvalidRequestException e){
                ctx.status(400).json(Map.of("message", "Error: bad request"));
            } catch (DataAccessException e){
                ctx.status(500).json(Map.of("message","Error: Database down"));
            }
        });

        javalin.post("/session", ctx -> {
            //ctx body (as a class)-> register request class -
            try {
                LoginRequest request = ctx.bodyAsClass(LoginRequest.class);
                LoginResult result = userService.login(request);
                ctx.status(200).json(result);
            } catch (InvalidRequestException e){
                ctx.status(400).json(Map.of("message", "Error: bad request"));
            } catch (DataAccessException e){
                ctx.status(500).json(Map.of("message","Error: Database down"));
            } catch (UnauthException e){
                ctx.status(401).json(Map.of("message", "Error: unauthorized"));
            }
        });

        javalin.delete("/session",ctx -> {
            try {
                LogoutRequest request = ctx.bodyAsClass(LogoutRequest.class);
                LogoutResult result = userService.logout(request);
                ctx.status(200).json(result);
            } catch (UnauthException e) {
                ctx.status(401).json(Map.of("message", "Error: unauthorized"));
            } catch (DataAccessException e) {
                ctx.status(500).json(Map.of("message", "Error: Database down"));
            }

        });

        javalin.get("/game",ctx -> {
            try {
                String request = ctx.header("authorization");
                ListGameResult result = gameService.listGame(request);
                ctx.status(200).json(result);
            } catch (UnauthException e) {
                ctx.status(401).json(Map.of("message", "Error: unauthorized"));
            } catch (DataAccessException e) {
                ctx.status(500).json(Map.of("message", "Error: Database down"));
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
