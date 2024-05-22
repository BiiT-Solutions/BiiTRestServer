package com.biit.server.rest;

import com.biit.server.exceptions.UserNotFoundException;
import com.biit.usermanager.client.providers.AuthenticatedUserProvider;
import com.biit.server.security.rest.exceptions.InvalidPasswordException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.testng.AbstractTestNGSpringContextTests;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;

@SpringBootTest
public class PasswordTests extends AbstractTestNGSpringContextTests {
    private static final String USER_NAME = "user";
    private final static String USER_FIRST_NAME = "Test";
    private final static String USER_LAST_NAME = "User";
    private static final String USER_PASSWORD = "password";

    private static final String USER_NEW_PASSWORD = "password2";

    @Autowired
    private AuthenticatedUserProvider authenticatedUserProvider;

    @BeforeClass
    public void setUp() {
        authenticatedUserProvider.createUser(USER_NAME, USER_FIRST_NAME + " " + USER_LAST_NAME, USER_PASSWORD);
    }

    @Test(expectedExceptions = UserNotFoundException.class)
    public void updatePasswordInvalidUser() {
        authenticatedUserProvider.updatePassword(USER_NAME + "_error", USER_PASSWORD, USER_NEW_PASSWORD, null);
    }

    @Test(expectedExceptions = InvalidPasswordException.class)
    public void updatePasswordInvalidOld() {
        authenticatedUserProvider.updatePassword(USER_NAME, USER_PASSWORD + "_error", USER_NEW_PASSWORD, null);
    }

    @Test
    public void updatePasswordCorrectOld() {
        authenticatedUserProvider.updatePassword(USER_NAME, USER_PASSWORD, USER_NEW_PASSWORD, null);
        authenticatedUserProvider.updatePassword(USER_NAME, USER_NEW_PASSWORD, USER_PASSWORD, null);
    }
}
