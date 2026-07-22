package tests;

import static org.junit.Assert.*;

import java.util.ArrayList;
import java.util.List;

import org.junit.Test;

import enums.ClientCategory;
import model.Client;
import model.User;
import service.AuthService;

public class AuthServiceTest {

    @Test
    public void loginPrihvataTacnePodatkeIOdbijaPogresne() {
        AuthService authService = new AuthService();
        List<User> users = new ArrayList<>();
        Client client = TestDataFactory.createClient("c1", ClientCategory.NONE);
        users.add(client);

        assertSame(client, authService.login(client.getUsername(), "123", users));
        assertNull(authService.login(client.getUsername(), "pogresna", users));
    }

    @Test
    public void usernameExistsPronalaziPostojecegKorisnika() {
        AuthService authService = new AuthService();
        List<User> users = new ArrayList<>();
        Client client = TestDataFactory.createClient("c1", ClientCategory.NONE);
        users.add(client);

        assertTrue(authService.usernameExists(client.getUsername(), users));
        assertFalse(authService.usernameExists("nema", users));
    }
}
