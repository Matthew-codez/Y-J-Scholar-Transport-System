package com.ywshuttle.transport;

import com.jayway.jsonpath.JsonPath;
import com.ywshuttle.transport.domain.UserAccount;
import com.ywshuttle.transport.repository.UserAccountRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.web.servlet.MockMvc;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class ErrorHandlingAndUpdateTests {

    private static final String PASSWORD = "Passw0rd!test";

    @Autowired private MockMvc mockMvc;
    @Autowired private UserAccountRepository users;
    @Autowired private PasswordEncoder encoder;

    private String adminToken;

    @BeforeEach
    void setUp() throws Exception {
        if (users.findByUsername("errtest-admin").isEmpty()) {
            users.save(new UserAccount("errtest-admin", "errtest-admin@example.com", encoder.encode(PASSWORD), "ADMIN"));
        }
        String body = """
                {"username":"errtest-admin","password":"%s"}
                """.formatted(PASSWORD);
        String response = mockMvc.perform(post("/api/auth/login").contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
        adminToken = JsonPath.read(response, "$.data");
    }

    @Test
    void missingRecordReturns404WithApiResponseBody() throws Exception {
        mockMvc.perform(get("/api/vehicles/999999").header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.success").value(false));
    }

    @Test
    void malformedJsonReturns400() throws Exception {
        mockMvc.perform(post("/api/drivers")
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{ this is not json"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void updateActuallyChangesTheRecord() throws Exception {
        String created = mockMvc.perform(post("/api/drivers")
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"Original Name\",\"phoneNo\":\"0210000000\",\"employmentStatus\":\"FULL_TIME\"}"))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        Integer id = JsonPath.read(created, "$.data.driverId");

        mockMvc.perform(put("/api/drivers/" + id)
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"Changed Name\",\"phoneNo\":\"0829999999\",\"employmentStatus\":\"PART_TIME\"}"))
                .andExpect(status().isOk());

        String fetched = mockMvc.perform(get("/api/drivers/" + id).header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
        assertThat((String) JsonPath.read(fetched, "$.data.name")).isEqualTo("Changed Name");
        assertThat((String) JsonPath.read(fetched, "$.data.phoneNo")).isEqualTo("0829999999");
        assertThat((String) JsonPath.read(fetched, "$.data.employmentStatus")).isEqualTo("PART_TIME");
    }
}
