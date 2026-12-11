package client;

import exception.ResponseException;
import model.GameData;
import model.request.JoinGameRequest;
import model.result.*;
import org.junit.jupiter.api.*;
import server.Server;
import server.ServerFacade;

import java.util.Collection;

public class ServerFacadeTests {
    private static Server server;
    private static ServerFacade facade;

    @BeforeAll
    public static void init() {
        server = new Server();
        var port = server.run(0);
        System.out.println("Started test HTTP server on " + port);
        facade = new ServerFacade("http://localhost:" + port);
    }

    @BeforeEach
    public void clearDatabase() throws Exception {
        facade.clear();
    }
    @AfterAll
    static void stopServer() {
        server.stop();
    }

    @Test
    public void sampleTest() {
        Assertions.assertTrue(true);
    }


    @Test
    public void RegisterSuccess() throws Exception{
        //create - >assert
        RegisterResult registerResult = register();
        Assertions.assertEquals("John", registerResult.username());
        Assertions.assertNotNull(registerResult.authToken());
    }
    @Test
    public void RegisterNull() throws Exception{
        //create -> assert
        Assertions.assertThrows(ResponseException.class, () ->
                facade.register(null, "1234", "john@byu.edu"));
    }

    @Test
    public void loginSuccess() throws Exception{
        //create -> login->assert
        register();
        LoginResult result = facade.login("John", "1234");
        Assertions.assertEquals("John", result.username());
        Assertions.assertNotNull(result.authToken());
    }
    @Test
    public void loginFail() throws Exception{
        //create -> login with wrong username ->assert
        register();
        Assertions.assertThrows(ResponseException.class, () -> facade.login("Jane", "1234"));
    }

    @Test
    public void logoutSuccess() throws Exception{
        //create -> login->logout ->assert (logout again?)
        register();
        LoginResult loginResult = facade.login("John", "1234");
        Assertions.assertNotNull(loginResult.authToken());
        Assertions.assertThrows(ResponseException.class, ()-> facade.logout(loginResult.authToken()));
    }

    @Test
    public void logoutNull() throws Exception{
        //create -> login->logout ->assert
        register();
        LoginResult loginResult = facade.login("John", "1234");
        Assertions.assertNotNull(loginResult.authToken());
        Assertions.assertThrows(ResponseException.class, ()-> facade.logout("fake"));
    }

    @Test
    public void listGamesSuccess() throws Exception{
        //create 2 games-> assert
        RegisterResult user = register();
        facade.createGame(1, user.authToken(),"game1");
        facade.createGame(1, user.authToken(),"game2");
        ListGameResult result = facade.listGames(user.authToken());
        Assertions.assertEquals(2, result.games().size());
    }

    @Test
    public void listGamesFail() throws Exception{
        //create 2 games-> list with unauth -> assert
        RegisterResult user = register();
        facade.createGame(1, user.authToken(),"game1");
        facade.createGame(1, user.authToken(),"game2");
        Assertions.assertThrows(ResponseException.class, () ->facade.listGames("fake"));
    }

    @Test
    public void CreateGamesSuccess() throws Exception{
        //create game -> assert
        RegisterResult user = register();
        CreateGameResult result = facade.createGame(1, user.authToken(),"game1");
        Assertions.assertNotNull(result.gameID());
        Assertions.assertEquals(1, result.gameID());
    }

    @Test
    public void CreateGamesNull() throws Exception{
        //assert while creating a game with null
        RegisterResult user = register();
        Assertions.assertThrows(ResponseException.class, () -> facade.createGame(0, user.authToken(), null));
    }

    @Test
    public void CreateGamesUnauth() throws Exception{
        //assert while creating a game with null
        Assertions.assertThrows(ResponseException.class, () -> facade.createGame(0, "fake", "game1"));
    }

    @Test
    public void joinGamesSuccess() throws Exception{
        //create game -> join game -> assert
        RegisterResult user = register();
        CreateGameResult createGameResult = facade.createGame(1, user.authToken(), "game1");
        Assertions.assertDoesNotThrow((()-> facade.joinGame(user.authToken(), createGameResult.gameID(), "WHITE")));
    }

    @Test
    public void joinGamesFail() throws Exception{
        //create game -> join game -> assert
        RegisterResult user = register();
        CreateGameResult createGameResult = facade.createGame(1, user.authToken(), "game1");
        Assertions.assertThrows(ResponseException.class,() -> facade.joinGame("fake", createGameResult.gameID(), "WHITE"));
    }

    private RegisterResult register() throws ResponseException{
        return facade.register("John", "1234", "john@byu.edu");
    }


}
