package service;

import dataaccess.*;
import model.request.LoginRequest;
import model.request.LogoutRequest;
import model.request.RegisterRequest;
import model.result.LoginResult;
import model.result.RegisterResult;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import server.service.GameService;
import server.service.UserService;

public class UserServiceTest {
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
    public void clearBeforeEach() throws Exception{
        authDAO.clear();
        userDAO.clear();
        gameDAO.clear();
    }
    @Test
    public void registerSuccess() throws Exception{
        RegisterResult result = createUser();
        Assertions.assertEquals("jane", result.username());
        Assertions.assertNotNull(result.authToken());
    }
    @Test
    public void alreadyTaken() throws Exception{
        RegisterResult result = createUser();
        //register with same username
        RegisterRequest request = new RegisterRequest("jane", "12345", "j@byu.edu");
        Assertions.assertThrows(AlreadyTakenException.class, () ->userService.register(request));
    }
    @Test
    public void registerNullInfo() throws Exception{
        RegisterResult result = createUser();
        //register with missing userdata
        RegisterRequest request = new RegisterRequest("jane", "12345", null);
        Assertions.assertThrows(InvalidRequestException.class, () ->userService.register(request));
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
        Assertions.assertThrows(UnauthException.class, () ->userService.login(loginRequest));
    }
    @Test
    public void loginNullInfo() throws Exception{
        RegisterResult registerResult = createUser();
        //login with missing userdata
        LoginRequest loginRequest = new LoginRequest(null, "23456");
        Assertions.assertThrows(InvalidRequestException.class, () ->userService.login(loginRequest));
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
        userService.logout(logoutRequest.auth);
        Assertions.assertNull(authDAO.getAuth(result.authToken()));
    }
    @Test
    public void logoutInvalid() throws Exception{
        //authToken null
        createUser();
        loginUser();
        LogoutRequest logoutRequest = new LogoutRequest(null);
        Assertions.assertThrows(UnauthException.class, () ->userService.logout(logoutRequest.auth));
    }
    @Test
    public void logoutUnauth() throws Exception{
        //invalid authToken
        createUser();
        loginUser();
        LogoutRequest logoutRequest = new LogoutRequest("abacd");
        Assertions.assertThrows(UnauthException.class, () ->userService.logout(logoutRequest.auth));
    }
}
