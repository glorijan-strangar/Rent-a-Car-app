package tests;

import static org.junit.Assert.*;

import java.util.ArrayList;
import java.util.List;

import org.junit.Test;

import enums.ClientCategory;
import model.Client;
import model.User;
import service.AuthService;
import service.UserService;

public class UserServiceTest {

    @Test
    public void addUserOdbijaDupliUsername() {
        UserService userService = new UserService(new AuthService());
        List<User> users = new ArrayList<>();
        users.add(TestDataFactory.createClient("c1", ClientCategory.NONE));

        boolean added = userService.addUser(TestDataFactory.createClient("c1", ClientCategory.STUDENT), users);

        assertFalse(added);
        assertEquals(1, users.size());
    }

    @Test
    public void findByUsernamePronalaziKorisnika() {
        UserService userService = new UserService(new AuthService());
        List<User> users = new ArrayList<>();
        Client client = TestDataFactory.createClient("c1", ClientCategory.NONE);
        users.add(client);

        assertSame(client, userService.findByUsername(client.getUsername(), users));
        assertNull(userService.findByUsername("nema", users));
    }
}
