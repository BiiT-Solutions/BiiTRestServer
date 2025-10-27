package com.biit.server.security.test;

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

import com.biit.server.RestServer;
import com.biit.server.security.AuthenticatedUser;
import com.biit.server.security.AuthenticatedUserProvider;
import com.biit.server.security.CreateUserRequest;
import com.biit.server.security.model.IAuthenticatedUser;
import com.biit.server.security.model.AuthRequest;
import com.biit.server.token.TemporalToken;
import com.biit.server.token.TemporalTokenProvider;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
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
import java.util.UUID;

import static org.springframework.boot.test.context.SpringBootTest.WebEnvironment.RANDOM_PORT;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.httpBasic;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;

@SpringBootTest(webEnvironment = RANDOM_PORT, classes = RestServer.class)
@ExtendWith(MockitoExtension.class)
@Test(groups = "authApi")
public class AuthApiTests extends AbstractTestNGSpringContextTests {
    private static final String USER_NAME = "user";
    private static final String USER_UNIQUE_ID = UUID.randomUUID().toString();
    private static final String USER_FIRST_NAME = "Test";
    private static final String USER_LAST_NAME = "User";
    private static final String USER_PASSWORD = "password";
    private static final String USER_NEW_FIRST_NAME = "New Test";
    private static final String USER_NEW_LAST_NAME = "New User";

    private static final String BASIC_AUTH_USER_NAME = "admin";
    private static final String BASIC_AUTH_PASSWORD = "my-password";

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
    private TemporalTokenProvider temporalTokenProvider;

    @Value("${bcrypt.salt:}")
    private String bcryptSalt;

    private String jwt;

    private IAuthenticatedUser user;

    private TemporalToken temporalToken;

    private <T> String toJson(T object) throws JsonProcessingException {
        return objectMapper.writeValueAsString(object);
    }

    private <T> T fromJson(String payload, Class<T> clazz) throws IOException {
        return objectMapper.readValue(payload, clazz);
    }

    @BeforeClass
    public void clearDatabase() {
        userTestDataFactory.clear();
        temporalTokenProvider.reset();
    }

    @BeforeClass(dependsOnMethods = "clearDatabase")
    public void setUp() {
        mockMvc = MockMvcBuilders.webAppContextSetup(context)
                .apply(SecurityMockMvcConfigurers.springSecurity())
                .build();

        user = userTestDataFactory.createUser(USER_NAME, USER_UNIQUE_ID, USER_FIRST_NAME, USER_LAST_NAME, USER_PASSWORD);
    }

    @Test
    public void testAuthenticationToken() {
        authenticationManager
                .authenticate(new UsernamePasswordAuthenticationToken(USER_NAME, bcryptSalt + USER_PASSWORD));
    }

