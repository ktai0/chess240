package dataaccess;

import chess.ChessGame;
import model.GameData;

import java.util.Collection;
import java.util.HashMap;
import java.util.Map;

public class InCompGameDAO implements GameDAO {
    private final Map<Integer, GameData> games = new HashMap<>();
    private int gameCounter = 1234;

    @Override
    public void clear() {
        games.clear();
        gameCounter = 1234;
    }

    @Override
    public Collection<GameData> listGames() {
        return games.values();
    }

    @Override
    public GameData createGame(String gameName) {
        gameCounter += 1;
        GameData newGame = new GameData(gameCounter, null, null, gameName, new ChessGame());
        games.put(gameCounter, newGame);
        return newGame;
    }

    @Override
    public GameData joinGame(int gameID) {
        return games.get(gameID);
    }

    @Override
    public void joinedGame(GameData gameData) throws DataAccessException {
        games.put(gameData.gameID(), gameData);
    }
}
