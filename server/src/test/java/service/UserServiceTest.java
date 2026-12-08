package service;

import dataaccess.*;
import model.request.LoginRequest;
import model.request.LogoutRequest;
import model.request.RegisterRequest;
import model.result.LoginResult;
import model.result.RegisterResult;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

public class UserServiceTest extends TestSetUp{
    @Test
    public void registerSuccess() throws Exception {
        RegisterResult result = createUser();
        Assertions.assertEquals("jane", result.username());
        Assertions.assertNotNull(result.authToken());
    }

    @Test
    public void alreadyTaken() throws Exception {
        createUser();
        //register with same username
        RegisterRequest request = new RegisterRequest("jane", "12345", "j@byu.edu");
        Assertions.assertThrows(AlreadyTakenException.class, () -> userService.register(request));
    }

    @Test
    public void registerNullInfo() throws Exception {
        createUser();
        //register with missing userdata
        RegisterRequest request = new RegisterRequest("jane", "12345", null);
        Assertions.assertThrows(InvalidRequestException.class, () -> userService.register(request));
    }

    @Test
    public void loginSuccess() throws Exception {
        createUser();
        LoginResult result = loginUser();
        //assert equals userData == username
        Assertions.assertEquals("jane", result.username());
        Assertions.assertNotNull(result.authToken());
    }

    @Test
    public void loginUnauthorizedAccess() throws Exception {
        createUser();
        //register with incorrect password
        LoginRequest loginRequest = new LoginRequest("jane", "23456");
        Assertions.assertThrows(UnauthException.class, () -> userService.login(loginRequest));
    }

    @Test
    public void loginNullInfo() throws Exception {
        createUser();
        //login with missing userdata
        LoginRequest loginRequest = new LoginRequest(null, "23456");
        Assertions.assertThrows(InvalidRequestException.class, () -> userService.login(loginRequest));
    }

    @Test
    public void logoutSuccess() throws Exception {
        //create user
        RegisterResult result = createUser();
        //login with correct parameters
        loginUser();
        //retrieve the authToken
        LogoutRequest logoutRequest = new LogoutRequest(result.authToken());
        //logout
        userService.logout(logoutRequest.auth);
        Assertions.assertNull(authDAO.getAuth(result.authToken()));
    }

    @Test
    public void logoutInvalid() throws Exception {
        //authToken null
        createUser();
        loginUser();
        LogoutRequest logoutRequest = new LogoutRequest(null);
        Assertions.assertThrows(UnauthException.class, () -> userService.logout(logoutRequest.auth));
    }

    @Test
    public void logoutUnauth() throws Exception {
        //invalid authToken
        createUser();
        loginUser();
        LogoutRequest logoutRequest = new LogoutRequest("abacd");
        Assertions.assertThrows(UnauthException.class, () -> userService.logout(logoutRequest.auth));
    }
}
