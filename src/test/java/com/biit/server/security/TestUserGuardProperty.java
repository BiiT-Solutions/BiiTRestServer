package com.biit.server.security;

import com.biit.server.security.providers.UserGuardProvider;
import com.biit.server.security.rest.dto.AuthRequest;
import com.biit.server.security.userguard.UserGuardCode;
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
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.testng.AbstractTestNGSpringContextTests;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.result.MockMvcResultMatchers;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;
import org.testng.Assert;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

import java.io.IOException;

import static org.springframework.boot.test.context.SpringBootTest.WebEnvironment.RANDOM_PORT;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;

@SpringBootTest(webEnvironment = RANDOM_PORT)
@ExtendWith(MockitoExtension.class)
@TestPropertySource(locations = "classpath:userguard.properties")
@Test(groups = "userGuardProperty")
public class TestUserGuardProperty extends AbstractTestNGSpringContextTests {
    private final static String USER_NAME = "user";
    private final static String USER_FULL_NAME = "Test User";
    private final static String USER_PASSWORD = "password";

    @Autowired
    private WebApplicationContext context;
    private MockMvc mockMvc;


    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private AuthenticatedUserProvider userTestDataFactory;

    @Autowired
    private AuthenticationManager authenticationManager;

    @Autowired
    private PasswordEncoder encoder;

    @Autowired
    private UserGuardProvider userGuardProvider;

    private String password;

    @BeforeClass
    public void setUp() {
        mockMvc = MockMvcBuilders.webAppContextSetup(context)
                .apply(SecurityMockMvcConfigurers.springSecurity())
                .build();

        password = encoder.encode(USER_PASSWORD);
    }

    @BeforeMethod
    public void clearDatabase() {
        userTestDataFactory.clear();
    }


    private <T> String toJson(T object) throws JsonProcessingException {
        return objectMapper.writeValueAsString(object);
    }

    private <T> T fromJson(String payload, Class<T> clazz) throws IOException {
        return objectMapper.readValue(payload, clazz);
    }

    @Test
    public void testUserGuardEnabled() throws Exception {
        IAuthenticatedUser authenticatedUser = userTestDataFactory.createUser(USER_NAME, USER_FULL_NAME, password);

        AuthRequest request = new AuthRequest();
        request.setUsername(authenticatedUser.getUsername());
        request.setPassword(USER_PASSWORD);


        // Adding two times same user.
        this.mockMvc
                .perform(post("/api/public/login/2fa/{userguard}", "1111111")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(toJson(request)))
                .andExpect(MockMvcResultMatchers.status().isUnauthorized()).andReturn();

    }

    @Test
    public void testJwt() throws Exception {
        //Login as user
        IAuthenticatedUser authenticatedUser = userTestDataFactory.createUser(USER_NAME, USER_FULL_NAME, password);

        AuthRequest request = new AuthRequest();
        request.setUsername(authenticatedUser.getUsername());
        request.setPassword(USER_PASSWORD);


        //Login user.
        this.mockMvc
                .perform(post("/api/public/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(toJson(request)))
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(MockMvcResultMatchers.header().doesNotExist(HttpHeaders.AUTHORIZATION))
                .andReturn();

        //Get userguard from manager as we do not receive sms on testing
        UserGuardCode guardCode = userGuardProvider.getGuardCodeByUser(authenticatedUser);
        Assert.assertNotNull(guardCode);

        //Set UserGuard
        MvcResult createResult = this.mockMvc
                .perform(post("/api/public/login/2fa/{userguard}", guardCode.getCode())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(toJson(request)))
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(MockMvcResultMatchers.header().exists(HttpHeaders.AUTHORIZATION))
                .andReturn();

        String headerValue = createResult.getResponse().getHeader(HttpHeaders.AUTHORIZATION);
        Assert.assertNotNull(headerValue);

        //Check without header returns 401.
        this.mockMvc
                .perform(get("/dummy/test"))
                .andExpect(MockMvcResultMatchers.status().isUnauthorized())
                .andReturn();

        //With JWT header, must return 200.
        MvcResult jwtResult = this.mockMvc
                .perform(get("/dummy/test").contentType(MediaType.APPLICATION_JSON)
                        .header("Authorization", "Bearer " + headerValue))
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andReturn();
    }

}
