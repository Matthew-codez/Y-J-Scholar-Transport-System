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

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/** Tests for the quick "from area to area" trip logging the business asked for. */
@SpringBootTest
@AutoConfigureMockMvc
class TripLoggingTests {

    @Autowired private MockMvc mockMvc;
    @Autowired private UserAccountRepository users;
    @Autowired private PasswordEncoder encoder;

    private String adminToken;

    @BeforeEach
    void setUp() throws Exception {
        adminToken = TestSupport.tokenFor(mockMvc, users, encoder, "trip-admin", "ADMIN");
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

    /** Creates a DRIVER login and links it to the given driver record. */
    private String linkedDriverToken(String username, Integer driverId) throws Exception {
        String token = TestSupport.tokenFor(mockMvc, users, encoder, username, "DRIVER");
        Long userId = users.findByUsername(username).orElseThrow().getUserId();
        mockMvc.perform(put("/api/users/" + userId + "/driver")
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"driverId\":" + driverId + "}"))
                .andExpect(status().isOk());
        return token;
    }

    private static String quickTrip(Integer vehicleId, String extra) {
        return "{\"fromArea\":\"Goodwood\",\"toArea\":\"Lavis\",\"totalBusinessKm\":32.5,\"vehicleId\":" + vehicleId + extra + "}";
    }

    @Test
    void driverLogsATripWithOnlyAreasAndBusinessKm() throws Exception {
        Integer driver = newDriver("Quick Trip Driver");
        Integer vehicle = newVehicle("CA QTR-1", driver);
        String token = linkedDriverToken("quick-trip-driver", driver);

        mockMvc.perform(post("/api/vehicle-log-entries")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(quickTrip(vehicle, "")))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.data.driverId").value(driver))
                .andExpect(jsonPath("$.data.fromArea").value("Goodwood"))
                .andExpect(jsonPath("$.data.toArea").value("Lavis"))
                .andExpect(jsonPath("$.data.totalKm").value(32.5))
                .andExpect(jsonPath("$.data.date").isNotEmpty());
    }

    @Test
    void tripWithoutAFromAreaIsRejected() throws Exception {
        Integer vehicle = newVehicle("CA QTR-2", newDriver("Missing Area Driver"));
        mockMvc.perform(post("/api/vehicle-log-entries")
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"toArea\":\"Lavis\",\"totalBusinessKm\":10,\"vehicleId\":" + vehicle + "}"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void openingKmWithoutClosingKmIsRejected() throws Exception {
        Integer vehicle = newVehicle("CA QTR-3", newDriver("Half Odometer Driver"));
        mockMvc.perform(post("/api/vehicle-log-entries")
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(quickTrip(vehicle, ",\"openingKm\":1000")))
                .andExpect(status().isBadRequest());
    }

    @Test
    void adminTripWithoutDriverIdUsesTheVehiclesUsualDriver() throws Exception {
        Integer driver = newDriver("Usual Driver");
        Integer vehicle = newVehicle("CA QTR-4", driver);
        mockMvc.perform(post("/api/vehicle-log-entries")
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(quickTrip(vehicle, "")))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.data.driverId").value(driver));
    }

    @Test
    void adminCanLogATripForAnotherDriverAndOnlyThatDriverSeesIt() throws Exception {
        Integer usualDriver = newDriver("Vehicle Owner Driver");
        Integer otherDriver = newDriver("Borrowing Driver");
        Integer vehicle = newVehicle("CA QTR-5", usualDriver);
        String usualToken = linkedDriverToken("usual-trip-driver", usualDriver);
        String otherToken = linkedDriverToken("other-trip-driver", otherDriver);

        Integer entryId = TestSupport.create(mockMvc, adminToken, "/api/vehicle-log-entries",
                quickTrip(vehicle, ",\"driverId\":" + otherDriver), "$.data.logEntryId");

        mockMvc.perform(get("/api/vehicle-log-entries").header("Authorization", "Bearer " + otherToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data[?(@.logEntryId==" + entryId + ")]").isNotEmpty());
        mockMvc.perform(get("/api/vehicle-log-entries").header("Authorization", "Bearer " + usualToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data[?(@.logEntryId==" + entryId + ")]").isEmpty());
    }

    @Test
    void driverCannotLogATripAsSomeoneElse() throws Exception {
        Integer me = newDriver("Honest Driver");
        Integer someoneElse = newDriver("Other Person");
        Integer vehicle = newVehicle("CA QTR-6", me);
        String token = linkedDriverToken("honest-trip-driver", me);

        mockMvc.perform(post("/api/vehicle-log-entries")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(quickTrip(vehicle, ",\"driverId\":" + someoneElse)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.data.driverId").value(me));
    }
}
