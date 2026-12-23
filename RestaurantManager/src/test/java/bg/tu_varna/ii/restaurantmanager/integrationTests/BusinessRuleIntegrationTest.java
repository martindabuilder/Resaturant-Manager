package bg.tu_varna.ii.restaurantmanager.integrationTests;

import bg.tu_varna.ii.restaurantmanager.support.TestBase;
import org.junit.jupiter.api.Test;
import bg.tu_varna.ii.restaurantmanager.model.entity.functionality.Role;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

public class BusinessRuleIntegrationTest extends TestBase {

    @Test
    void discountChangesTotalAndCannotBeAppliedTwice() throws Exception {
        long orderId = createOrder(createTable(21));
        serve(addItem(orderId, createDish("Burger", 5), 2));
        long billId = idOf(post("/restaurant/bills/order/{id}", orderId).with(waiter()));
        LocalDateTime now = LocalDateTime.now().truncatedTo(ChronoUnit.SECONDS);
        long discountId = idOf(json(post("/restaurant/discounts"), "{'name':'Ten percent','type':'PERCENTAGE','value':10,'startDate':'" + now.minusDays(1) + "','endDate':'" + now.plusDays(1) + "'}").with(admin()));
        var manager = as("t_manager", Role.MANAGER);

        mockMvc.perform(put("/restaurant/bills/{b}/discount/{d}", billId, discountId).with(manager)).andExpect(status().isOk()).andExpect(jsonPath("$.totalAmount").value(21.6));
        mockMvc.perform(put("/restaurant/bills/{b}/discount/{d}", billId, discountId).with(manager)).andExpect(status().isBadRequest());
    }

    @Test
    void chefCannotSkipPreparationSteps() throws Exception {
        long orderId = createOrder(createTable(22));
        long itemId = addItem(orderId, createDish("Soup", 5), 1);

        mockMvc.perform(patch("/restaurant/orders/items/{id}/status", itemId).param("status", "READY").with(chef())).andExpect(status().isBadRequest());
    }

    @Test
    void occupiedTableCannotGetSecondOrder() throws Exception {
        long tableId = createTable(23);
        createOrder(tableId);

        mockMvc.perform(json(post("/restaurant/orders"), "{'tableId':" + tableId + "}").with(waiter())).andExpect(status().isBadRequest());
    }
}
