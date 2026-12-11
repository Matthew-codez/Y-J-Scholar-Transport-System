package com.ywshuttle.transport;

import com.jayway.jsonpath.JsonPath;
import com.ywshuttle.transport.domain.UserAccount;
import com.ywshuttle.transport.repository.UserAccountRepository;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/** Small helpers shared by the integration tests. */
final class TestSupport {
    static final String PASSWORD = "Passw0rd!test";

    private TestSupport() {}

    /** Creates the user if missing, logs in, and returns the bearer token. */
    static String tokenFor(MockMvc mockMvc, UserAccountRepository users, PasswordEncoder encoder,
                           String username, String role) throws Exception {
        if (users.findByUsername(username).isEmpty()) {
            users.save(new UserAccount(username, username + "@example.com", encoder.encode(PASSWORD), role));
        }
        String body = """
                {"username":"%s","password":"%s"}
                """.formatted(username, PASSWORD);
        String response = mockMvc.perform(post("/api/auth/login").contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
        return JsonPath.read(response, "$.data");
    }

    /** POSTs JSON, expects 201, and returns the new record's id read from the given JSON path. */
    static Integer create(MockMvc mockMvc, String token, String url, String json, String idPath) throws Exception {
        String response = mockMvc.perform(post(url)
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        return JsonPath.read(response, idPath);
    }
}
