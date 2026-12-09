package server.service;

import dataaccess.*;
import model.AuthData;
import model.UserData;
import model.request.LoginRequest;
import model.request.RegisterRequest;
import model.result.LoginResult;
import model.result.LogoutResult;
import model.result.RegisterResult;
import org.mindrot.jbcrypt.BCrypt;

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
        if (userDAO.getUser(request.username) != null) {
            throw new AlreadyTakenException("Error: already taken");
        }
        String hash = BCrypt.hashpw(request.password, BCrypt.gensalt());
        UserData user = new UserData(request.username, hash, request.email);
        userDAO.createUser(user);

        String authToken = UUID.randomUUID().toString();
        authDAO.createAuth(new AuthData(authToken, user.username()));

        return new RegisterResult(request.username, authToken);
    }

    public LoginResult login(LoginRequest request) throws DataAccessException, InvalidRequestException, UnauthException {
        //edge cases -> no password
        if (request.username == null || request.password == null) {
            throw new InvalidRequestException("Error: missing information");
        }

        UserData user = userDAO.getUser(request.username);
        if (user == null) {
            throw new UnauthException("Error: unauthorised");
        }
        if (!BCrypt.checkpw(request.password, user.password())) {
            throw new UnauthException("Error: unauthorised");
        }
        String authToken = UUID.randomUUID().toString();
        authDAO.createAuth(new AuthData(authToken, user.username()));

        return new LoginResult(request.username, authToken);
    }

    public LogoutResult logout(String authToken) throws DataAccessException, UnauthException, InvalidRequestException {
        //edge cases -> no auth, auth tokens dont match, auth doesnt exist
        if (authToken == null) {
            throw new UnauthException("Error: unauthorized");
        }
        // get and delete authToken
        if (authDAO.getAuth(authToken) == null) {
            throw new UnauthException("Error: unauthorised");
        } else {
            authDAO.delete(authToken);
        }
        return new LogoutResult();
    }
}
