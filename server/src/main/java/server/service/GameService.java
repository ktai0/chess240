package server.service;

import dataaccess.*;
import model.AuthData;
import model.GameData;
import model.request.CreateGameRequest;
import model.request.JoinGameRequest;
import model.result.CreateGameResult;
import model.result.JoinGameResult;
import model.result.ListGameResult;
import org.jetbrains.annotations.NotNull;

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

    public ListGameResult listGame(String authToken) throws UnauthException, DataAccessException {
        if (authDAO.getAuth(authToken) == null) {
            throw new UnauthException("Error: Auth Token not found");
        }
        Collection<GameData> games = gameDAO.listGames();

        return new ListGameResult(games);
    }

    public CreateGameResult createGame(CreateGameRequest request, String authToken)
            throws UnauthException, DataAccessException, InvalidRequestException {
        if (authDAO.getAuth(authToken) == null) {
            throw new UnauthException("Error: unauthorized");
        }
        if (request.gameName == null) {
            throw new InvalidRequestException("Error: missing information");
        }
        GameData newGame = gameDAO.createGame(request.gameName);

        return new CreateGameResult(newGame.gameID());
    }

    public JoinGameResult joinGame(JoinGameRequest request, String authToken)
            throws UnauthException, DataAccessException, InvalidRequestException, AlreadyTakenException {
        AuthData auth = authDAO.getAuth(authToken);
        if (auth == null) {
            throw new UnauthException("Error: unauthorised");
        }
        if (request.gameID <= 0 || request.playerColor == null) {
            throw new InvalidRequestException("Error: Bad Request");
        }
        if (!request.playerColor.equals("WHITE") && !request.playerColor.equals("BLACK")) {
            throw new InvalidRequestException("Error: Bad Request");
        }

        GameData game = gameDAO.joinGame(request.gameID);
        if (game == null) {
            throw new InvalidRequestException("Error: bad request");
        }
        GameData joinedGame = getJoinedGame(request, game, auth);
        gameDAO.joinedGame(joinedGame);

        return new JoinGameResult();
    }

    @NotNull
    private static GameData getJoinedGame(JoinGameRequest request, GameData game, AuthData auth) throws AlreadyTakenException {
        GameData joinedGame;
        if (request.playerColor.equals("WHITE")) {
            if (game.whiteUsername() != null) {
                throw new AlreadyTakenException("Error: Already Taken");
            }

            joinedGame = new GameData(game.gameID(), auth.username(), game.blackUsername(), game.gameName(), game.game());
        } else {
            if (game.blackUsername() != null) {
                throw new AlreadyTakenException("Error: already taken");
            }
            joinedGame = new GameData(game.gameID(), game.whiteUsername(), auth.username(), game.gameName(), game.game());
        }
        return joinedGame;
    }
}
