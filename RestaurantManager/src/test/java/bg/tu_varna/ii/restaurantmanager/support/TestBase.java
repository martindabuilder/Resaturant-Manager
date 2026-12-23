package bg.tu_varna.ii.restaurantmanager.support;

import bg.tu_varna.ii.restaurantmanager.model.entity.User;
import bg.tu_varna.ii.restaurantmanager.model.entity.functionality.Role;
import bg.tu_varna.ii.restaurantmanager.repository.UserRepository;
import com.jayway.jsonpath.JsonPath;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;
import org.springframework.test.web.servlet.request.RequestPostProcessor;

import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.httpBasic;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_CLASS)
public abstract class TestBase {

    @Autowired protected MockMvc mockMvc;
    @Autowired protected UserRepository userRepository;

    // ---------- users ----------

    protected RequestPostProcessor as(String username, Role role) {
        if (userRepository.findByUsername(username).isEmpty()) {
            userRepository.save(new User(username, "password123", "Test", "User", role));
        }
        return httpBasic(username, "password123");
    }

    protected RequestPostProcessor admin() { return as("t_admin", Role.ADMIN); }
    protected RequestPostProcessor waiter() { return as("t_waiter", Role.WAITER); }
    protected RequestPostProcessor chef() { return as("t_chef", Role.CHEF); }

    // ---------- requests ----------

    protected static MockHttpServletRequestBuilder json(MockHttpServletRequestBuilder request, String body) {
        return request.contentType(MediaType.APPLICATION_JSON).content(body.replace('\'', '"'));
    }

    protected long idOf(MockHttpServletRequestBuilder request) throws Exception {
        String response = mockMvc.perform(request)
                .andExpect(status().is2xxSuccessful())
                .andReturn().getResponse().getContentAsString();
        return ((Number) JsonPath.read(response, "$.id")).longValue();
    }

    // ---------- test data ----------

    protected long createDish(String name, int quantity) throws Exception {
        long categoryId = idOf(json(post("/restaurant/categories"),
                "{'name':'" + name + " category'}").with(admin()));
        return idOf(json(post("/restaurant/dishes"), "{'name':'" + name
                + "','weight':300,'price':12.00,'categoryId':" + categoryId
                + ",'quantity':" + quantity + "}").with(admin()));
    }

    protected long createTable(int number) throws Exception {
        return idOf(json(post("/restaurant/tables"),
                "{'tableNumber':" + number + ",'capacity':4}").with(admin()));
    }

    protected long createOrder(long tableId) throws Exception {
        return idOf(json(post("/restaurant/orders"), "{'tableId':" + tableId + "}").with(waiter()));
    }

    protected long addItem(long orderId, long dishId, int quantity) throws Exception {
        return idOf(json(post("/restaurant/orders/{id}/items", orderId),
                "{'dishId':" + dishId + ",'quantity':" + quantity + "}").with(waiter()));
    }

    protected long firstItemId(long orderId) throws Exception {
        String body = mockMvc.perform(get("/restaurant/orders/{id}", orderId).with(admin()))
                .andReturn().getResponse().getContentAsString();
        return ((Number) JsonPath.read(body, "$.items[0].id")).longValue();
    }

    protected void serve(long itemId) throws Exception {
        for (String next : new String[]{"ACCEPTED", "PREPARING", "READY"}) {
            setItemStatus(itemId, next, chef());
        }
        setItemStatus(itemId, "SERVED", waiter());
    }

    protected void setItemStatus(long itemId, String next, RequestPostProcessor user) throws Exception {
        mockMvc.perform(patch("/restaurant/orders/items/{id}/status", itemId)
                .param("status", next).with(user)).andExpect(status().isOk());
    }

    protected void startShift() throws Exception {
        waiter();
        long waiterId = userRepository.findByUsername("t_waiter").orElseThrow().getId();
        LocalDateTime now = LocalDateTime.now().truncatedTo(ChronoUnit.SECONDS);
        idOf(json(post("/restaurant/shifts"), "{'waiterIds':[" + waiterId + "],'startTime':'"
                + now.minusHours(1) + "','endTime':'" + now.plusHours(3) + "'}").with(admin()));
    }
}