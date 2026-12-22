package bg.tu_varna.ii.restaurantmanager.functionalityTests;

import org.junit.jupiter.api.Test;
import bg.tu_varna.ii.restaurantmanager.model.entity.functionality.Role;
import bg.tu_varna.ii.restaurantmanager.support.ApiTestBase;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

class OrderToPaymentFunctionalTest extends ApiTestBase {

    @Test
    void orderGoesFromWaiterToChefAndIsPaid() throws Exception {
        var admin = as("flow_admin", Role.ADMIN);
        var waiter = as("flow_waiter", Role.WAITER);
        var chef = as("flow_chef", Role.CHEF);

        long categoryId = idOf(json(post("/restaurant/categories"), "{'name':'Main'}").with(admin));
        long dishId = idOf(json(post("/restaurant/dishes"), "{'name':'Steak','weight':350,'price':12.00,'categoryId':" + categoryId + ",'quantity':5}").with(admin));
        long tableId = idOf(json(post("/restaurant/tables"), "{'tableNumber':1,'capacity':4}").with(admin));

        long orderId = idOf(json(post("/restaurant/orders"), "{'tableId':" + tableId + "}").with(waiter));
        long itemId = idOf(json(post("/restaurant/orders/{id}/items", orderId), "{'dishId':" + dishId + ",'quantity':2}").with(waiter));

        for (String next : new String[]{"ACCEPTED", "PREPARING", "READY"}) {
            mockMvc.perform(patch("/restaurant/orders/items/{id}/status", itemId).param("status", next).with(chef)).andExpect(status().isOk());
        }

        mockMvc.perform(patch("/restaurant/orders/items/{id}/status", itemId).param("status", "SERVED").with(waiter)).andExpect(status().isOk());

        long billId = idOf(post("/restaurant/bills/order/{id}", orderId).with(waiter));
        mockMvc.perform(get("/restaurant/bills/{id}", billId).with(waiter)).andExpect(jsonPath("$.totalAmount").value(24.0));

        long paymentId = idOf(json(post("/restaurant/payments/bill/{id}", billId), "{'method':'CARD'}").with(waiter));
        mockMvc.perform(put("/restaurant/payments/{id}/pay", paymentId).with(waiter)).andExpect(status().isOk()).andExpect(jsonPath("$.status").value("PAID"));

        mockMvc.perform(get("/restaurant/orders/{id}", orderId).with(waiter)).andExpect(jsonPath("$.status").value("COMPLETED"));
        mockMvc.perform(get("/restaurant/tables/{id}", tableId).with(waiter)).andExpect(jsonPath("$.status").value("AVAILABLE"));
        mockMvc.perform(get("/restaurant/dishes/{id}", dishId).with(admin)).andExpect(jsonPath("$.quantity").value(3));
    }
}
