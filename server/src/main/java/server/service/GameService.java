package server.service;

import dataaccess.*;
import model.AuthData;
import model.GameData;
import model.result.ListGameResult;

import java.util.Collection;

public class GameService {
    private final UserDAO userDAO;
    private final GameDAO gameDAO;
    private final AuthDAO authDAO;

    public GameService(UserDAO userDAO, GameDAO gameDAO, AuthDAO authDAO) {
        this.userDAO = userDAO;
        this.authDAO = authDAO;
        this.gameDAO = gameDAO;
    }

    public ListGameResult listGame(String authToken) throws UnauthException, DataAccessException{
        if (authDAO.getAuth(authToken) == null) {
            throw new UnauthException("Error: Auth Token not found");
        }
        Collection<GameData> games = gameDAO.listGames();

        return new ListGameResult(games);
    }

}
