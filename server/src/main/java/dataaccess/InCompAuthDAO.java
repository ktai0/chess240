package dataaccess;

import model.AuthData;

import java.util.HashMap;
import java.util.Map;

public class InCompAuthDAO implements AuthDAO {
    private final Map<String, AuthData> auth = new HashMap<>();

    @Override
    public void clear() {
        auth.clear();
    }

    @Override
    public void delete(String authToken) {
        auth.remove(authToken);
    }

    @Override
    public AuthData getAuth(String authToken) {
        return auth.get(authToken);
    }

    @Override
    public void createAuth(AuthData authData) {
        auth.put(authData.authToken(), authData);
    }
}
