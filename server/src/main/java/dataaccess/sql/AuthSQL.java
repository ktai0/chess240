//package dataaccess.sql;
//
//import com.google.gson.Gson;
//import dataaccess.DataAccessException;
//import dataaccess.DatabaseManager;
//
//import java.sql.Connection;
//import java.sql.PreparedStatement;
//import java.sql.SQLException;
//
//public class AuthSQL {
//    private static final Gson GSON = new Gson();
//
//    //create relations
//    public AuthSQL() throws DataAccessException {
//        DatabaseManager.createDatabase();
//        String sql = """
//                CREATE TABLE IF NOT EXISTS auth(
//                authToken VARCHAR(255),
//                username VARCHAR(255),
//                PRIMARY KEY (authToken)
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
//             PreparedStatement preparedStatement = connection.prepareStatement("TRUNCATE auth")) {
//            preparedStatement.executeUpdate();
//        } catch (SQLException e) {
//            throw new DataAccessException("Error: " + e.getMessage(), e);
//        }
//    }
//    //getAuth
//    //delete
//    //createAuth
//}
