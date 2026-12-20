package bg.tu_varna.ii.restaurantmanager.controller.page_controllers;

import bg.tu_varna.ii.restaurantmanager.exception.BusinessRuleException;
import bg.tu_varna.ii.restaurantmanager.exception.ResourceNotFoundException;
import bg.tu_varna.ii.restaurantmanager.model.entity.functionality.Role;
import bg.tu_varna.ii.restaurantmanager.repository.UserRepository;
import bg.tu_varna.ii.restaurantmanager.service.ShiftService;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.LocalDateTime;
import java.util.List;

@Controller
public class ShiftPageController {

    private final ShiftService shiftService;
    private final UserRepository userRepository;

    public ShiftPageController(
            ShiftService shiftService,
            UserRepository userRepository
    ) {
        this.shiftService = shiftService;
        this.userRepository = userRepository;
    }

    @GetMapping("/shifts")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    public String shiftsPage(Model model) {

        model.addAttribute("shifts", shiftService.getAllShifts());

        model.addAttribute(
                "waiters",
                userRepository.findByRole(Role.WAITER)
                        .stream()
                        .filter(User -> User.isEnabled())
                        .toList()
        );

        return "shifts";
    }

    @PostMapping("/shifts/create")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    public String createShift(
            @RequestParam List<Long> waiterIds,

            @RequestParam
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME)
            LocalDateTime startTime,

            @RequestParam
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME)
            LocalDateTime endTime,

            RedirectAttributes redirectAttributes
    ) {

        try {
            shiftService.createShift(
                    waiterIds,
                    startTime,
                    endTime
            );

            redirectAttributes.addFlashAttribute(
                    "success",
                    "Смяната беше създадена успешно."
            );

        } catch (BusinessRuleException | ResourceNotFoundException exception) {

            redirectAttributes.addFlashAttribute(
                    "error",
                    exception.getMessage()
            );
        }

        return "redirect:/shifts";
    }

    @PostMapping("/shifts/delete")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    public String deleteShift(
            @RequestParam Long shiftId,
            RedirectAttributes redirectAttributes
    ) {

        try {
            shiftService.deleteShift(shiftId);

            redirectAttributes.addFlashAttribute(
                    "success",
                    "Смяната беше изтрита успешно."
            );

        } catch (ResourceNotFoundException exception) {

            redirectAttributes.addFlashAttribute(
                    "error",
                    exception.getMessage()
            );
        }

        return "redirect:/shifts";
    }
}
