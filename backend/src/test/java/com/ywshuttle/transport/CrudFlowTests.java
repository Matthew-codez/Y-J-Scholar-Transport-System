package com.ywshuttle.transport;

import com.jayway.jsonpath.JsonPath;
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
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class CrudFlowTests {

    @Autowired private MockMvc mockMvc;
    @Autowired private UserAccountRepository users;
    @Autowired private PasswordEncoder encoder;

    private String token;

    @BeforeEach
    void setUp() throws Exception {
        token = TestSupport.tokenFor(mockMvc, users, encoder, "crud-admin", "ADMIN");
    }

    @Test
    void invalidBodyReturns400WithFieldMessage() throws Exception {
        mockMvc.perform(post("/api/drivers")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.success").value(false))
                .andExpect(jsonPath("$.message").value(org.hamcrest.Matchers.containsString("name")));
    }

    @Test
    void unknownRelatedRecordReturns404() throws Exception {
        mockMvc.perform(post("/api/vehicles")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"regNo\":\"CA 111-111\",\"capacity\":15,\"type\":\"Minibus\",\"status\":\"ACTIVE\",\"driverId\":999999}"))
                .andExpect(status().isNotFound());
    }

    @Test
    void vehicleKeepsItsDriverAndCanBeDeleted() throws Exception {
        Integer driverId = TestSupport.create(mockMvc, token, "/api/drivers",
                "{\"name\":\"Crud Driver\",\"phoneNo\":\"0211111111\",\"employmentStatus\":\"FULL_TIME\"}", "$.data.driverId");
        Integer vehicleId = TestSupport.create(mockMvc, token, "/api/vehicles",
                "{\"regNo\":\"CA 222-222\",\"capacity\":15,\"type\":\"Minibus\",\"status\":\"ACTIVE\",\"driverId\":" + driverId + "}", "$.data.vehicleId");

        String fetched = mockMvc.perform(get("/api/vehicles/" + vehicleId).header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
        assertThat((Integer) JsonPath.read(fetched, "$.data.driverId")).isEqualTo(driverId);

        mockMvc.perform(delete("/api/vehicles/" + vehicleId).header("Authorization", "Bearer " + token))
                .andExpect(status().isOk());
        mockMvc.perform(get("/api/vehicles/" + vehicleId).header("Authorization", "Bearer " + token))
                .andExpect(status().isNotFound());
    }
}
