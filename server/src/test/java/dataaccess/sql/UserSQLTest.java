package dataaccess.sql;

import dataaccess.*;
import model.UserData;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

public class UserSQLTest {
    private UserSQL userSQL;

    public UserData createUser() throws Exception {
        UserData user = new UserData("jane","12345", "j@byu.edu");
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
    public void createUserSuccess() throws Exception {
        //create UserData and SQL
        //find userData through sql
        //assert

    }
//    @Test
//    public void createUser
}
