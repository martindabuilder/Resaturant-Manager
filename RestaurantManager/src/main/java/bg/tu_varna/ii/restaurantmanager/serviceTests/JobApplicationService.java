package bg.tu_varna.ii.restaurantmanager.serviceTests;

import bg.tu_varna.ii.restaurantmanager.model.dto.request.JobApplicationRequestDto;
import bg.tu_varna.ii.restaurantmanager.model.dto.response.reports.JobApplicationReportDto;
import bg.tu_varna.ii.restaurantmanager.model.entity.JobApplication;
import bg.tu_varna.ii.restaurantmanager.model.entity.User;
import bg.tu_varna.ii.restaurantmanager.model.entity.functionality.ApplicationStatus;
import bg.tu_varna.ii.restaurantmanager.model.entity.functionality.Role;
import bg.tu_varna.ii.restaurantmanager.repository.JobApplicationRepository;
import bg.tu_varna.ii.restaurantmanager.repository.UserRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class JobApplicationService {

    private final JobApplicationRepository applicationRepository;
    private final UserRepository userRepository;
    private final UserService userService;

    public JobApplicationService(JobApplicationRepository applicationRepository, UserRepository userRepository, UserService userService) {

        this.applicationRepository = applicationRepository;
        this.userRepository = userRepository;
        this.userService = userService;
    }

    public JobApplication submitApplication(
            JobApplicationRequestDto request) {

        if (request.getFirstName() == null || request.getFirstName().isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "First name is required.");
        }

        if (request.getLastName() == null || request.getLastName().isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Last name is required.");
        }

        if (request.getDesiredRole() != Role.WAITER && request.getDesiredRole() != Role.CHEF) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Select a position: chef or waiter.");
        }

        JobApplication application = new JobApplication(
                request.getFirstName().trim(),
                request.getLastName().trim(),
                request.getDesiredRole()
        );

        return applicationRepository.save(application);
    }

    public List<JobApplication> getAllApplications() {
        return applicationRepository.findAllByOrderBySubmittedAtDesc();
    }

    public JobApplication getApplicationById(Long id) {
        return applicationRepository.findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Application not found."));
    }

    public List<JobApplication> getApplicationsByStatus(
            ApplicationStatus status) {

        return applicationRepository
                .findByStatusOrderBySubmittedAtDesc(status);
    }

    @Transactional
    public JobApplication approveApplication(Long applicationId, JobApplicationRequestDto request, String managerUsername) {
        JobApplication application = getApplicationById(applicationId);

        checkPending(application);

        if (request.getUsername() == null || request.getUsername().isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Username is required.");
        }

        if (request.getPassword() == null || request.getPassword().length() < 8) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "The password must be at least 8 characters.");
        }

        User manager = userRepository.findByUsername(managerUsername).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Manager not found."));

        try {
            userService.createUser(
                    request.getUsername().trim(),
                    request.getPassword(),
                    application.getFirstName(),
                    application.getLastName(),
                    application.getDesiredRole()
            );
        } catch (IllegalAccessException e) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, e.getMessage());
        }

        application.setStatus(ApplicationStatus.APPROVED);
        application.setReviewedAt(LocalDateTime.now());
        application.setReviewedBy(manager);

        return applicationRepository.save(application);
    }

    @Transactional
    public JobApplication rejectApplication(Long applicationId, JobApplicationRequestDto request, String managerUsername) {

        JobApplication application = getApplicationById(applicationId);

        checkPending(application);

        if (request.getRejectionReason() == null || request.getRejectionReason().isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "A rejection reason is required.");
        }

        User manager = userRepository.findByUsername(managerUsername).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Manager not found."));

        application.setStatus(ApplicationStatus.REJECTED);
        application.setRejectionReason(request.getRejectionReason().trim());
        application.setReviewedAt(LocalDateTime.now());
        application.setReviewedBy(manager);

        return applicationRepository.save(application);
    }

    private void checkPending(JobApplication application) {
        if (application.getStatus() != ApplicationStatus.PENDING) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "The application has already been processed.");
        }
    }

    public List<JobApplication> getRejectedApplications() {
        return getApplicationsByStatus(ApplicationStatus.REJECTED);
    }

    public JobApplicationReportDto getApplicationReport() {

        long pending = applicationRepository.countByStatus(ApplicationStatus.PENDING);
        long approved = applicationRepository.countByStatus(ApplicationStatus.APPROVED);
        long rejected = applicationRepository.countByStatus(ApplicationStatus.REJECTED);

        long total = pending + approved + rejected;

        return new JobApplicationReportDto(total, pending, approved, rejected);
    }
}
