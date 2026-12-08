package service;

import dataaccess.*;
import model.GameData;
import model.request.*;
import model.result.*;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import server.service.GameService;
import server.service.UserService;

public class GameServiceTest {
    AuthDAO authDAO = new InCompAuthDAO();
    UserDAO userDAO = new InCompUserDAO();
    GameDAO gameDAO = new InCompGameDAO();

    UserService userService = new UserService(userDAO, gameDAO, authDAO);
    GameService gameService = new GameService(userDAO, gameDAO, authDAO);

    private RegisterResult createUser() throws InvalidRequestException, DataAccessException, AlreadyTakenException {
        RegisterRequest registerRequest = new RegisterRequest("jane", "12345", "j@byu.edu");
        return userService.register(registerRequest);
    }

    private LoginResult loginUser() throws InvalidRequestException, DataAccessException, UnauthException {
        LoginRequest loginRequest = new LoginRequest("jane", "12345");
        return userService.login(loginRequest);
    }

    @BeforeEach
    public void clearBeforeEach() throws Exception {
        authDAO.clear();
        userDAO.clear();
        gameDAO.clear();
    }

    @Test
    public void listGamesSuccess() throws Exception {
        //createUser, loginUser, send in auth
        RegisterResult user = createUser();
        loginUser();
        gameService.createGame(new CreateGameRequest("game1", user.authToken()), user.authToken());
        gameService.createGame(new CreateGameRequest("game2", user.authToken()), user.authToken());
        //get list of Games, assert true
        ListGameResult listGameResult = gameService.listGame(user.authToken());
        Assertions.assertEquals(2, listGameResult.games().size());
    }

    @Test
    public void listGamesUnauth() throws Exception {
        //createUser, loginUser, send in false auth
        RegisterResult user = createUser();
        loginUser();
        gameService.createGame(new CreateGameRequest("game1", user.authToken()), user.authToken());
        gameService.createGame(new CreateGameRequest("game2", user.authToken()), user.authToken());
        //get list of Games, assert true
        Assertions.assertThrows(UnauthException.class, () -> gameService.listGame("apples"));
    }

    @Test
    public void createGameSuccess() throws Exception {
        RegisterResult user = createUser();
        CreateGameRequest createGameRequest = new CreateGameRequest("game1", user.authToken());
        CreateGameResult createGameResult = gameService.createGame(createGameRequest, user.authToken());
        Assertions.assertNotNull(createGameResult.gameID());
    }

    @Test
    public void createGameUnath() throws Exception {
        RegisterResult user = createUser();
        CreateGameRequest createGameRequest = new CreateGameRequest("game1", "apples");
        Assertions.assertThrows(UnauthException.class, () -> gameService.createGame(createGameRequest, "apples"));
    }

    @Test
    public void createGameInvalid() throws Exception {
        RegisterResult user = createUser();
        CreateGameRequest createGameRequest = new CreateGameRequest(null, user.authToken());
        Assertions.assertThrows(InvalidRequestException.class, () -> gameService.createGame(createGameRequest, user.authToken()));
    }

    @Test
    public void joinGameSuccess() throws Exception {
        RegisterResult user = createUser();
        //create game
        CreateGameResult createGameResult = gameService.createGame(new CreateGameRequest("game1", user.authToken()), user.authToken());
        //join game as white
        JoinGameRequest joinGameRequest = new JoinGameRequest("WHITE", createGameResult.gameID(), user.authToken());
        gameService.joinGame(joinGameRequest, user.authToken());
        // assert listgames == "jane"
        ListGameResult listGameResult = gameService.listGame(user.authToken());
        Assertions.assertEquals(1, listGameResult.games().size());
        for (GameData game : listGameResult.games()) {
            Assertions.assertEquals("jane", game.whiteUsername());
            Assertions.assertNull(game.blackUsername());
        }
    }

    @Test
    public void joinGameUnauth() throws Exception {
        RegisterResult user = createUser();
        //create game
        CreateGameResult createGameResult = gameService.createGame(new CreateGameRequest("game1", user.authToken()), user.authToken());
        //join game with null
        JoinGameRequest joinGameRequest = new JoinGameRequest("WHITE", createGameResult.gameID(), user.authToken());
        //assert
        Assertions.assertThrows(UnauthException.class, () -> gameService.joinGame(joinGameRequest, null));
    }

    @Test
    public void joinGameInvalidColour() throws Exception {
        RegisterResult user = createUser();
        CreateGameResult createGameResult = gameService.createGame(new CreateGameRequest("game1", user.authToken()), user.authToken());
        JoinGameRequest joinGameRequest = new JoinGameRequest("GREEN", createGameResult.gameID(), user.authToken());
        Assertions.assertThrows(InvalidRequestException.class, () -> gameService.joinGame(joinGameRequest, user.authToken()));
    }

    @Test
    public void joinGameInvalidID() throws Exception {
        RegisterResult user = createUser();
        CreateGameResult createGameResult = gameService.createGame(new CreateGameRequest("game1", user.authToken()), user.authToken());
        JoinGameRequest joinGameRequest = new JoinGameRequest("WHITE", 99999, user.authToken());
        Assertions.assertThrows(InvalidRequestException.class, () -> gameService.joinGame(joinGameRequest, user.authToken()));
    }

    @Test
    public void joinGameAlreadyTaken() throws Exception {
        RegisterResult user = createUser();
        CreateGameResult createGameResult = gameService.createGame(new CreateGameRequest("game1", user.authToken()), user.authToken());
        JoinGameRequest joinGameRequest = new JoinGameRequest("WHITE", createGameResult.gameID(), user.authToken());
        JoinGameRequest joinGameRequest2 = new JoinGameRequest("WHITE", createGameResult.gameID(), user.authToken());
        gameService.joinGame(joinGameRequest, user.authToken());
        Assertions.assertThrows(AlreadyTakenException.class, () -> gameService.joinGame(joinGameRequest2, user.authToken()));
    }

}