    @Test
    public void testLoginSuccess() throws Exception {
        AuthRequest request = new AuthRequest();
        request.setUsername(USER_NAME);
        request.setPassword(USER_PASSWORD);

        MvcResult createResult = this.mockMvc
                .perform(post("/auth/public/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(toJson(request)))
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(MockMvcResultMatchers.header().exists(HttpHeaders.AUTHORIZATION))
                .andReturn();

        AuthenticatedUser authUserView = fromJson(createResult.getResponse().getContentAsString(), AuthenticatedUser.class);
        Assert.assertEquals(authUserView.getUID(), USER_UNIQUE_ID);
    }

    @Test
    public void testLoginFail() throws Exception {
        AuthRequest request = new AuthRequest();
        request.setUsername(String.format("%s_%d", USER_NAME, System.currentTimeMillis()));
        request.setPassword(USER_PASSWORD);

        this.mockMvc
                .perform(post("/auth/public/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(toJson(request)))
                .andExpect(MockMvcResultMatchers.status().isUnauthorized())
                .andExpect(MockMvcResultMatchers.header().doesNotExist(HttpHeaders.AUTHORIZATION))
                .andReturn();
    }


    @Test
    public void testJwt() throws Exception {
        AuthRequest request = new AuthRequest();
        request.setUsername(USER_NAME);
        request.setPassword(USER_PASSWORD);

        MvcResult createResult = this.mockMvc
                .perform(post("/auth/public/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(toJson(request)))
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(MockMvcResultMatchers.header().exists(HttpHeaders.AUTHORIZATION))
                .andReturn();

        jwt = createResult.getResponse().getHeader(HttpHeaders.AUTHORIZATION);
        Assert.assertNotNull(jwt);

        //Check without header returns 401.
        this.mockMvc
                .perform(get("/dummy/test"))
                .andExpect(MockMvcResultMatchers.status().isUnauthorized())
                .andReturn();

        //With JWT header, must return 200.
        MvcResult jwtResult = this.mockMvc
                .perform(get("/dummy/test").contentType(MediaType.APPLICATION_JSON)
                        .header("Authorization", "Bearer " + jwt))
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andReturn();
    }


    @Test
    public void testPasswordAccess() throws Exception {
        //Check without Password returns 401.
        this.mockMvc
                .perform(get("/dummy/basic-auth/test").contentType(MediaType.APPLICATION_JSON))
                .andExpect(MockMvcResultMatchers.status().isUnauthorized())
                .andReturn();

        //With Password must return 200.
        this.mockMvc
                .perform(get("/dummy/basic-auth/test").contentType(MediaType.APPLICATION_JSON)
                        .with(httpBasic(BASIC_AUTH_USER_NAME, BASIC_AUTH_PASSWORD))
                )
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andReturn();

        //Incorrect User must return 401.
        this.mockMvc
                .perform(get("/dummy/basic-auth/test").contentType(MediaType.APPLICATION_JSON)
                        .with(httpBasic(USER_NAME, BASIC_AUTH_PASSWORD))
                )
                .andExpect(MockMvcResultMatchers.status().isUnauthorized())
                .andReturn();

        //Incorrect Password must return 401.
        this.mockMvc
                .perform(get("/dummy/basic-auth/test").contentType(MediaType.APPLICATION_JSON)
                        .with(httpBasic(BASIC_AUTH_USER_NAME, BASIC_AUTH_PASSWORD + "_wrong"))
                )
                .andExpect(MockMvcResultMatchers.status().isUnauthorized())
                .andReturn();
    }


    @Test(dependsOnMethods = "testJwt")
    public void testRegisterSuccess() throws Exception {
        CreateUserRequest goodRequest = new CreateUserRequest();
        goodRequest.setUsername(String.format(USER_NAME + "_A", System.currentTimeMillis()));
        goodRequest.setFirstname(USER_FIRST_NAME);
        goodRequest.setLastname(USER_LAST_NAME);
        goodRequest.setUniqueId(USER_UNIQUE_ID);
        goodRequest.setPassword(USER_PASSWORD);

        MvcResult createResult = this.mockMvc
                .perform(post("/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .header("Authorization", "Bearer " + jwt)
                        .content(toJson(goodRequest)))
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andReturn();

        final AuthenticatedUser authenticatedUser = fromJson(createResult.getResponse().getContentAsString(), AuthenticatedUser.class);
        Assert.assertNotNull(authenticatedUser.getUID());
        Assert.assertEquals(goodRequest.getFullName(), authenticatedUser.getFullName());
    }

    @Test(dependsOnMethods = "testJwt")
    public void testRegisterFail() throws Exception {
        CreateUserRequest badRequest = new CreateUserRequest();
        badRequest.setUsername("invalid.username");

        // Adding two times same user.
        this.mockMvc
                .perform(post("/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .header("Authorization", "Bearer " + jwt)
                        .content(toJson(badRequest)))
                .andExpect(MockMvcResultMatchers.status().isOk());

        this.mockMvc
                .perform(post("/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .header("Authorization", "Bearer " + jwt)
                        .content(toJson(badRequest)))
                .andExpect(MockMvcResultMatchers.status().isBadRequest());
    }

    @Test
    public void testUserGuardDisabled() throws Exception {
        CreateUserRequest badRequest = new CreateUserRequest();
        badRequest.setUsername("invalid.username");

        // Adding two times same user.
        this.mockMvc
                .perform(post("/auth/public/login/{userguard}", "1111111")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(toJson(badRequest)))
                .andExpect(MockMvcResultMatchers.status().isNotFound()).andReturn();

    }

    @Test(dependsOnMethods = {"testJwt", "testLoginSuccess"})
    public void testUpdateUser() throws Exception {
        CreateUserRequest updateRequest = new CreateUserRequest();
        updateRequest.setUsername(USER_NAME);
        updateRequest.setFirstname(USER_NEW_FIRST_NAME);
        updateRequest.setLastname(USER_NEW_LAST_NAME);
        updateRequest.setPassword(USER_PASSWORD + "wrong");

        MvcResult createResult = this.mockMvc
                .perform(patch("/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .header("Authorization", "Bearer " + jwt)
                        .content(toJson(updateRequest))
                        .with(csrf()))
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andReturn();

        final AuthenticatedUser authenticatedUser = fromJson(createResult.getResponse().getContentAsString(), AuthenticatedUser.class);
        Assert.assertNotNull(authenticatedUser.getUID());
        Assert.assertEquals(updateRequest.getLastname(), authenticatedUser.getLastname());
        Assert.assertEquals(updateRequest.getFirstname(), authenticatedUser.getName());
        Assert.assertNotEquals(updateRequest.getPassword(), authenticatedUser.getPassword());
    }


    @Test(dependsOnMethods = {"testUpdateUser"})
    public void testTokenCreate() throws Exception {
        MvcResult createResult = this.mockMvc
                .perform(get("/temporal-tokens/users/" + user.getUID())
                        .contentType(MediaType.APPLICATION_JSON)
                        .header("Authorization", "Bearer " + jwt)
                        .with(csrf()))
                .andExpect(MockMvcResultMatchers.status().isCreated())
                .andReturn();

        temporalToken = fromJson(createResult.getResponse().getContentAsString(), TemporalToken.class);
        Assert.assertNotNull(temporalToken);
        Assert.assertEquals(temporalToken.getUserUUID(), user.getUID());
    }


    @Test(dependsOnMethods = {"testTokenCreate"})
    public void testTokenAccess() throws Exception {
        MvcResult createResult = this.mockMvc
                .perform(get("/auth/public/login/tokens/" + temporalToken.getContent())
                        .contentType(MediaType.APPLICATION_JSON)
                        .with(csrf()))
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andReturn();

        final String jwt = createResult.getResponse().getHeader(HttpHeaders.AUTHORIZATION);
        Assert.assertNotNull(jwt);

        final AuthenticatedUser authenticatedUser = fromJson(createResult.getResponse().getContentAsString(), AuthenticatedUser.class);
        Assert.assertNotNull(authenticatedUser);
        Assert.assertEquals(authenticatedUser.getUID(), user.getUID());
    }

    @Test(dependsOnMethods = {"testTokenAccess"})
    public void testReusedTokenForbidden() throws Exception {
        this.mockMvc
                .perform(get("/auth/public/login/tokens/" + temporalToken.getContent())
                        .contentType(MediaType.APPLICATION_JSON)
                        .with(csrf()))
                .andExpect(MockMvcResultMatchers.status().isUnauthorized())
                .andReturn();
    }


    @Test(dependsOnMethods = {"testTokenCreate"})
    public void testTokenWrongAccess() throws Exception {
        this.mockMvc
                .perform(get("/auth/public/login/tokens/aaaaa")
                        .contentType(MediaType.APPLICATION_JSON)
                        .with(csrf()))
                .andExpect(MockMvcResultMatchers.status().isUnauthorized())
                .andReturn();
    }
}
