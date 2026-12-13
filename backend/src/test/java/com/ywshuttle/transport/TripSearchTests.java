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
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/** Tests for area suggestions and for filtering trips by driver, date and area. */
@SpringBootTest
@AutoConfigureMockMvc
class TripSearchTests {

    @Autowired private MockMvc mockMvc;
    @Autowired private UserAccountRepository users;
    @Autowired private PasswordEncoder encoder;

    private String adminToken;

    @BeforeEach
    void setUp() throws Exception {
        adminToken = TestSupport.tokenFor(mockMvc, users, encoder, "search-admin", "ADMIN");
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

    private Integer newTrip(Integer vehicleId, Integer driverId, String date, String from, String to) throws Exception {
        return TestSupport.create(mockMvc, adminToken, "/api/vehicle-log-entries",
                "{\"date\":\"" + date + "\",\"fromArea\":\"" + from + "\",\"toArea\":\"" + to + "\",\"totalBusinessKm\":20,"
                        + "\"vehicleId\":" + vehicleId + ",\"driverId\":" + driverId + "}",
                "$.data.logEntryId");
    }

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

    @Test
    void areaSuggestionsMatchWhatWasTypedAndIgnoreCase() throws Exception {
        Integer driver = newDriver("Suggest Driver");
        Integer vehicle = newVehicle("CA SUG-1", driver);
        newTrip(vehicle, driver, "2026-09-01", "Sugarbay Alpha", "Sugarbay Beta");
        newTrip(vehicle, driver, "2026-09-02", "sugarbay alpha", "Sugarbay Gamma");

        mockMvc.perform(get("/api/vehicle-log-entries/areas").param("q", "SUGARBAY A")
                        .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.length()").value(1))
                .andExpect(jsonPath("$.data[0]").value("Sugarbay Alpha"));
    }

    @Test
    void driverOnlyGetsSuggestionsFromTheirOwnTrips() throws Exception {
        Integer driverA = newDriver("Suggest Driver A");
        Integer driverB = newDriver("Suggest Driver B");
        Integer vehicleA = newVehicle("CA SUG-2", driverA);
        Integer vehicleB = newVehicle("CA SUG-3", driverB);
        newTrip(vehicleA, driverA, "2026-09-03", "Mapleton North", "Mapleton East");
        newTrip(vehicleB, driverB, "2026-09-03", "Willowdale South", "Willowdale West");
        String tokenA = linkedDriverToken("suggest-driver-a", driverA);

        mockMvc.perform(get("/api/vehicle-log-entries/areas").param("q", "mapleton")
                        .header("Authorization", "Bearer " + tokenA))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.length()").value(2));
        mockMvc.perform(get("/api/vehicle-log-entries/areas").param("q", "willowdale")
                        .header("Authorization", "Bearer " + tokenA))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data").isEmpty());
    }

    @Test
    void adminCanFilterTripsByDriver() throws Exception {
        Integer driverA = newDriver("Filter Driver A");
        Integer driverB = newDriver("Filter Driver B");
        Integer vehicle = newVehicle("CA FLT-1", driverA);
        Integer tripA = newTrip(vehicle, driverA, "2026-08-10", "Filterville", "Somewhere");
        Integer tripB = newTrip(vehicle, driverB, "2026-08-10", "Filterville", "Elsewhere");

        mockMvc.perform(get("/api/vehicle-log-entries").param("driverId", String.valueOf(driverA))
                        .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data[?(@.logEntryId==" + tripA + ")]").isNotEmpty())
                .andExpect(jsonPath("$.data[?(@.logEntryId==" + tripB + ")]").isEmpty());
    }

    @Test
    void adminCanFilterTripsByDateRange() throws Exception {
        Integer driver = newDriver("Date Driver");
        Integer vehicle = newVehicle("CA DTE-1", driver);
        Integer early = newTrip(vehicle, driver, "2026-01-10", "Dateville", "Early Place");
        Integer late = newTrip(vehicle, driver, "2026-02-10", "Dateville", "Late Place");

        mockMvc.perform(get("/api/vehicle-log-entries")
                        .param("from", "2026-02-01").param("to", "2026-02-28")
                        .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data[?(@.logEntryId==" + late + ")]").isNotEmpty())
                .andExpect(jsonPath("$.data[?(@.logEntryId==" + early + ")]").isEmpty());
    }

    @Test
    void adminCanFilterTripsByAreaName() throws Exception {
        Integer driver = newDriver("Area Driver");
        Integer vehicle = newVehicle("CA ARE-1", driver);
        Integer match = newTrip(vehicle, driver, "2026-07-01", "Quirkton", "Somewhere Else");
        Integer other = newTrip(vehicle, driver, "2026-07-01", "Nowhere", "Nothing");

        mockMvc.perform(get("/api/vehicle-log-entries").param("area", "quirk")
                        .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data[?(@.logEntryId==" + match + ")]").isNotEmpty())
                .andExpect(jsonPath("$.data[?(@.logEntryId==" + other + ")]").isEmpty());
    }

    @Test
    void badDateInFilterReturns400() throws Exception {
        mockMvc.perform(get("/api/vehicle-log-entries").param("from", "not-a-date")
                        .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isBadRequest());
    }
}
