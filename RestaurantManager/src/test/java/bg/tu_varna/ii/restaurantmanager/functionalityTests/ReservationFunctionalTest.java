package bg.tu_varna.ii.restaurantmanager.functionalityTests;

import org.junit.jupiter.api.Test;
import bg.tu_varna.ii.restaurantmanager.model.entity.functionality.Role;
import bg.tu_varna.ii.restaurantmanager.support.ApiTestBase;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

class ReservationFunctionalTest extends ApiTestBase {

    @Test
    void guestReservesAndManagerSeatsThem() throws Exception {
        var manager = as("res_manager", Role.MANAGER);
        long tableId = idOf(json(post("/restaurant/tables"), "{'tableNumber':2,'capacity':4}").with(manager));
        LocalDateTime start = LocalDateTime.now().plusDays(1).truncatedTo(ChronoUnit.SECONDS);
        String body = "{'tableId':" + tableId + ",'customerName':'Maria','phoneNumber':'0888000000'," + "'guestCount':2,'startTime':'" + start + "','endTime':'" + start.plusHours(2) + "'}";

        // no login is needed to make a reservation
        long id = idOf(json(post("/restaurant/reservations"), body));

        // the same table and time cannot be booked twice
        mockMvc.perform(json(post("/restaurant/reservations"), body)).andExpect(status().isBadRequest());

        for (String next : new String[]{"CONFIRMED", "SEATED"}) {
            mockMvc.perform(put("/restaurant/reservations/{id}/status", id).param("status", next).with(manager)).andExpect(status().isOk());
        }

        mockMvc.perform(get("/restaurant/tables/{id}", tableId).with(manager)).andExpect(jsonPath("$.status").value("OCCUPIED"));
    }
}
