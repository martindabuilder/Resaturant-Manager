package bg.tu_varna.ii.restaurantmanager.serviceTests;

import bg.tu_varna.ii.restaurantmanager.model.dto.request.JobApplicationRequestDto;
import bg.tu_varna.ii.restaurantmanager.model.entity.JobApplication;
import bg.tu_varna.ii.restaurantmanager.model.entity.User;
import bg.tu_varna.ii.restaurantmanager.model.entity.functionality.*;
import bg.tu_varna.ii.restaurantmanager.repository.JobApplicationRepository;
import bg.tu_varna.ii.restaurantmanager.repository.UserRepository;
import bg.tu_varna.ii.restaurantmanager.service.JobApplicationService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import java.util.Optional;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class JobApplicationServiceTest {

    @Mock
    JobApplicationRepository applicationRepository;

    @Mock
    UserRepository userRepository;

    @InjectMocks
    JobApplicationService service;

    private JobApplicationRequestDto request(String first, String last, Role role) {
        JobApplicationRequestDto dto = new JobApplicationRequestDto();
        dto.setFirstName(first); dto.setLastName(last); dto.setDesiredRole(role);
        return dto;
    }

    @Test void submitApplicationTrimsNamesAndSaves() {
        when(applicationRepository.save(any())).thenAnswer(i -> i.getArgument(0));
        JobApplication saved = service.submitApplication(request(" Ana ", " Ivanova ", Role.WAITER));

        assertEquals("Ana", saved.getFirstName());
        assertEquals("Ivanova", saved.getLastName());
        assertEquals(ApplicationStatus.PENDING, saved.getStatus());
    }

    @Test void submitRejectsMissingFirstName() {
        ResponseStatusException ex = assertThrows(ResponseStatusException.class, () -> service.submitApplication(request(" ", "Ivanova", Role.WAITER)));
        assertEquals(HttpStatus.BAD_REQUEST, ex.getStatusCode());
    }

    @Test void submitRejectsMissingLastName() {
        assertThrows(ResponseStatusException.class, () -> service.submitApplication(request("Ana", null, Role.WAITER)));
    }

    @Test void submitRejectsUnsupportedRole() {
        assertThrows(ResponseStatusException.class, () -> service.submitApplication(request("Ana", "Ivanova", Role.ADMIN)));
    }

    @Test void getApplicationByIdThrowsWhenMissing() {
        when(applicationRepository.findById(5L)).thenReturn(Optional.empty());
        assertThrows(ResponseStatusException.class, () -> service.getApplicationById(5L));
    }

    @Test void rejectApplicationChangesStatusAndStoresReason() {
        JobApplication app = new JobApplication("Ana", "Ivanova", Role.WAITER);
        User manager = mock(User.class);

        when(applicationRepository.findById(1L)).thenReturn(Optional.of(app));
        when(userRepository.findByUsername("manager")).thenReturn(Optional.of(manager));
        when(applicationRepository.save(app)).thenReturn(app);

        JobApplicationRequestDto dto = request("Ana", "Ivanova", Role.WAITER);
        dto.setRejectionReason("  Not suitable  ");
        JobApplication result = service.rejectApplication(1L, dto, "manager");

        assertEquals(ApplicationStatus.REJECTED, result.getStatus());
        assertEquals("Not suitable", result.getRejectionReason());
        assertNotNull(result.getReviewedAt());
        assertSame(manager, result.getReviewedBy());
    }

    @Test void rejectApplicationRequiresReason() {
        JobApplication app = new JobApplication("Ana", "Ivanova", Role.WAITER);

        when(applicationRepository.findById(1L)).thenReturn(Optional.of(app));

        JobApplicationRequestDto dto = request("Ana", "Ivanova", Role.WAITER);

        assertThrows(ResponseStatusException.class, () -> service.rejectApplication(1L, dto, "manager"));
    }

    @Test void reportSumsStatuses() {
        when(applicationRepository.countByStatus(ApplicationStatus.PENDING)).thenReturn(2L);
        when(applicationRepository.countByStatus(ApplicationStatus.APPROVED)).thenReturn(3L);
        when(applicationRepository.countByStatus(ApplicationStatus.REJECTED)).thenReturn(1L);

        var report = service.getApplicationReport();

        assertEquals(6L, report.getTotalApplications());
        assertEquals(2L, report.getPendingApplications());
        assertEquals(3L, report.getApprovedApplications());
        assertEquals(1L, report.getRejectedApplications());
    }
}
