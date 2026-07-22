package service;

import java.util.List;

import model.User;

public class UserService {
    private AuthService authService;

    public UserService(AuthService authService) {
        this.authService = authService;
    }

    public boolean addUser(User newUser, List<User> users) {
        if (authService.usernameExists(newUser.getUsername(), users)) {
            return false;
        }

        users.add(newUser);
        return true;
    }

    public User findByUsername(String username, List<User> users) {
        for (User user : users) {
            if (user.getUsername().equals(username)) {
                return user;
            }
        }

        return null;
    }
}
