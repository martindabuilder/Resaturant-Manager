package bg.tu_varna.ii.restaurantmanager.functionalityTests;

import bg.tu_varna.ii.restaurantmanager.support.TestBase;
import org.junit.jupiter.api.Test;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

public class OutOfStockFunctionalTest extends TestBase {
    @Test
    void lastPortionMakesDishUnavailableAndNotifiesStaff() throws Exception {
        long dishId = createDish("Cake", 2);
        long orderId = createOrder(createTable(13));
        long itemId = addItem(orderId, dishId, 2);
        var chef = chef();

        setItemStatus(itemId, "ACCEPTED", chef);

        mockMvc.perform(get("/restaurant/dishes/{id}", dishId).with(admin())).andExpect(jsonPath("$.quantity").value(0)).andExpect(jsonPath("$.available").value(false));
        mockMvc.perform(get("/restaurant/notifications").with(chef)).andExpect(jsonPath("$[0].type").value("DISH_OUT_OF_STOCK"));
    }
}
