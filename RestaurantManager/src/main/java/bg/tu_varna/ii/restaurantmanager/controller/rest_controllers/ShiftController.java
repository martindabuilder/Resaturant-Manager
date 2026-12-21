package bg.tu_varna.ii.restaurantmanager.controller.rest_controllers;

import bg.tu_varna.ii.restaurantmanager.model.dto.response.ShiftResponseDto;
import bg.tu_varna.ii.restaurantmanager.model.entity.Shift;
import bg.tu_varna.ii.restaurantmanager.model.entity.User;
import bg.tu_varna.ii.restaurantmanager.service.ShiftService;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;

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

    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    public ShiftResponseDto createShift(
            @RequestParam List<Long> waiterIds,

            @RequestParam
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME)
            LocalDateTime startTime,

            @RequestParam
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME)
            LocalDateTime endTime
    ) {

        Shift shift = shiftService.createShift(
                waiterIds,
                startTime,
                endTime
        );

        return convertToDto(shift);
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER', 'WAITER')")
    public List<ShiftResponseDto> getAllShifts() {
        return shiftService.getAllShifts()
                .stream()
                .map(this::convertToDto)
                .toList();
    }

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

    @DeleteMapping("/{shiftId}")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    public void deleteShift(@PathVariable Long shiftId) {
        shiftService.deleteShift(shiftId);
    }
}
