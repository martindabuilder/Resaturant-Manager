package bg.tu_varna.ii.restaurantmanager.functionalityTests;

import bg.tu_varna.ii.restaurantmanager.support.TestBase;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpSession;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

public class ReservationAccessFunctionalTest extends TestBase {

    @Test
    void seatedGuestOrdersWithTheirReservation() throws Exception {
        startShift();
        long dishId = createDish("Pasta", 10);
        long tableId = createTable(12);
        LocalDateTime start = LocalDateTime.now().minusMinutes(5).truncatedTo(ChronoUnit.SECONDS);
        long reservationId = idOf(json(post("/restaurant/reservations"), "{'tableId':" + tableId + ",'customerName':'Peter','phoneNumber':'0888111222','guestCount':2,'startTime':'" + start + "','endTime':'" + start.plusHours(2) + "'}"));

        for (String next : new String[]{"CONFIRMED", "SEATED"}) {
            mockMvc.perform(put("/restaurant/reservations/{id}/status", reservationId).param("status", next).with(admin())).andExpect(status().isOk());
        }

        MockHttpSession session = new MockHttpSession();
        String table = String.valueOf(tableId);
        mockMvc.perform(post("/reservation-access/verify").param("customerName", "Peter").param("phoneNumber", "0888111222").session(session)).andExpect(redirectedUrl("/menu?tableId=" + table));
        mockMvc.perform(get("/menu").param("tableId", table).session(session)).andExpect(status().isOk());
        mockMvc.perform(post("/cart/add").param("tableId", table).param("dishId", String.valueOf(dishId)).session(session)).andExpect(status().is3xxRedirection());
        mockMvc.perform(post("/cart/submit").param("tableId", table).session(session)).andExpect(status().is3xxRedirection());

        assertNotNull(session.getAttribute("customerOrderId"));
    }
}

