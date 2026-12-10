package dataaccess.sql;

import chess.ChessGame;
import dataaccess.DataAccessException;
import dataaccess.DatabaseManager;
import model.AuthData;
import model.GameData;
import model.UserData;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

public class AuthSQLTest {
    private AuthSQL authSQL;

    public AuthData createAuth() throws Exception {
        AuthData auth = new AuthData("ajdue,s12", "jane");
        authSQL.createAuth(auth);
        return auth;
    }

    @BeforeEach
    public void clearBeforeEach() throws Exception {
        //new userSQL
        authSQL = new AuthSQL();
        authSQL.clear();
    }

    //clear
    @Test
    public void clearSuccess() throws Exception {
        AuthData auth = createAuth();
        Assertions. assertNotNull(authSQL.getAuth(auth.authToken()));
        authSQL.clear();
        Assertions.assertNull(authSQL.getAuth(auth.authToken()));
    }

    @Test
    public void getAuthSuccess() throws Exception {
        //create auth-> call get auth -> assert
        AuthData auth = createAuth();
        AuthData result = authSQL.getAuth(auth.authToken());
        //assert
        Assertions.assertNotNull(result);
        Assertions.assertEquals(auth, result);
    }
    @Test
    public void getAuthFail() throws Exception {
        //create auth -> call get auth with wrong authToken -> assert
        AuthData auth = createAuth();
        AuthData result = authSQL.getAuth("random");
        Assertions.assertNull(result);
    }

    //deleteSuccess
    @Test
    public void deleteSuccess() throws Exception {
        //create auth -> assert Not null -> delete auth -> assert Null
        AuthData auth = createAuth();
        Assertions.assertNotNull(auth);
        authSQL.delete(auth.authToken());
        Assertions.assertNull(authSQL.getAuth(auth.authToken()));
    }
    @Test
    public void deleteFail() throws Exception {
        //delete nonexistent token -> assert the tables are still the same
        AuthData auth = createAuth();
        authSQL.delete("noExist");
        Assertions.assertNotNull(authSQL.getAuth(auth.authToken()));
    }

    @Test
    public void createAuthSuccess() throws Exception {
        //create auth -> find auth -> assert
        AuthData auth = createAuth();
        try (Connection connection = DatabaseManager.getConnection();
             PreparedStatement preparedStatement = connection.prepareStatement
                     ("SELECT authToken, username FROM auth WHERE authToken = ? ")) {
            preparedStatement.setString(1, auth.authToken());
            try (ResultSet resultSet = preparedStatement.executeQuery()) {
                Assertions.assertTrue(resultSet.next());
                Assertions.assertEquals(auth.authToken(), resultSet.getString("authToken"));
                Assertions.assertEquals(auth.username(), resultSet.getString("username"));
            }
        }
    }
    @Test
    public void createAuthFail() throws Exception {
        //create null auth -> assert
        AuthData auth = new AuthData(null, null);
        Assertions.assertThrows(DataAccessException.class,() -> authSQL.createAuth(auth));
    }

    @Test
    public void databaseError() throws Exception {
        //drop auth table -> call each method -> assert
        AuthData auth = createAuth();
        try (Connection connection = DatabaseManager.getConnection();
             PreparedStatement preparedStatement = connection.prepareStatement("DROP TABLE auth")) {
            preparedStatement.executeUpdate();
        }
        Assertions.assertThrows(DataAccessException.class, () -> authSQL.clear());
        Assertions.assertThrows(DataAccessException.class, () -> authSQL.createAuth(auth));
        Assertions.assertThrows(DataAccessException.class, () -> authSQL.getAuth(auth.authToken()));
        Assertions.assertThrows(DataAccessException.class, () -> authSQL.delete(auth.authToken()));

    }
}
