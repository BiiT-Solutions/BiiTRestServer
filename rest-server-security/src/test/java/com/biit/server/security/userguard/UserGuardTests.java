package com.biit.server.security.userguard;

/*-
 * #%L
 * Rest Server Security
 * %%
 * Copyright (C) 2021 - 2025 BiiT Sourcing Solutions S.L.
 * %%
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU Affero General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU Affero General Public License
 * along with this program.  If not, see <http://www.gnu.org/licenses/>.
 * #L%
 */

import com.biit.server.security.AuthenticatedUserProvider;
import com.biit.server.security.model.IAuthenticatedUser;
import com.biit.server.security.providers.UserGuardProvider;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.testng.AbstractTestNGSpringContextTests;
import org.testng.Assert;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

import static org.springframework.boot.test.context.SpringBootTest.WebEnvironment.RANDOM_PORT;

@SpringBootTest(webEnvironment = RANDOM_PORT)
@ExtendWith(MockitoExtension.class)
@Test(groups = "userGuard")
public class UserGuardTests extends AbstractTestNGSpringContextTests {

    public static final String USER_NAME = "Saitama";
    private static final String USER_UNIQUE_ID = "00000000AA";
    private static final String USER_FIRST_NAME = "Saitama";
    private static final String USER_LAST_NAME = "Garou";

    public static final String USER_NAME_2 = "Goku";
    public static final String USER_UNIQUE_ID_2 = "Goku";
    public static final String USER_FIRST_NAME_2 = "Goku";
    public static final String USER_LAST_NAME_2 = "Son";
    public static final String PATIENT_PASSWORD = "my-password";


    @Autowired
    private UserGuardProvider userGuardProvider;

    @Autowired
    private AuthenticatedUserProvider userTestDataFactory;

    @BeforeMethod
    public void clearDatabase() {
        userTestDataFactory.clear();
    }

    @Test
    public void userGuardDoesNotChangeForOneUser() {
        IAuthenticatedUser authenticatedUser = userTestDataFactory.createUser(USER_NAME, USER_UNIQUE_ID, USER_FIRST_NAME, USER_LAST_NAME, PATIENT_PASSWORD);

        UserGuardCode guardCode1 = userGuardProvider.getGuardCodeByUser(authenticatedUser.getUID());
        UserGuardCode guardCode2 = userGuardProvider.getGuardCodeByUser(authenticatedUser.getUID());

        // Code must not change in the same user
        Assert.assertEquals(guardCode1, guardCode2);
    }

    @Test
    public void userGuardChangeForDifferentUser() {
        IAuthenticatedUser authenticatedUser1 = userTestDataFactory.createUser(USER_NAME, USER_UNIQUE_ID, USER_FIRST_NAME, USER_LAST_NAME, PATIENT_PASSWORD);
        IAuthenticatedUser authenticatedUser2 = userTestDataFactory.createUser(USER_NAME_2, USER_UNIQUE_ID_2, USER_FIRST_NAME_2, USER_LAST_NAME_2, PATIENT_PASSWORD);

        UserGuardCode guardCode1 = userGuardProvider.getGuardCodeByUser(authenticatedUser1.getUID());
        UserGuardCode guardCode2 = userGuardProvider.getGuardCodeByUser(authenticatedUser2.getUID());

        // Code must be different between different users.
        Assert.assertNotEquals(guardCode1, guardCode2);
    }

}
