package bg.tu_varna.ii.restaurantmanager.integrationTests;

import bg.tu_varna.ii.restaurantmanager.repository.ShiftRepository;
import bg.tu_varna.ii.restaurantmanager.support.TestBase;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import java.time.LocalDateTime;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

public class ShiftAndReportIntegrationTest extends TestBase {
    @Autowired
    ShiftRepository shiftRepository;

    @Test
    void shiftCanBeCreatedAndDeleted() throws Exception {
        startShift();
        Long id = shiftRepository.findAll().get(0).getId();

        mockMvc.perform(delete("/restaurant/shifts/{id}", id).with(admin())).andExpect(status().is2xxSuccessful());

        assertFalse(shiftRepository.existsById(id));
    }

    @Test
    void paidOrderAppearsInRevenueReport() throws Exception {
        long orderId = createOrder(createTable(31));
        serve(addItem(orderId, createDish("Salad", 5), 2));

        long billId = idOf(post("/restaurant/bills/order/{id}", orderId).with(waiter()));
        long paymentId = idOf(json(post("/restaurant/payments/bill/{id}", billId), "{'method':'CARD'}").with(waiter()));

        mockMvc.perform(put("/restaurant/payments/{id}/pay", paymentId).with(waiter())).andExpect(status().isOk());
        mockMvc.perform(get("/restaurant/reports/revenue-by-payment-method").param("startDate", LocalDateTime.now().minusDays(1).toString()).param("endDate", LocalDateTime.now().plusDays(1).toString()).with(admin())).andExpect(status().isOk()).andExpect(jsonPath("$[0].totalRevenue").value(24.0));
    }
}