package bg.tu_varna.ii.restaurantmanager.controller.page;

import bg.tu_varna.ii.restaurantmanager.exception.DuplicateResourceException;
import bg.tu_varna.ii.restaurantmanager.model.dto.request.JobApplicationRequestDto;
import bg.tu_varna.ii.restaurantmanager.model.dto.response.JobApplicationResponseDto;
import bg.tu_varna.ii.restaurantmanager.model.entity.functionality.ApplicationStatus;
import bg.tu_varna.ii.restaurantmanager.service.JobApplicationService;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class JobApplicationPageController {

    private final JobApplicationService applicationService;

    public JobApplicationPageController(JobApplicationService applicationService) {
        this.applicationService = applicationService;
    }

    // Публична форма за кандидатстване
    @GetMapping("/application")
    public String applicationForm() {
        return "application-form";
    }

    @PostMapping("/application/submit")
    public String submit(@ModelAttribute JobApplicationRequestDto request, RedirectAttributes redirectAttributes) {
        try {
            applicationService.submitApplication(request);
            redirectAttributes.addFlashAttribute("successMessage", "Кандидатурата е изпратена успешно!");
        } catch (ResponseStatusException e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getReason());
        }
        return "redirect:/application";
    }

    // Списък за ADMIN и MANAGER
    @GetMapping("/applications")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    @Transactional(readOnly = true)
    public String applicationsPage(@RequestParam(required = false) ApplicationStatus status, Model model) {
        var applications = status == null
                ? applicationService.getAllApplications()
                : applicationService.getApplicationsByStatus(status);

        model.addAttribute("applications",
                applications.stream().map(JobApplicationResponseDto::new).toList());
        model.addAttribute("report", applicationService.getApplicationReport());
        model.addAttribute("statusFilter", status);

        return "applications";
    }

    @PostMapping("/applications/{id}/approve")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    public String approve(@PathVariable Long id, @ModelAttribute JobApplicationRequestDto request, Authentication authentication, RedirectAttributes redirectAttributes) {
        try {
            applicationService.approveApplication(id, request, authentication.getName());
            redirectAttributes.addFlashAttribute("successMessage", "Кандидатурата е одобрена и служителят е създаден.");
        } catch (ResponseStatusException e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getReason());
        } catch (DuplicateResourceException e) {
            redirectAttributes.addFlashAttribute("errorMessage", "Потребителското име е заето.");
        }
        return "redirect:/applications";
    }

    @PostMapping("/applications/{id}/reject")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    public String reject(@PathVariable Long id, @ModelAttribute JobApplicationRequestDto request, Authentication authentication, RedirectAttributes redirectAttributes) {
        try {
            applicationService.rejectApplication(id, request, authentication.getName());
            redirectAttributes.addFlashAttribute("successMessage", "Кандидатурата е отхвърлена.");
        } catch (ResponseStatusException e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getReason());
        }
        return "redirect:/applications";
    }
}
