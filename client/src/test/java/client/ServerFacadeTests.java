package client;

import exception.ResponseException;
import model.result.LoginResult;
import org.junit.jupiter.api.*;
import server.Server;
import server.ServerFacade;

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
    public void loginSuccess() throws Exception{
        //create -> login->assert
        facade.register("John", "1234", "john@byu.edu");
        LoginResult result = facade.login("John", "1234");
        Assertions.assertEquals("John", result.username());
        Assertions.assertNotNull(result.authToken());
    }

    @Test
    public void loginFail() throws Exception{
        //create -> login with wrong username ->assert
        facade.register("John", "1234", "john@byu.edu");
        Assertions.assertThrows(ResponseException.class, () -> facade.login("Jane", "1234"));
    }

}
