package service;

import java.util.List;

import model.User;

public class AuthService {

    public User login(String username, String password, List<User> users) {
        for (User user : users) {
            boolean usernameMatches = user.getUsername().equals(username);
            boolean passwordMatches = user.getPassword().equals(password);

            if (usernameMatches && passwordMatches) {
                return user;
            }
        }

        return null;
    }

    public boolean usernameExists(String username, List<User> users) {
        for (User user : users) {
            if (user.getUsername().equals(username)) {
                return true;
            }
        }

        return false;
    }
}
