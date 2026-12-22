package bg.tu_varna.ii.restaurantmanager.controller.rest;

import bg.tu_varna.ii.restaurantmanager.model.dto.request.JobApplicationRequestDto;
import bg.tu_varna.ii.restaurantmanager.model.dto.response.JobApplicationResponseDto;
import bg.tu_varna.ii.restaurantmanager.model.dto.response.reports.JobApplicationReportDto;
import bg.tu_varna.ii.restaurantmanager.model.entity.functionality.ApplicationStatus;
import bg.tu_varna.ii.restaurantmanager.service.JobApplicationService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirements;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = " job application")
@RestController
@RequestMapping("/restaurant/applications")
public class JobApplicationController {

    private final JobApplicationService applicationService;

    public JobApplicationController(JobApplicationService applicationService) {
        this.applicationService = applicationService;
    }

    @Operation(summary = "Submit application", description = "Public endpoint")
    @SecurityRequirements
    @PostMapping
    public JobApplicationResponseDto submitApplication(@Valid @RequestBody JobApplicationRequestDto request) {
        return new JobApplicationResponseDto(applicationService.submitApplication(request));
    }

    @Operation(summary = "Get all applications", description = "Roles: ADMIN, MANAGER")
    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    public List<JobApplicationResponseDto> getAllApplications() {

        return applicationService.getAllApplications()
                .stream()
                .map(JobApplicationResponseDto::new)
                .toList();
    }

    @Operation(summary = "Get application by id", description = "Roles: ADMIN, MANAGER")
    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    public JobApplicationResponseDto getApplicationById(@PathVariable Long id) {
        return new JobApplicationResponseDto(applicationService.getApplicationById(id));
    }

    @Operation(summary = "Get applications by status", description = "Roles: ADMIN, MANAGER")
    @GetMapping("/status")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    public List<JobApplicationResponseDto> getApplicationsByStatus(@RequestParam ApplicationStatus status) {

        return applicationService.getApplicationsByStatus(status)
                .stream()
                .map(JobApplicationResponseDto::new)
                .toList();
    }

    @Operation(summary = "Approve application", description = "Roles: ADMIN, MANAGER")
    @PutMapping("/{id}/approve")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    public JobApplicationResponseDto approveApplication(@PathVariable Long id, @RequestBody JobApplicationRequestDto request, Authentication authentication) {
        return new JobApplicationResponseDto(applicationService.approveApplication(id, request, authentication.getName()));
    }

    @Operation(summary = "Reject application", description = "Roles: ADMIN, MANAGER")
    @PutMapping("/{id}/reject")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    public JobApplicationResponseDto rejectApplication(@PathVariable Long id, @RequestBody JobApplicationRequestDto request, Authentication authentication) {
        return new JobApplicationResponseDto(applicationService.rejectApplication(id, request, authentication.getName()));
    }

    @Operation(summary = "Get rejected applications", description = "Roles: ADMIN, MANAGER")
    @GetMapping("/rejected")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    public List<JobApplicationResponseDto> getRejectedApplications() {

        return applicationService.getRejectedApplications()
                .stream()
                .map(JobApplicationResponseDto::new)
                .toList();
    }

    @Operation(summary = "Get application report", description = "Roles: ADMIN, MANAGER")
    @GetMapping("/report")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    public JobApplicationReportDto getApplicationReport() {
        return applicationService.getApplicationReport();
    }
}
