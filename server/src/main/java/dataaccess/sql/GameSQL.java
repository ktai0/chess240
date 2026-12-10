package dataaccess.sql;

import chess.ChessGame;
import com.google.gson.Gson;
import dataaccess.DataAccessException;
import dataaccess.DatabaseManager;
import dataaccess.GameDAO;
import model.GameData;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Collection;

public class GameSQL implements GameDAO {
    private static final Gson GSON = new Gson();

    //create relations
    public GameSQL() throws DataAccessException {
        DatabaseManager.createDatabase();
        String sql = """
                CREATE TABLE IF NOT EXISTS games(
                gameID int NOT NULL AUTO_INCREMENT,
                whiteUsername VARCHAR(255),
                blackUsername VARCHAR(255),
                gameName VARCHAR(255) NOT NULL,
                game LONGTEXT NOT NULL,
                PRIMARY KEY (gameID)
                )""";
        try (Connection connection = DatabaseManager.getConnection();
             PreparedStatement preparedStatement = connection.prepareStatement(sql)) {
            preparedStatement.executeUpdate();
        } catch (SQLException e){
            throw new DataAccessException("Error: database error", e);
        }
    }

    //clear
    @Override
    public void clear() throws DataAccessException{
        try (Connection connection = DatabaseManager.getConnection();
             PreparedStatement preparedStatement = connection.prepareStatement("TRUNCATE games")) {
            preparedStatement.executeUpdate();
        } catch (SQLException e) {
            throw new DataAccessException("Error: " + e.getMessage(), e);
        }
    }

    //list games
    @Override
    public Collection<GameData> listGames() throws DataAccessException{
        Collection<GameData> games = new ArrayList<>();
        try (Connection connection = DatabaseManager.getConnection();
             PreparedStatement preparedStatement = connection.prepareStatement(
                     "SELECT gameID, whiteUsername, blackUsername, gameName, game  FROM games ");
             ResultSet resultSet = preparedStatement.executeQuery()) {
            while (resultSet.next()) {
                games.add(new GameData(
                        resultSet.getInt("gameID"),
                        resultSet.getString("whiteUsername"),
                        resultSet.getString("blackUsername"),
                        resultSet.getString("gameName"),
                        GSON.fromJson(resultSet.getString("game"), ChessGame.class)));
            } return games;
        } catch (SQLException e) {
            throw new DataAccessException("Error: " + e.getMessage(),e);
        }
    }

    //create games
    @Override
    public GameData createGame(String gameName) throws DataAccessException {
        ChessGame game = new ChessGame();
        try (Connection connection = DatabaseManager.getConnection();
             PreparedStatement preparedStatement = connection.prepareStatement(
                     "INSERT INTO games (gameName, game) VALUES (?,?)",
                     PreparedStatement.RETURN_GENERATED_KEYS)) {
            preparedStatement.setString(1, gameName);
            preparedStatement.setString(2, GSON.toJson(game));
            preparedStatement.executeUpdate();
            try (ResultSet resultSet = preparedStatement.getGeneratedKeys()) {
                if (resultSet.next()) {
                    int id = resultSet.getInt(1);
                    return new GameData(id, null, null, gameName, game);
                }
                throw new DataAccessException("Error: gameID failure");
            }
        } catch (SQLException e){
            throw new DataAccessException("Error: " + e.getMessage(), e);
        }

    }
    //join games
    @Override
    public GameData joinGame(int gameID) throws DataAccessException {
        try (Connection connection = DatabaseManager.getConnection();
             PreparedStatement preparedStatement = connection.prepareStatement(
                     "SELECT gameID, whiteUsername, blackUsername, gameName, game\n" +
                     "FROM games WHERE gameID = ?")) {
            preparedStatement.setInt(1, gameID);
            try (ResultSet resultSet = preparedStatement.executeQuery()){
                if (resultSet.next()) {
                    return new GameData(
                            resultSet.getInt("gameID"),
                            resultSet.getString("whiteUsername"),
                            resultSet.getString("blackUsername"),
                            resultSet.getString("gameName"),
                            GSON.fromJson(resultSet.getString("game"), ChessGame.class));
                }
                return null;
            }
        } catch (SQLException e){
            throw new DataAccessException("Error: " + e.getMessage(), e);
        }
    }
    //joined games
    @Override
    public void joinedGame(GameData game) throws DataAccessException {
        try (Connection connection = DatabaseManager.getConnection();
             PreparedStatement preparedStatement = connection.prepareStatement(
                     "UPDATE games SET whiteUsername = ?, blackUsername = ?, game = ?\n" +
                     "WHERE gameID =?")) {
            preparedStatement.setString(1, game.whiteUsername());
            preparedStatement.setString(2, game.blackUsername());
            preparedStatement.setString(3, GSON.toJson(game.game()));
            preparedStatement.setInt(4, game.gameID());
            preparedStatement.executeUpdate();
    } catch (SQLException e){
            throw new DataAccessException("Error: " + e.getMessage(), e);
        }
    }
}

