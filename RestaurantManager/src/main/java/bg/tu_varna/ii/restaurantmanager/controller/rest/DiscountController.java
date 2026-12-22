package bg.tu_varna.ii.restaurantmanager.controller.rest;


import bg.tu_varna.ii.restaurantmanager.model.dto.request.DiscountRequestDto;
import bg.tu_varna.ii.restaurantmanager.model.dto.response.DiscountResponseDto;
import bg.tu_varna.ii.restaurantmanager.model.entity.Discount;
import bg.tu_varna.ii.restaurantmanager.service.DiscountService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = " discount")
@RestController
@RequestMapping("/restaurant/discounts")
public class DiscountController {

    private final DiscountService discountService;

    public DiscountController(DiscountService discountService) {
        this.discountService = discountService;
    }

    // create the discount
    @Operation(summary = "Create discount", description = "Roles: ADMIN, MANAGER")
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    public DiscountResponseDto createDiscount(@Valid @RequestBody DiscountRequestDto request) {

        Discount discount = discountService.createDiscount(request.getName(), request.getDescription(), request.getType(), request.getValue(), request.getStartDate(), request.getEndDate());
        return new DiscountResponseDto(discount);
    }

    // get all discounts
    @Operation(summary = "Get all discounts", description = "Roles: ADMIN, MANAGER")
    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    public List<DiscountResponseDto> getAllDiscounts() {
        return discountService.getAllDiscounts().stream().map(DiscountResponseDto::new).toList();
    }

    // get discount by ID
    @Operation(summary = "Get discount by id", description = "Roles: ADMIN, MANAGER")
    @GetMapping("/{discountId}")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    public DiscountResponseDto getDiscountById(@PathVariable Long discountId) {
        return new DiscountResponseDto(discountService.getDiscountById(discountId));
    }

    // get discounts by active status
    @Operation(summary = "Get discounts by status", description = "Roles: ADMIN, MANAGER")
    @GetMapping("/status")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    public List<DiscountResponseDto> getDiscountsByStatus(@RequestParam boolean active) {
        return discountService.getDiscountsByStatus(active).stream().map(DiscountResponseDto::new).toList();
    }

    // update discount
    @Operation(summary = "Update discount", description = "Roles: ADMIN, MANAGER")
    @PutMapping("/{discountId}")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    public DiscountResponseDto updateDiscount(
            @PathVariable Long discountId,
            @Valid @RequestBody DiscountRequestDto request) {

        Discount discount = discountService.updateDiscount(discountId, request.getName(), request.getDescription(), request.getType(), request.getValue(), request.getStartDate(), request.getEndDate());
        return new DiscountResponseDto(discount);
    }

    // activate discount
    @Operation(summary = "Activate discount", description = "Roles: ADMIN, MANAGER")
    @PutMapping("/{discountId}/activate")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    public DiscountResponseDto activateDiscount(@PathVariable Long discountId) {
        return new DiscountResponseDto(discountService.activateDiscount(discountId));
    }

    // deactivate discount
    @Operation(summary = "Deactivate discount", description = "Roles: ADMIN, MANAGER")
    @PutMapping("/{discountId}/deactivate")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    public DiscountResponseDto deactivateDiscount(@PathVariable Long discountId) {
        return new DiscountResponseDto(discountService.deactivateDiscount(discountId));
    }
}