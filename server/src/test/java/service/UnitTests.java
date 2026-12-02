package service;

import dataaccess.*;
import model.request.LoginRequest;
import model.request.LogoutRequest;
import model.request.RegisterRequest;
import model.result.LoginResult;
import model.result.LogoutResult;
import model.result.RegisterResult;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import server.service.UserService;

public class UnitTests {

    AuthDAO authDAO = new InCompAuthDAO();
    UserDAO userDAO = new InCompUserDAO();
    GameDAO gameDAO = new InCompGameDAO();
    UserService service = new UserService(userDAO, gameDAO, authDAO);

    private RegisterResult createUser() throws InvalidRequestException, DataAccessException, AlreadyTakenException {
        RegisterRequest registerRequest = new RegisterRequest("jane", "12345", "j@byu.edu");
        return service.register(registerRequest);
    }

    private LoginResult loginUser() throws InvalidRequestException, DataAccessException, UnauthException {
        LoginRequest loginRequest = new LoginRequest("jane", "12345");
        return service.login(loginRequest);
    }

    @BeforeEach
    public void clearBeforeEach() throws Exception{
        authDAO.clear();
        userDAO.clear();
        gameDAO.clear();
    }
    @Test
    public void registerSuccess() throws Exception{
        RegisterResult result = createUser();
        //assert equals
        Assertions.assertEquals("jane", result.username());
        Assertions.assertNotNull(result.authToken());
    }
    @Test
    public void alreadyTaken() throws Exception{
        RegisterResult result = createUser();
        //register with same username
        //assert equals
        RegisterRequest request = new RegisterRequest("jane", "12345", "j@byu.edu");

        Assertions.assertThrows(AlreadyTakenException.class, () ->service.register(request));
    }
    @Test
    public void registerNullInfo() throws Exception{
        RegisterResult result = createUser();
        //register with missing userdata
        //assert equals
        RegisterRequest request = new RegisterRequest("jane", "12345", null);

        Assertions.assertThrows(InvalidRequestException.class, () ->service.register(request));
    }
    @Test
    public void loginSuccess() throws Exception{
        //create user
        RegisterResult registerResult = createUser();
        LoginResult result = loginUser();
        //assert equals userData == username
        Assertions.assertEquals("jane", result.username());
        Assertions.assertNotNull(result.authToken());
    }
    @Test
    public void loginUnauthorizedAccess() throws Exception{
        RegisterResult registerResult = createUser();
        //register with incorrect password
        LoginRequest loginRequest = new LoginRequest("jane", "23456");
        //assert equals
        Assertions.assertThrows(UnauthException.class, () ->service.login(loginRequest));
    }
    @Test
    public void loginNullInfo() throws Exception{
        RegisterResult registerResult = createUser();
        //login with missing userdata
        LoginRequest loginRequest = new LoginRequest(null, "23456");
        //assert equals
        Assertions.assertThrows(InvalidRequestException.class, () ->service.login(loginRequest));
    }
    @Test
    public void logoutSuccess() throws Exception{
        //create user
        RegisterResult result = createUser();
        //login with correct parameters
        LoginResult loginResult = loginUser();
        //retrieve the authToken
        LogoutRequest logoutRequest = new LogoutRequest(result.authToken());
        //logout
        service.logout(logoutRequest);
        //assert
        Assertions.assertNull(authDAO.getAuth(result.authToken()));
    }
    @Test
    public void logoutInvalid() throws Exception{
        //authToken null
        createUser();
        loginUser();
        LogoutRequest logoutRequest = new LogoutRequest(null);

        Assertions.assertThrows(UnauthException.class, () ->service.logout(logoutRequest));
    }
    @Test
    public void logoutUnauth() throws Exception{
        //invalid authToken
        createUser();
        loginUser();
        LogoutRequest logoutRequest = new LogoutRequest("abacd");

        Assertions.assertThrows(InvalidRequestException.class, () ->service.logout(logoutRequest));
    }
//    @Test
//    public void listGamesSuccess() throws Exception{
//        //send in authToken
//        createUser();
//        loginUser();
//
//        //get list of Games
//        //assert true
//    }

}
