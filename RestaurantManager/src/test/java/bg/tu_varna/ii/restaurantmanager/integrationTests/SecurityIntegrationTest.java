package bg.tu_varna.ii.restaurantmanager.integrationTests;

import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import bg.tu_varna.ii.restaurantmanager.model.entity.functionality.Role;
import bg.tu_varna.ii.restaurantmanager.support.ApiTestBase;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

class SecurityIntegrationTest extends ApiTestBase {

    @Test
    void anonymousUserCannotListUsers() throws Exception {
        mockMvc.perform(get("/restaurant/users").accept(MediaType.APPLICATION_JSON)).andExpect(status().isUnauthorized());
    }

    @Test
    void waiterCannotListUsers() throws Exception {
        mockMvc.perform(get("/restaurant/users").with(as("sec_waiter", Role.WAITER))).andExpect(status().isForbidden());
    }

    @Test
    void adminCanListUsersWithoutSeeingPasswords() throws Exception {
        mockMvc.perform(get("/restaurant/users").with(as("sec_admin", Role.ADMIN))).andExpect(status().isOk()).andExpect(jsonPath("$[0].username").exists()).andExpect(jsonPath("$[0].password").doesNotExist());
    }

    @Test
    void anonymousUserCanApplyForJob() throws Exception {
        mockMvc.perform(json(post("/restaurant/applications"), "{'firstName':'Ana','lastName':'Ivanova','desiredRole':'CHEF'}")).andExpect(status().isOk());
    }

    @Test
    void swaggerDescriptionIsPublicAndHasBasicAuth() throws Exception {
        mockMvc.perform(get("/v3/api-docs")).andExpect(status().isOk()).andExpect(jsonPath("$.components.securitySchemes.basicAuth.scheme").value("basic"));
    }
}
