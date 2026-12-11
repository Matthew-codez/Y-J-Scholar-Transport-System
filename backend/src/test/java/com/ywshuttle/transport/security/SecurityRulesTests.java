package com.ywshuttle.transport.security;

import com.jayway.jsonpath.JsonPath;
import com.ywshuttle.transport.domain.UserAccount;
import com.ywshuttle.transport.repository.UserAccountRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.web.servlet.MockMvc;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class SecurityRulesTests {

    private static final String PASSWORD = "Passw0rd!test";

    @Autowired private MockMvc mockMvc;
    @Autowired private UserAccountRepository users;
    @Autowired private PasswordEncoder encoder;

    @Test
    void protectedEndpointWithoutTokenReturns401() throws Exception {
        mockMvc.perform(get("/api/vehicles")).andExpect(status().isUnauthorized());
    }

    @Test
    void garbageTokenReturns401NotServerError() throws Exception {
        mockMvc.perform(get("/api/vehicles").header("Authorization", "Bearer not.a.token"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void registeringWithAdminRoleDoesNotGrantAdmin() throws Exception {
        String body = """
                {"username":"sneaky","email":"sneaky@example.com","password":"%s","role":"ADMIN"}
                """.formatted(PASSWORD);
        mockMvc.perform(post("/api/auth/register").contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isCreated());

        assertThat(users.findByUsername("sneaky").orElseThrow().getRole()).isEqualTo("USER");

        String token = login("sneaky");
        mockMvc.perform(get("/api/vehicles").header("Authorization", "Bearer " + token))
                .andExpect(status().isForbidden());
    }

    @Test
    void wrongPasswordReturns401() throws Exception {
        createUser("wrongpw", "DRIVER");
        String body = """
                {"username":"wrongpw","password":"definitely-wrong"}
                """;
        mockMvc.perform(post("/api/auth/login").contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void adminCanReadVehicles() throws Exception {
        createUser("boss", "ADMIN");
        mockMvc.perform(get("/api/vehicles").header("Authorization", "Bearer " + login("boss")))
                .andExpect(status().isOk());
    }

    @Test
    void driverCanReadVehiclesButNotDeleteThem() throws Exception {
        createUser("dave", "DRIVER");
        String token = login("dave");

        mockMvc.perform(get("/api/vehicles").header("Authorization", "Bearer " + token))
                .andExpect(status().isOk());
        mockMvc.perform(delete("/api/vehicles/1").header("Authorization", "Bearer " + token))
                .andExpect(status().isForbidden());
    }

    @Test
    void driverCannotUseUserManagement() throws Exception {
        createUser("dora", "DRIVER");
        mockMvc.perform(get("/api/users").header("Authorization", "Bearer " + login("dora")))
                .andExpect(status().isForbidden());
    }

    @Test
    void adminCanPromoteUserToDriver() throws Exception {
        createUser("chief", "ADMIN");
        Long userId = createUser("newhire", "USER").getUserId();

        mockMvc.perform(put("/api/users/" + userId + "/role")
                        .header("Authorization", "Bearer " + login("chief"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"role\":\"DRIVER\"}"))
                .andExpect(status().isOk());

        assertThat(users.findById(userId).orElseThrow().getRole()).isEqualTo("DRIVER");
    }

    @Test
    void h2ConsoleIsNotExposedByDefault() throws Exception {
        mockMvc.perform(get("/h2-console/")).andExpect(status().isUnauthorized());
    }

    private UserAccount createUser(String username, String role) {
        return users.save(new UserAccount(username, username + "@example.com", encoder.encode(PASSWORD), role));
    }

    private String login(String username) throws Exception {
        String body = """
                {"username":"%s","password":"%s"}
                """.formatted(username, PASSWORD);
        String response = mockMvc.perform(post("/api/auth/login").contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
        return JsonPath.read(response, "$.data");
    }
}
