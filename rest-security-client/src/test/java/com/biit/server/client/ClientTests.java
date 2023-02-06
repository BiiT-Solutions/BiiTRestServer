package com.biit.server.client;

import com.biit.rest.exceptions.UnprocessableEntityException;
import com.biit.server.TestRestServer;
import com.biit.server.security.model.AuthRequest;
import com.biit.server.user.AuthenticatedUserProvider;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.web.server.LocalServerPort;
import org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers;
import org.springframework.test.context.testng.AbstractTestNGSpringContextTests;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;
import org.testng.Assert;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.DEFINED_PORT, classes = TestRestServer.class)
@ExtendWith(MockitoExtension.class)
@Test(groups = "clientTests")
public class ClientTests extends AbstractTestNGSpringContextTests {
    private static final String USER_NAME = "admin";
    private static final String USER_UNIQUE_ID = "00000000AA";
    private static final String USER_FIRST_NAME = "Test";
    private static final String USER_LAST_NAME = "User";
    private static final String USER_PASSWORD = "asd123";

    @Autowired
    private WebApplicationContext context;

    @Autowired
    private AuthenticatedUserProvider userTestDataFactory;

    @Autowired
    private SecurityClient securityClient;

    @LocalServerPort
    int randomServerPort;

    private MockMvc mockMvc;
    private String jwtToken;

    @BeforeClass
    public void setUp() {
        mockMvc = MockMvcBuilders.webAppContextSetup(context)
                .apply(SecurityMockMvcConfigurers.springSecurity())
                .build();
    }

    @BeforeClass(dependsOnMethods = "setUp")
    public void setAuthentication() throws Exception {
        //Create the admin user
        userTestDataFactory.createUser(USER_NAME, USER_UNIQUE_ID, USER_FIRST_NAME, USER_LAST_NAME, USER_PASSWORD);

        AuthRequest request = new AuthRequest();
        request.setUsername(USER_NAME);
        request.setPassword(USER_PASSWORD);
    }

    @Test
    public void getJwt() throws UnprocessableEntityException {
        AuthRequest request = new AuthRequest();
        request.setUsername(USER_NAME);
        request.setPassword(USER_PASSWORD);

        Assert.assertTrue(securityClient.getJwt(request).length() > 20);
    }
}
