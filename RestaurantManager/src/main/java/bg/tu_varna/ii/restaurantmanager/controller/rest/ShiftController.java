package bg.tu_varna.ii.restaurantmanager.controller.rest;

import bg.tu_varna.ii.restaurantmanager.model.dto.request.ShiftRequestDto;
import bg.tu_varna.ii.restaurantmanager.model.dto.response.ShiftResponseDto;
import bg.tu_varna.ii.restaurantmanager.model.entity.Shift;
import bg.tu_varna.ii.restaurantmanager.model.entity.User;
import bg.tu_varna.ii.restaurantmanager.service.ShiftService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = " shift")
@RestController
@RequestMapping("/restaurant/shifts")
public class ShiftController {

    private final ShiftService shiftService;

    public ShiftController(ShiftService shiftService) {
        this.shiftService = shiftService;
    }

    private ShiftResponseDto convertToDto(Shift shift) {

        List<User> waiters = shift.getWaiters().stream().toList();

        return new ShiftResponseDto(
                shift.getId(),
                shift.getStartTime(),
                shift.getEndTime(),

                waiters.stream()
                        .map(User::getId)
                        .toList(),

                waiters.stream()
                        .map(User::getUsername)
                        .toList(),

                waiters.stream()
                        .map(waiter -> waiter.getFirstName() + " " + waiter.getLastName())
                        .toList(),

                shift.getCreatedAt()
        );
    }

    @Operation(summary = "Create shift", description = "Roles: ADMIN, MANAGER")
    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    public ShiftResponseDto createShift(@Valid @RequestBody ShiftRequestDto request) {

        Shift shift = shiftService.createShift(
                request.getWaiterIds(),
                request.getStartTime(),
                request.getEndTime()
        );

        return convertToDto(shift);
    }

    @Operation(summary = "Get all shifts", description = "Roles: ADMIN, MANAGER, WAITER")
    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER', 'WAITER')")
    public List<ShiftResponseDto> getAllShifts() {
        return shiftService.getAllShifts()
                .stream()
                .map(this::convertToDto)
                .toList();
    }

    @Operation(summary = "Get all shifts by waiter", description = "Roles: ADMIN, MANAGER, WAITER")
    @GetMapping("/waiter/{waiterId}")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER', 'WAITER')")
    public List<ShiftResponseDto> getAllShiftsByWaiter(
            @PathVariable Long waiterId
    ) {
        return shiftService.getShiftsByWaiter(waiterId)
                .stream()
                .map(this::convertToDto)
                .toList();
    }

    @Operation(summary = "Delete shift", description = "Roles: ADMIN, MANAGER")
    @DeleteMapping("/{shiftId}")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    public void deleteShift(@PathVariable Long shiftId) {
        shiftService.deleteShift(shiftId);
    }
}
