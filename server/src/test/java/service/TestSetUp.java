package service;

import dataaccess.*;
import model.request.LoginRequest;
import model.request.RegisterRequest;
import model.result.LoginResult;
import model.result.RegisterResult;
import org.junit.jupiter.api.BeforeEach;
import server.service.GameService;
import server.service.UserService;

public abstract class TestSetUp {
    protected AuthDAO authDAO = new InCompAuthDAO();
    protected UserDAO userDAO = new InCompUserDAO();
    protected GameDAO gameDAO = new InCompGameDAO();

    protected UserService userService = new UserService(userDAO, gameDAO, authDAO);
    protected GameService gameService = new GameService(userDAO, gameDAO, authDAO);

    protected RegisterResult createUser() throws InvalidRequestException,
            DataAccessException, AlreadyTakenException {
        return userService.register(new RegisterRequest("jane", "12345", "j@byu.edu"));
    }

    protected LoginResult loginUser() throws InvalidRequestException,
            DataAccessException, UnauthException {
        return userService.login(new LoginRequest("jane", "12345"));
    }

    @BeforeEach
    public void clearBeforeEach() throws Exception {
        authDAO.clear();
        userDAO.clear();
        gameDAO.clear();
    }
}