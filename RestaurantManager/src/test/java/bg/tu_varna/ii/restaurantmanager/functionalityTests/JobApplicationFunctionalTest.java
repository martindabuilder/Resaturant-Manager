package bg.tu_varna.ii.restaurantmanager.functionalityTests;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import bg.tu_varna.ii.restaurantmanager.model.entity.User;
import bg.tu_varna.ii.restaurantmanager.model.entity.functionality.Role;
import bg.tu_varna.ii.restaurantmanager.repository.UserRepository;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.httpBasic;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
import static org.junit.jupiter.api.Assertions.*;
import bg.tu_varna.ii.restaurantmanager.repository.JobApplicationRepository;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class JobApplicationFunctionalTest {

    @Autowired MockMvc mockMvc;
    @Autowired UserRepository userRepository;
    @Autowired JobApplicationRepository applicationRepository;

    @Test
    void candidateAppliesManagerApprovesAndEmployeeCanLogIn() throws Exception {
        userRepository.save(new User("ft_manager", "password123", "Mara", "Manager", Role.MANAGER));

        // 1. A visitor opens the form without logging in
        mockMvc.perform(get("/application")).andExpect(status().isOk()).andExpect(view().name("application-form"));

        // 2. The visitor sends an application
        mockMvc.perform(post("/application/submit")
                        .param("firstName", "Georgi")
                        .param("lastName", "Dimitrov")
                        .param("desiredRole", "WAITER"))
                .andExpect(redirectedUrl("/application"))
                .andExpect(flash().attributeExists("successMessage"));

        Long id = applicationRepository.findAllByOrderBySubmittedAtDesc().get(0).getId();

        // 3. The manager approves it
        mockMvc.perform(post("/applications/{id}/approve", id)
                        .with(httpBasic("ft_manager", "password123"))
                        .param("username", "georgi")
                        .param("password", "secret123"))
                .andExpect(redirectedUrl("/applications"))
                .andExpect(flash().attributeExists("successMessage"));

        // 4. The list page renders the reviewed application
        mockMvc.perform(get("/applications").with(httpBasic("ft_manager", "password123")))
                .andExpect(status().isOk());

        // 5. The new waiter exists and can log in
        assertEquals(Role.WAITER, userRepository.findByUsername("georgi").orElseThrow().getRole());
        mockMvc.perform(get("/dashboard").with(httpBasic("georgi", "secret123")))
                .andExpect(status().isOk());
    }
}
