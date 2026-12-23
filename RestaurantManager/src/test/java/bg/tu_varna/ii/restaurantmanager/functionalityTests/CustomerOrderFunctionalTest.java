package bg.tu_varna.ii.restaurantmanager.functionalityTests;

import bg.tu_varna.ii.restaurantmanager.support.TestBase;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpSession;
import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

public class CustomerOrderFunctionalTest extends TestBase {

    @Test
    void customerOrdersThroughTheSiteAndPays() throws Exception {
        startShift();
        long dishId = createDish("Pizza", 10);
        long tableId = createTable(11);
        MockHttpSession session = new MockHttpSession();
        String table = String.valueOf(tableId);

        mockMvc.perform(get("/tables-selection").session(session)).andExpect(status().isOk());
        mockMvc.perform(get("/menu").param("tableId", table).session(session)).andExpect(status().isOk());
        mockMvc.perform(post("/cart/add").param("tableId", table).param("dishId", String.valueOf(dishId)).session(session)).andExpect(status().is3xxRedirection());
        mockMvc.perform(get("/cart").param("tableId", table).session(session)).andExpect(status().isOk());
        mockMvc.perform(post("/cart/submit").param("tableId", table).session(session)).andExpect(status().is3xxRedirection());

        Long orderId = (Long) session.getAttribute("customerOrderId");
        assertNotNull(orderId);
        String order = String.valueOf(orderId);
        mockMvc.perform(get("/order-success").param("orderId", order).session(session)).andExpect(status().isOk());

        serve(firstItemId(orderId));

        mockMvc.perform(get("/payment").param("orderId", order).session(session)).andExpect(status().isOk());
        mockMvc.perform(post("/payment/submit").param("orderId", order).param("method", "CASH").session(session)).andExpect(redirectedUrl("/payment-success?orderId=" + order));

        mockMvc.perform(get("/restaurant/orders/{id}", orderId).with(admin())).andExpect(jsonPath("$.status").value("COMPLETED"));
    }
}
