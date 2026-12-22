package bg.tu_varna.ii.restaurantmanager.controller.rest;

import bg.tu_varna.ii.restaurantmanager.model.dto.request.JobApplicationRequestDto;
import bg.tu_varna.ii.restaurantmanager.model.dto.response.JobApplicationResponseDto;
import bg.tu_varna.ii.restaurantmanager.model.dto.response.reports.JobApplicationReportDto;
import bg.tu_varna.ii.restaurantmanager.model.entity.functionality.ApplicationStatus;
import bg.tu_varna.ii.restaurantmanager.serviceTests.JobApplicationService;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/restaurant/applications")
public class JobApplicationController {

    private final JobApplicationService applicationService;

    public JobApplicationController(JobApplicationService applicationService) {
        this.applicationService = applicationService;
    }

    @PostMapping
    public JobApplicationResponseDto submitApplication(@Valid @RequestBody JobApplicationRequestDto request) {
        return new JobApplicationResponseDto(applicationService.submitApplication(request));
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    public List<JobApplicationResponseDto> getAllApplications() {

        return applicationService.getAllApplications()
                .stream()
                .map(JobApplicationResponseDto::new)
                .toList();
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    public JobApplicationResponseDto getApplicationById(@PathVariable Long id) {
        return new JobApplicationResponseDto(applicationService.getApplicationById(id));
    }

    @GetMapping("/status")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    public List<JobApplicationResponseDto> getApplicationsByStatus(@RequestParam ApplicationStatus status) {

        return applicationService.getApplicationsByStatus(status)
                .stream()
                .map(JobApplicationResponseDto::new)
                .toList();
    }

    @PutMapping("/{id}/approve")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    public JobApplicationResponseDto approveApplication(@PathVariable Long id, @Valid @RequestBody JobApplicationRequestDto request, Authentication authentication) {
        return new JobApplicationResponseDto(applicationService.approveApplication(id, request, authentication.getName()));
    }

    @PutMapping("/{id}/reject")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    public JobApplicationResponseDto rejectApplication(@PathVariable Long id, @Valid @RequestBody JobApplicationRequestDto request, Authentication authentication) {
        return new JobApplicationResponseDto(applicationService.rejectApplication(id, request, authentication.getName()));
    }

    @GetMapping("/rejected")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    public List<JobApplicationResponseDto> getRejectedApplications() {

        return applicationService.getRejectedApplications()
                .stream()
                .map(JobApplicationResponseDto::new)
                .toList();
    }

    @GetMapping("/report")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    public JobApplicationReportDto getApplicationReport() {
        return applicationService.getApplicationReport();
    }
}
