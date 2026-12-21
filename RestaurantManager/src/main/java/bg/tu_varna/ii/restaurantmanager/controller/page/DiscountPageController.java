package bg.tu_varna.ii.restaurantmanager.controller.page;

import bg.tu_varna.ii.restaurantmanager.model.dto.request.DiscountRequestDto;
import bg.tu_varna.ii.restaurantmanager.model.dto.response.DiscountResponseDto;
import bg.tu_varna.ii.restaurantmanager.model.entity.functionality.DiscountType;
import bg.tu_varna.ii.restaurantmanager.service.DiscountService;
import jakarta.validation.Valid;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Controller
public class DiscountPageController {

    private final DiscountService discountService;

    public DiscountPageController(DiscountService discountService) {
        this.discountService = discountService;
    }

    // Display discounts
    @GetMapping("/discounts")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    public String discountsPage(
            @RequestParam(required = false) Boolean active,
            Model model) {

        var discounts = (active == null
                ? discountService.getAllDiscounts()
                : discountService.getDiscountsByStatus(active))
                .stream()
                .map(DiscountResponseDto::new)
                .toList();

        model.addAttribute("discounts", discounts);
        model.addAttribute("active", active);
        model.addAttribute("discountTypes", DiscountType.values());

        return "discounts";
    }

    // Create discount
    @PostMapping("/discounts/create")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    public String createDiscount(@Valid @ModelAttribute DiscountRequestDto request) {

        discountService.createDiscount(request.getName(), request.getDescription(), request.getType(), request.getValue(), request.getStartDate(), request.getEndDate());

        return "redirect:/discounts";
    }

    // Update discount
    @PostMapping("/discounts/{id}/update")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    public String updateDiscount(@PathVariable Long id, @Valid @ModelAttribute DiscountRequestDto request) {

        discountService.updateDiscount(id, request.getName(), request.getDescription(), request.getType(), request.getValue(), request.getStartDate(), request.getEndDate());

        return "redirect:/discounts";
    }

    // Activate discount
    @PostMapping("/discounts/{id}/activate")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    public String activateDiscount(@PathVariable Long id) {

        discountService.activateDiscount(id);

        return "redirect:/discounts";
    }

    // Deactivate discount
    @PostMapping("/discounts/{id}/deactivate")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    public String deactivateDiscount(@PathVariable Long id) {

        discountService.deactivateDiscount(id);

        return "redirect:/discounts";
    }
}
