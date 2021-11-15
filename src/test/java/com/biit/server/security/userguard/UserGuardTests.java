package com.biit.server.security.userguard;

import com.biit.server.security.AuthenticatedUserProvider;
import com.biit.server.security.IAuthenticatedUser;
import org.junit.Assert;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.testng.AbstractTestNGSpringContextTests;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

import static org.springframework.boot.test.context.SpringBootTest.WebEnvironment.RANDOM_PORT;

@SpringBootTest(webEnvironment = RANDOM_PORT)
@ExtendWith(MockitoExtension.class)
@Test(groups = "userGuard")
public class UserGuardTests extends AbstractTestNGSpringContextTests {

    public static final String PATIENT_NAME = "Saitama";
    public static final String PATIENT_NAME_2 = "Goku";
    public static final String PATIENT_PASSWORD = "asd123";


    @Autowired
    private UserGuardManager userGuardManager;

    @Autowired
    private AuthenticatedUserProvider userTestDataFactory;

    @BeforeMethod
    public void clearDatabase() {
        userTestDataFactory.clear();
    }

    @Test
    public void userGuardDoesNotChangeForOneUser() {
        IAuthenticatedUser authenticatedUser = userTestDataFactory.createUser(PATIENT_NAME, PATIENT_NAME, PATIENT_PASSWORD);

        IGuardCode guardCode1 = userGuardManager.getGuardCodeByUser(authenticatedUser.getUniqueId());
        IGuardCode guardCode2 = userGuardManager.getGuardCodeByUser(authenticatedUser.getUniqueId());

        // Code must not change in same user
        Assert.assertEquals(guardCode1, guardCode2);
    }

    @Test
    public void userGuardChangeForDifferentUser() {
        IAuthenticatedUser authenticatedUser1 = userTestDataFactory.createUser(PATIENT_NAME, PATIENT_NAME, PATIENT_PASSWORD);
        IAuthenticatedUser authenticatedUser2 = userTestDataFactory.createUser(PATIENT_NAME_2, PATIENT_NAME_2, PATIENT_PASSWORD);

        IGuardCode guardCode1 = userGuardManager.getGuardCodeByUser(authenticatedUser1.getUniqueId());
        IGuardCode guardCode2 = userGuardManager.getGuardCodeByUser(authenticatedUser2.getUniqueId());

        // Code must be different between different users.
        Assert.assertNotEquals(guardCode1, guardCode2);
    }

}
