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

@SpringBootTest
@AutoConfigureMockMvc
class ReportsTests {

    @Autowired private MockMvc mockMvc;
    @Autowired private UserAccountRepository users;
    @Autowired private PasswordEncoder encoder;

    private String adminToken;

    @BeforeEach
    void setUp() throws Exception {
        adminToken = TestSupport.tokenFor(mockMvc, users, encoder, "report-admin", "ADMIN");
    }

    @Test
    void usageReportTotalsKilometresAndFuelPerVehicle() throws Exception {
        Integer driverId = TestSupport.create(mockMvc, adminToken, "/api/drivers",
                "{\"name\":\"Report Driver\",\"phoneNo\":\"0210000000\",\"employmentStatus\":\"FULL_TIME\"}", "$.data.driverId");
        Integer vehicleId = TestSupport.create(mockMvc, adminToken, "/api/vehicles",
                "{\"regNo\":\"CA RPT-1\",\"capacity\":15,\"type\":\"Minibus\",\"status\":\"ACTIVE\",\"driverId\":" + driverId + "}",
                "$.data.vehicleId");

        TestSupport.create(mockMvc, adminToken, "/api/vehicle-log-entries",
                "{\"date\":\"2026-11-03\",\"time\":\"08:00:00\",\"fromArea\":\"Goodwood\",\"toArea\":\"Lavis\",\"openingKm\":1000,\"closingKm\":1050,\"totalBusinessKm\":40,\"totalPersonalKm\":5,\"vehicleId\":" + vehicleId + "}",
                "$.data.logEntryId");
        TestSupport.create(mockMvc, adminToken, "/api/vehicle-log-entries",
                "{\"date\":\"2026-11-04\",\"time\":\"08:00:00\",\"fromArea\":\"Goodwood\",\"toArea\":\"Lavis\",\"openingKm\":1050,\"closingKm\":1100,\"totalBusinessKm\":30,\"totalPersonalKm\":10,\"vehicleId\":" + vehicleId + "}",
                "$.data.logEntryId");
        TestSupport.create(mockMvc, adminToken, "/api/fuel-expenses",
                "{\"date\":\"2026-11-04\",\"cost\":500.00,\"litres\":25.00,\"vehicleId\":" + vehicleId + "}",
                "$.data.expenseId");
        // outside the reporting window: must not be counted
        TestSupport.create(mockMvc, adminToken, "/api/vehicle-log-entries",
                "{\"date\":\"2026-12-05\",\"time\":\"08:00:00\",\"fromArea\":\"Goodwood\",\"toArea\":\"Lavis\",\"openingKm\":1100,\"closingKm\":1200,\"totalBusinessKm\":90,\"totalPersonalKm\":0,\"vehicleId\":" + vehicleId + "}",
                "$.data.logEntryId");

        mockMvc.perform(get("/api/reports/usage")
                        .param("groupBy", "VEHICLE")
                        .param("from", "2026-11-01")
                        .param("to", "2026-11-30")
                        .param("vehicleId", String.valueOf(vehicleId))
                        .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.length()").value(1))
                .andExpect(jsonPath("$.data[0].group").value("CA RPT-1"))
                .andExpect(jsonPath("$.data[0].businessKm").value(70.0))
                .andExpect(jsonPath("$.data[0].personalKm").value(15.0))
                .andExpect(jsonPath("$.data[0].totalKm").value(85.0))
                .andExpect(jsonPath("$.data[0].fuelCost").value(500.0))
                .andExpect(jsonPath("$.data[0].litres").value(25.0))
                .andExpect(jsonPath("$.data[0].logEntries").value(2));
    }

    @Test
    void invalidGroupByReturns400() throws Exception {
        mockMvc.perform(get("/api/reports/usage").param("groupBy", "BANANA")
                        .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isBadRequest());
    }

    @Test
    void driversCannotReadReports() throws Exception {
        String driverToken = TestSupport.tokenFor(mockMvc, users, encoder, "report-driver", "DRIVER");
        mockMvc.perform(get("/api/reports/usage").header("Authorization", "Bearer " + driverToken))
                .andExpect(status().isForbidden());
    }
}
