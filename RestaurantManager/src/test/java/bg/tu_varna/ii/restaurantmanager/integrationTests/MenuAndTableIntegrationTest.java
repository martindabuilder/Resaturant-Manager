package bg.tu_varna.ii.restaurantmanager.integrationTests;

import bg.tu_varna.ii.restaurantmanager.support.ApiTestBase;
import org.junit.jupiter.api.Test;
import bg.tu_varna.ii.restaurantmanager.model.entity.functionality.Role;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

class MenuAndTableIntegrationTest extends ApiTestBase {

    @Test
    void createdDishIsReturnedWithItsCategory() throws Exception {
        var admin = as("menu_admin", Role.ADMIN);
        long categoryId = idOf(json(post("/restaurant/categories"), "{'name':'Soups'}").with(admin));
        long dishId = idOf(json(post("/restaurant/dishes"), "{'name':'Tomato soup','weight':300,'price':5.50,'categoryId':" + categoryId + ",'quantity':10}").with(admin));

        mockMvc.perform(get("/restaurant/dishes/{id}", dishId).with(admin)).andExpect(status().isOk()).andExpect(jsonPath("$.categoryName").value("Soups"));
    }

    @Test
    void duplicateTableNumberGivesConflict() throws Exception {
        var admin = as("menu_admin", Role.ADMIN);
        String body = "{'tableNumber':40,'capacity':4}";
        idOf(json(post("/restaurant/tables"), body).with(admin));

        mockMvc.perform(json(post("/restaurant/tables"), body).with(admin)).andExpect(status().isConflict());
    }

    @Test
    void invalidTableDataGivesBadRequest() throws Exception {
        mockMvc.perform(json(post("/restaurant/tables"), "{'tableNumber':-1,'capacity':0}").with(as("menu_admin", Role.ADMIN))).andExpect(status().isBadRequest());
    }
}
