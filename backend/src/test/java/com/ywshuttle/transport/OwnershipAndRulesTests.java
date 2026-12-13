package com.ywshuttle.transport;

import com.ywshuttle.transport.repository.UserAccountRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.containsString;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class OwnershipAndRulesTests {

    @Autowired private MockMvc mockMvc;
    @Autowired private UserAccountRepository users;
    @Autowired private PasswordEncoder encoder;

    private String adminToken;

    @BeforeEach
    void setUp() throws Exception {
        adminToken = TestSupport.tokenFor(mockMvc, users, encoder, "rules-admin", "ADMIN");
    }

    private static String logEntryJson(Integer vehicleId, int opening, int closing, int business, int personal) {
        return """
                {"date":"2026-11-01","time":"08:00:00","fromArea":"Goodwood","toArea":"Lavis","openingKm":%d,"closingKm":%d,
                 "totalBusinessKm":%d,"totalPersonalKm":%d,"vehicleId":%d}
                """.formatted(opening, closing, business, personal, vehicleId);
    }

    private Integer newDriver(String name) throws Exception {
        return TestSupport.create(mockMvc, adminToken, "/api/drivers",
                "{\"name\":\"" + name + "\",\"phoneNo\":\"0210000000\",\"employmentStatus\":\"FULL_TIME\"}", "$.data.driverId");
    }

    private Integer newVehicle(String reg, Integer driverId) throws Exception {
        return TestSupport.create(mockMvc, adminToken, "/api/vehicles",
                "{\"regNo\":\"" + reg + "\",\"capacity\":15,\"type\":\"Minibus\",\"status\":\"ACTIVE\",\"driverId\":" + driverId + "}",
                "$.data.vehicleId");
    }

    @Test
    void closingKmBelowOpeningKmIsRejected() throws Exception {
        Integer vehicleId = newVehicle("CA VAL-1", newDriver("Validation Driver"));
        mockMvc.perform(post("/api/vehicle-log-entries")
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(logEntryJson(vehicleId, 2000, 1900, 0, 0)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value(containsString("closingKm")));
    }

    @Test
    void businessPlusPersonalKmCannotExceedDistance() throws Exception {
        Integer vehicleId = newVehicle("CA VAL-2", newDriver("Validation Driver 2"));
        mockMvc.perform(post("/api/vehicle-log-entries")
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(logEntryJson(vehicleId, 1000, 1050, 45, 20)))
                .andExpect(status().isBadRequest());
    }

    @Test
    void duplicateRegistrationNumberReturns409() throws Exception {
        Integer driverId = newDriver("Dup Driver");
        newVehicle("CA DUP-1", driverId);
        mockMvc.perform(post("/api/vehicles")
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"regNo\":\"CA DUP-1\",\"capacity\":10,\"type\":\"Sedan\",\"status\":\"ACTIVE\",\"driverId\":" + driverId + "}"))
                .andExpect(status().isConflict());
    }

    @Test
    void driverSeesAndChangesOnlyTheirOwnLogEntries() throws Exception {
        Integer driver1 = newDriver("Own Driver One");
        Integer driver2 = newDriver("Own Driver Two");
        Integer vehicle1 = newVehicle("CA OWN-1", driver1);
        Integer vehicle2 = newVehicle("CA OWN-2", driver2);
        Integer entry1 = TestSupport.create(mockMvc, adminToken, "/api/vehicle-log-entries",
                logEntryJson(vehicle1, 1000, 1050, 40, 5), "$.data.logEntryId");
        Integer entry2 = TestSupport.create(mockMvc, adminToken, "/api/vehicle-log-entries",
                logEntryJson(vehicle2, 3000, 3080, 70, 5), "$.data.logEntryId");

        String driverToken = TestSupport.tokenFor(mockMvc, users, encoder, "own-driver", "DRIVER");
        Long userId = users.findByUsername("own-driver").orElseThrow().getUserId();
        mockMvc.perform(put("/api/users/" + userId + "/driver")
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"driverId\":" + driver1 + "}"))
                .andExpect(status().isOk());

        // list: sees own entry, not the other driver's
        mockMvc.perform(get("/api/vehicle-log-entries").header("Authorization", "Bearer " + driverToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data[?(@.logEntryId==" + entry1 + ")]").isNotEmpty())
                .andExpect(jsonPath("$.data[?(@.logEntryId==" + entry2 + ")]").isEmpty());

        // direct access to someone else's entry looks like it does not exist
        mockMvc.perform(get("/api/vehicle-log-entries/" + entry2).header("Authorization", "Bearer " + driverToken))
                .andExpect(status().isNotFound());

        // cannot log against another driver's vehicle, can log against their own
        mockMvc.perform(post("/api/vehicle-log-entries")
                        .header("Authorization", "Bearer " + driverToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(logEntryJson(vehicle2, 3080, 3100, 15, 0)))
                .andExpect(status().isForbidden());
        mockMvc.perform(post("/api/vehicle-log-entries")
                        .header("Authorization", "Bearer " + driverToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(logEntryJson(vehicle1, 1050, 1070, 15, 0)))
                .andExpect(status().isCreated());
    }

    @Test
    void driverAccountWithoutLinkedDriverSeesNothing() throws Exception {
        newVehicle("CA UNL-1", newDriver("Unlinked Test Driver"));
        String token = TestSupport.tokenFor(mockMvc, users, encoder, "unlinked-driver", "DRIVER");
        mockMvc.perform(get("/api/vehicles").header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data").isEmpty());
    }
}
