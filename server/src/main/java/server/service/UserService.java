package server.service;

import dataaccess.*;
import model.AuthData;
import model.UserData;
import model.request.LoginRequest;
import model.request.LogoutRequest;
import model.request.RegisterRequest;
import model.result.LoginResult;
import model.result.LogoutResult;
import model.result.RegisterResult;

import java.nio.channels.UnsupportedAddressTypeException;
import java.util.UUID;

public class UserService {
    private final UserDAO userDAO;
    private final GameDAO gameDAO;
    private final AuthDAO authDAO;

    public UserService(UserDAO userDAO, GameDAO gameDAO, AuthDAO authDAO) {
        this.userDAO = userDAO;
        this.authDAO = authDAO;
        this.gameDAO = gameDAO;
    }

    public RegisterResult register(RegisterRequest request) throws DataAccessException, InvalidRequestException, AlreadyTakenException {
        if (request.username == null || request.password == null || request.email == null) {
            throw new InvalidRequestException("Error: missing information");
        }
        if(userDAO.getUser(request.username) != null ){
            throw new AlreadyTakenException ("Error: already taken");
        }
        UserData user = new UserData(request.username, request.password, request.email);
        userDAO.createUser(user);

        String authToken = UUID.randomUUID().toString();
        authDAO.createAuth(new AuthData(authToken, user.username()));

        return new RegisterResult(request.username, authToken);
    }

    public LoginResult login(LoginRequest request) throws DataAccessException,InvalidRequestException, UnauthException {
        //edge cases -> no password
        if (request.username == null|| request.password == null){
            throw new InvalidRequestException("Error: missing information");
        }

        UserData user = userDAO.getUser(request.username);
        String authToken = UUID.randomUUID().toString();
        authDAO.createAuth(new AuthData(authToken, user.username()));

        UserData storedUser = userDAO.getUser(request.username);

        if (!storedUser.username().equals(request.username) || !storedUser.password().equals(request.password)){
            throw new UnauthException("Error: unauthorised");
        }
        return new LoginResult(request.username, authToken);
    }

    public LogoutResult logout(LogoutRequest request) throws DataAccessException, UnauthException, InvalidRequestException {
        //edge cases -> no auth, auth tokens dont match, auth doesnt exist
        if (request.auth == null){
            throw new UnauthException("Error: unauthorized");
        }
        // get and delete authToken
        if (authDAO.getAuth(request.auth) == null){
            throw new InvalidRequestException("Error: Invalid request");
        }else {
            authDAO.delete(request.auth);
        }
        return null;
    }
}
