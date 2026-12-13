package com.ywshuttle.transport;

import com.ywshuttle.transport.repository.UserAccountRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/** Two drivers share one vehicle: the report must split the kilometres by who actually drove. */
@SpringBootTest
@AutoConfigureMockMvc
class ReportsByDriverTests {

    @Autowired private MockMvc mockMvc;
    @Autowired private UserAccountRepository users;
    @Autowired private PasswordEncoder encoder;

    private String adminToken;

    @BeforeEach
    void setUp() throws Exception {
        adminToken = TestSupport.tokenFor(mockMvc, users, encoder, "report-driver-admin", "ADMIN");
    }

    private Integer newDriver(String name) throws Exception {
        return TestSupport.create(mockMvc, adminToken, "/api/drivers",
                "{\"name\":\"" + name + "\",\"phoneNo\":\"0210000000\",\"employmentStatus\":\"FULL_TIME\"}", "$.data.driverId");
    }

    private void newTrip(Integer vehicleId, Integer driverId, String date, int km) throws Exception {
        TestSupport.create(mockMvc, adminToken, "/api/vehicle-log-entries",
                "{\"date\":\"" + date + "\",\"fromArea\":\"Goodwood\",\"toArea\":\"Lavis\",\"totalBusinessKm\":" + km
                        + ",\"vehicleId\":" + vehicleId + ",\"driverId\":" + driverId + "}",
                "$.data.logEntryId");
    }

    @Test
    void reportSplitsSharedVehicleKilometresByDriver() throws Exception {
        Integer driverA = newDriver("Fine Driver A");
        Integer driverB = newDriver("Fine Driver B");
        Integer vehicle = TestSupport.create(mockMvc, adminToken, "/api/vehicles",
                "{\"regNo\":\"CA RBD-1\",\"capacity\":15,\"type\":\"Minibus\",\"status\":\"ACTIVE\",\"driverId\":" + driverA + "}",
                "$.data.vehicleId");

        newTrip(vehicle, driverA, "2026-10-05", 30);
        newTrip(vehicle, driverA, "2026-10-06", 10);
        newTrip(vehicle, driverB, "2026-10-07", 25);

        mockMvc.perform(get("/api/reports/usage")
                        .param("groupBy", "DRIVER")
                        .param("from", "2026-10-01").param("to", "2026-10-31")
                        .param("driverId", String.valueOf(driverA))
                        .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.length()").value(1))
                .andExpect(jsonPath("$.data[0].group").value("Fine Driver A"))
                .andExpect(jsonPath("$.data[0].businessKm").value(40.0))
                .andExpect(jsonPath("$.data[0].logEntries").value(2));

        mockMvc.perform(get("/api/reports/usage")
                        .param("groupBy", "DRIVER")
                        .param("from", "2026-10-01").param("to", "2026-10-31")
                        .param("driverId", String.valueOf(driverB))
                        .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.length()").value(1))
                .andExpect(jsonPath("$.data[0].group").value("Fine Driver B"))
                .andExpect(jsonPath("$.data[0].businessKm").value(25.0));
    }
}
