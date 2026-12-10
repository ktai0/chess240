package dataaccess.sql;

import dataaccess.*;
import model.UserData;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

public class UserSQLTest {
    private UserSQL userSQL;

    public UserData createUser() throws Exception {
        UserData user = new UserData("jane", "12345", "j@byu.edu");
        userSQL.createUser(user);
        return user;
    }

    @BeforeEach
    public void clearBeforeEach() throws Exception {
        //new userSQL
        userSQL = new UserSQL();
        userSQL.clear();
    }

    @Test
    public void clear() throws Exception {
        UserData user = createUser();
        Assertions. assertNotNull(userSQL.getUser(user.username()));
        userSQL.clear();
        Assertions.assertNull(userSQL.getUser(user.username()));
    }

    @Test
    public void getUserSuccess() throws Exception {
        //create UserData and SQL
        UserData user = createUser();
        //find userData through sql
        UserData result = userSQL.getUser(user.username());
        //assert
        Assertions.assertNotNull(result);
        Assertions.assertEquals(user, result);
    }

    @Test
    public void getUserFail() throws Exception {
        UserData user = createUser();
        //find userData with false username
        UserData result = userSQL.getUser("john");
        Assertions.assertNull(result);
    }

    @Test
    public void createUserSuccess() throws Exception {
        //create UserData and SQL
        UserData user = createUser();
        //find userData through sql
        try (Connection connection = DatabaseManager.getConnection();
             PreparedStatement preparedStatement = connection.prepareStatement
                     ("SELECT username, password, email FROM user WHERE username = ? ")) {
            preparedStatement.setString(1, user.username());
            try (ResultSet resultSet = preparedStatement.executeQuery()) {
                Assertions.assertTrue(resultSet.next());
                Assertions.assertEquals(user.username(), resultSet.getString("username"));
                Assertions.assertEquals(user.password(), resultSet.getString("password"));
                Assertions.assertEquals(user.email(), resultSet.getString("email"));
            }
        }
    }

    @Test
    public void createUserFail() throws Exception {
        UserData user = new UserData(null, "12345", "j@byu.edu");
        Assertions.assertThrows(DataAccessException.class,() -> userSQL.createUser(user));
    }

    @Test
    public void databaseError() throws Exception {
        //drop auth table -> call each method -> assert
        UserData user = createUser();
        try (Connection connection = DatabaseManager.getConnection();
             PreparedStatement preparedStatement = connection.prepareStatement("DROP TABLE user")) {
            preparedStatement.executeUpdate();
        }
        Assertions.assertThrows(DataAccessException.class, () -> userSQL.clear());
        Assertions.assertThrows(DataAccessException.class, () -> userSQL.createUser(user));
        Assertions.assertThrows(DataAccessException.class, () -> userSQL.getUser(user.username()));
    }
}
