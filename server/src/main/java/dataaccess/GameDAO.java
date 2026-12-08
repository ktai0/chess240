package dataaccess;

import model.GameData;

import java.util.Collection;

public interface GameDAO {
    void clear() throws DataAccessException;

    Collection<GameData> listGames() throws DataAccessException;

    GameData createGame(String gameName) throws DataAccessException;

    GameData joinGame(int gameInfo) throws DataAccessException;

    void joinedGame(GameData game) throws DataAccessException;
}
