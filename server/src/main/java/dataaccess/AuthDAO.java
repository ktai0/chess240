package dataaccess;

import model.AuthData;

public interface AuthDAO {
    void clear() throws DataAccessException;

    AuthData getAuth(String authToken) throws DataAccessException;

    void delete(String authToken) throws DataAccessException;

    void createAuth(AuthData authData) throws DataAccessException;
}
