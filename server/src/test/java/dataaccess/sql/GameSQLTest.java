package dataaccess.sql;

import chess.ChessGame;
import dataaccess.*;
import model.GameData;
import model.UserData;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.util.Collection;

public class GameSQLTest {
    private GameSQL gameSQL;

    public GameData createGame(int gameID, String whiteUsername,
                               String blackUsername, String gameName, ChessGame newGame ) throws Exception {
        GameData game = new GameData(gameID, whiteUsername, blackUsername, gameName, newGame);
        return gameSQL.createGame(game.gameName());
    }

    @BeforeEach
    public void clearBeforeEach() throws Exception {
        //new userSQL
        gameSQL = new GameSQL();
        gameSQL.clear();
    }

    //clear
    @Test
    public void clear() throws Exception {
        GameData game = createGame(1234,"john",
                "white","game1", new ChessGame());
        Assertions.assertFalse(gameSQL.listGames().isEmpty());
        gameSQL.clear();
        Assertions.assertTrue(gameSQL.listGames().isEmpty());
    }

    //list game
    @Test
    public void listGameSuccess() throws Exception {
        //create games -> call list games -> assert
        createGame(1234, "john",
                "Sarah", "game1", new ChessGame());
        createGame(1235, "jo",
                "Sara", "game2", new ChessGame());
        Collection<GameData> games = gameSQL.listGames();
        Assertions.assertEquals(2, games.size());
        Assertions.assertDoesNotThrow(() -> gameSQL.listGames());
    }

    @Test
    public void listGameFail() throws Exception {
        //don't create games -> call list games -> assert none
        Collection<GameData> games = gameSQL.listGames();
        Assertions.assertEquals(0, games.size());
    }

    //create game
    @Test
    public void createGameSuccess() throws Exception{
        //create games -> join the game to make sure possible -> assert
        GameData game = createGame(1234, "john",
                "Sarah", "game1", new ChessGame());
        GameData result = gameSQL.joinGame(game.gameID());
        Assertions.assertNotNull(result);
        Assertions.assertEquals("game1", result.gameName());
        Assertions.assertDoesNotThrow(() -> gameSQL.createGame(game.gameName()));
    }

    @Test
    public void createGamesNull() throws Exception {
        //create null game, assert throws
        Assertions.assertThrows(DataAccessException.class, ()->gameSQL.createGame(null));
    }
    //join game
    @Test
    public void joinGameSuccess() throws Exception {
        //create game -> call join game -> assertions
        GameData game = createGame(1234, "john",
                "Sarah", "game1", new ChessGame());
        GameData result = gameSQL.joinGame(game.gameID());
        Assertions.assertNotNull(result);
        Assertions.assertEquals(game.gameID(), result.gameID());
        Assertions.assertEquals(game.gameName(), result.gameName());
        Assertions.assertDoesNotThrow(() -> gameSQL.joinGame(game.gameID()));
    }

    @Test
    public void joinGameUnauth() throws Exception {
        //create game, join with invalid gameID, assert
        createGame(1234, "john",
                "sarah", "game1", new ChessGame());
        GameData join = gameSQL.joinGame(0);
        Assertions.assertNull(join);
    }
    //joined game
    @Test
    public void joinedGameSuccess() throws Exception {
        //create game shells, join with username, assert
        GameData game = createGame(1234, null,
                null, "game1", new ChessGame());
        GameData joined = new GameData(game.gameID(), "john",
                null, game.gameName(), game.game());
        gameSQL.joinedGame(joined);
        GameData result = gameSQL.joinGame(game.gameID());
        Assertions.assertEquals("john", result.whiteUsername());
        Assertions.assertNull(result.blackUsername());
    }

    @Test
    public void joinedGameInvalid() throws Exception{
        //update Nonexistent game -> join nonexistent game -> assert
        GameData noExist = new GameData(0, "john",
                "sarah", "noExist", new ChessGame());
        gameSQL.joinedGame(noExist);
        Assertions.assertNull(gameSQL.joinGame(noExist.gameID()));
        Collection<GameData> games = gameSQL.listGames();
        Assertions.assertEquals(0, games.size());
    }

    @Test
    public void databaseError() throws Exception {
        //drop auth table -> call each method -> assert
        GameData game = createGame(1234, null,
                null, "game1", new ChessGame());
        try (Connection connection = DatabaseManager.getConnection();
             PreparedStatement preparedStatement = connection.prepareStatement("DROP TABLE games")) {
            preparedStatement.executeUpdate();
        }
        Assertions.assertThrows(DataAccessException.class, () -> gameSQL.clear());
        Assertions.assertThrows(DataAccessException.class, () -> gameSQL.createGame(game.gameName()));
        Assertions.assertThrows(DataAccessException.class, () -> gameSQL.listGames());
        Assertions.assertThrows(DataAccessException.class, () -> gameSQL.joinGame(game.gameID()));
        Assertions.assertThrows(DataAccessException.class, () -> gameSQL.joinedGame(game));
    }
}
