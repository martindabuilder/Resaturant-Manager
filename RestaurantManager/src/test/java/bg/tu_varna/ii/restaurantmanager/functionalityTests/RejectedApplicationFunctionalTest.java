package bg.tu_varna.ii.restaurantmanager.functionalityTests;

import bg.tu_varna.ii.restaurantmanager.support.TestBase;
import org.junit.jupiter.api.Test;
import bg.tu_varna.ii.restaurantmanager.repository.JobApplicationRepository;
import bg.tu_varna.ii.restaurantmanager.model.entity.functionality.ApplicationStatus;
import org.springframework.beans.factory.annotation.Autowired;
import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

public class RejectedApplicationFunctionalTest extends TestBase {

    @Autowired JobApplicationRepository applicationRepository;

    @Test
    void rejectedCandidateDoesNotBecomeAUser() throws Exception {
        mockMvc.perform(post("/application/submit").param("firstName", "Nina").param("lastName", "Koleva").param("desiredRole", "CHEF")).andExpect(status().is3xxRedirection());
        Long id = applicationRepository.findAllByOrderBySubmittedAtDesc().get(0).getId();

        var admin = admin();
        long usersBefore = userRepository.count();

        mockMvc.perform(post("/applications/{id}/reject", id).param("rejectionReason", "No open positions").with(admin)).andExpect(redirectedUrl("/applications"));

        assertEquals(ApplicationStatus.REJECTED, applicationRepository.findById(id).orElseThrow().getStatus());
        assertEquals(usersBefore, userRepository.count());
    }
}
