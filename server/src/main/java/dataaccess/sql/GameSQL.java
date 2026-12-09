//package dataaccess.sql;
//
//import chess.ChessGame;
//import dataaccess.DataAccessException;
//import dataaccess.DatabaseManager;
//import dataaccess.GameDAO;
//import model.GameData;
//import model.UserData;
//
//import java.sql.Connection;
//import java.sql.PreparedStatement;
//import java.sql.SQLException;
//
//public class GameSQL implements GameDAO {
//    //create relations
//    public GameSQL() throws DataAccessException {
//        DatabaseManager.createDatabase();
//        String sql = """
//                CREATE TABLE IF NOT EXISTS user (
//                gameID int NOT NULL,
//                whiteUsername VARCHAR(255) NOT NULL,
//                blackUsername VARCHAR(255) NOT NULL,
//                gameName VARCHAR(255) NOT NULL
//                game ChessGame NOT NULL
//                PRIMARY KEY (gameID)
//                )""";
//        try (Connection connection = DatabaseManager.getConnection();
//             PreparedStatement preparedStatement = connection.prepareStatement(sql)) {
//            preparedStatement.executeUpdate();
//        } catch (SQLException e){
//            throw new DataAccessException("Error: database error", e);
//        }
//    }
//
//    //clear
//    @Override
//    public void clear() throws DataAccessException{
//        try (Connection connection = DatabaseManager.getConnection();
//             PreparedStatement preparedStatement = connection.prepareStatement("TRUNCATE games")) {
//            preparedStatement.executeUpdate();
//        } catch (SQLException e) {
//            throw new DataAccessException("Error: " + e.getMessage(), e);
//        }
//    }
//
//    //list games
//    //create games
//    @Override
//    public GameData createGame(String gameName) throws DataAccessException {
//        String sql = """
//                INSERT INTO games (gameName)
//                VALUES (?)
//                """;
//        try (Connection connection = DatabaseManager.getConnection();
//             PreparedStatement preparedStatement = connection.prepareStatement(sql)) {
//            preparedStatement.setString(1, gameName);
//            preparedStatement.executeUpdate();
//        } catch (SQLException e){
//            throw new DataAccessException("Error: " + e.getMessage(), e);
//        }
//    }
//    //join games
//    //joined games
//}
