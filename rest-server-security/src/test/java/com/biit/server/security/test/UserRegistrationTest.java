package com.biit.server.security.test;

import com.biit.server.RestServer;
import com.biit.server.security.AuthenticatedUser;
import com.biit.server.security.AuthenticatedUserProvider;
import com.biit.server.security.CreateUserRequest;
import com.biit.server.security.IAuthenticatedUser;
import com.biit.server.security.rest.dto.AuthRequest;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers;
import org.springframework.test.context.testng.AbstractTestNGSpringContextTests;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.result.MockMvcResultMatchers;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;
import org.testng.Assert;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;

import java.io.IOException;

import static org.springframework.boot.test.context.SpringBootTest.WebEnvironment.RANDOM_PORT;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;

@SpringBootTest(webEnvironment = RANDOM_PORT, classes = RestServer.class)
@ExtendWith(MockitoExtension.class)
@Test(groups = "userRegistration")
public class UserRegistrationTest extends AbstractTestNGSpringContextTests {
    private final static String USER_NAME = "user";
    private final static String USER_UNIQUE_ID = "00000000AA";
    private final static String USER_FIRST_NAME = "Test";
    private final static String USER_LAST_NAME = "User";
    private final static String USER_PASSWORD = "password";

    public static final String USER_NAME_2 = "Goku";
    public static final String USER_UNIQUE_ID_2 = "Goku";
    public static final String USER_FIRST_NAME_2 = "Goku";
    public static final String USER_LAST_NAME_2 = "Son";
    public static final String PATIENT_PASSWORD = "asd123";

    @Autowired
    private WebApplicationContext context;
    private MockMvc mockMvc;


    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private AuthenticatedUserProvider userTestDataFactory;

    @Autowired
    private AuthenticationManager authenticationManager;

    private String jwt;

    private <T> String toJson(T object) throws JsonProcessingException {
        return objectMapper.writeValueAsString(object);
    }

    private <T> T fromJson(String payload, Class<T> clazz) throws IOException {
        return objectMapper.readValue(payload, clazz);
    }

    @BeforeClass
    public void setUp() {
        mockMvc = MockMvcBuilders.webAppContextSetup(context)
                .apply(SecurityMockMvcConfigurers.springSecurity())
                .build();
        userTestDataFactory.clear();
    }

    @Test
    public void testRegisterFailed() throws Exception {
        CreateUserRequest request = new CreateUserRequest();
        request.setUniqueId(USER_UNIQUE_ID);
        request.setUsername(USER_NAME);
        request.setName(USER_FIRST_NAME);
        request.setLastname(USER_LAST_NAME);
        request.setPassword(USER_PASSWORD);

        MvcResult createResult = this.mockMvc
                .perform(post("/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(toJson(request)))
                .andExpect(MockMvcResultMatchers.status().isUnauthorized())
                .andReturn();
    }

    @Test(dependsOnMethods = "testRegisterFailed")
    public void testLoginSuccess() throws Exception {
        IAuthenticatedUser authenticatedUser = userTestDataFactory.createUser(USER_NAME, USER_UNIQUE_ID, USER_FIRST_NAME, USER_LAST_NAME, USER_PASSWORD);

        AuthRequest request = new AuthRequest();
        request.setUsername(authenticatedUser.getUsername());
        request.setPassword(USER_PASSWORD);

        MvcResult createResult = this.mockMvc
                .perform(post("/auth/public/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(toJson(request)))
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(MockMvcResultMatchers.header().exists(HttpHeaders.AUTHORIZATION))
                .andReturn();

        AuthenticatedUser authUserView = fromJson(createResult.getResponse().getContentAsString(), AuthenticatedUser.class);
        Assert.assertEquals(authenticatedUser.getUID(), authUserView.getUID());

        jwt = createResult.getResponse().getHeader(HttpHeaders.AUTHORIZATION);
        Assert.assertNotNull(jwt);
    }

    @Test(dependsOnMethods = "testLoginSuccess")
    public void testRegisterSuccess() throws Exception {
        CreateUserRequest request = new CreateUserRequest();
        request.setUniqueId(USER_UNIQUE_ID_2);
        request.setUsername(USER_NAME_2);
        request.setName(USER_FIRST_NAME_2);
        request.setLastname(USER_LAST_NAME_2);
        request.setPassword(USER_PASSWORD);

        MvcResult createResult = this.mockMvc
                .perform(post("/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .header("Authorization", "Bearer " + jwt)
                        .content(toJson(request)))
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andReturn();
    }

    @Test(dependsOnMethods = "testRegisterSuccess")
    public void testLoginSuccessWithNewUser() throws Exception {
        AuthRequest request = new AuthRequest();
        request.setUsername(USER_NAME_2);
        request.setPassword(USER_PASSWORD);

        MvcResult createResult = this.mockMvc
                .perform(post("/auth/public/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(toJson(request)))
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(MockMvcResultMatchers.header().exists(HttpHeaders.AUTHORIZATION))
                .andReturn();

        AuthenticatedUser authUserView = fromJson(createResult.getResponse().getContentAsString(), AuthenticatedUser.class);
        Assert.assertEquals(authUserView.getUsername(), USER_NAME_2);
    }
}
