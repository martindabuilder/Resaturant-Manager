package bg.tu_varna.ii.restaurantmanager.integrationTests;
import bg.tu_varna.ii.restaurantmanager.support.TestBase;
import org.junit.jupiter.api.Test;
import bg.tu_varna.ii.restaurantmanager.model.entity.functionality.Role;
import org.springframework.http.MediaType;
import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

public class UserRulesIntegrationTest extends TestBase {
    @Test
    void managerCannotCreateAdminOrManager() throws Exception {
        var manager = as("u_manager", Role.MANAGER);
        for (String role : new String[]{"ADMIN", "MANAGER"}) {
            mockMvc.perform(json(post("/restaurant/users"), "{'username':'new_" + role + "','password':'password123','firstName':'A','lastName':'B','role':'" + role + "'}").with(manager)).andExpect(status().isForbidden());
            assertFalse(userRepository.existsByUsername("new_" + role));
        }
    }

    @Test
    void deactivatedUserCannotLogIn() throws Exception {
        var user = as("u_disabled", Role.WAITER);
        long id = userRepository.findByUsername("u_disabled").orElseThrow().getId();

        mockMvc.perform(put("/restaurant/users/{id}/deactivate", id).with(admin())).andExpect(status().is2xxSuccessful());
        mockMvc.perform(get("/restaurant/tables").accept(MediaType.APPLICATION_JSON).with(user)).andExpect(status().isUnauthorized());
    }
}
