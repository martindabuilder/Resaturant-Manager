package bg.tu_varna.ii.restaurantmanager.controller.rest;
import bg.tu_varna.ii.restaurantmanager.model.dto.request.ReservationRequestDto;
import bg.tu_varna.ii.restaurantmanager.model.dto.response.ReservationResponseDto;
import bg.tu_varna.ii.restaurantmanager.model.entity.Reservation;
import bg.tu_varna.ii.restaurantmanager.model.entity.functionality.ReservationStatus;
import bg.tu_varna.ii.restaurantmanager.service.ReservationService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirements;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = " reservation")
@RestController
@RequestMapping("/restaurant/reservations")
public class ReservationController {
    private final ReservationService reservationService;
    public ReservationController(ReservationService reservationService) {
        this.reservationService = reservationService;
    }

    // create a new reservation
    @Operation(summary = "Create reservation", description = "Public endpoint")
    @SecurityRequirements
    @PostMapping
    public ReservationResponseDto createReservation(@Valid @RequestBody ReservationRequestDto request) {
        Reservation reservation = reservationService.createReservation(request.getTableId(), request.getCustomerName(), request.getPhoneNumber(), request.getGuestCount(), request.getStartTime(), request.getEndTime());
        return new ReservationResponseDto(reservation);
    }

    // get all reservations
    @Operation(summary = "Get all reservations", description = "Roles: ADMIN, MANAGER, WAITER, CHEF")
    @GetMapping
    @Transactional(readOnly = true)
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER', 'WAITER', 'CHEF')")
    public List<ReservationResponseDto> getAllReservations() {
        return reservationService.getAllReservations().stream().map(ReservationResponseDto::new).toList();
    }

    // get reservation by ID
    @Operation(summary = "Get reservation by id", description = "Roles: ADMIN, MANAGER, WAITER, CHEF")
    @GetMapping("/{id}")
    @Transactional(readOnly = true)
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER', 'WAITER', 'CHEF')")
    public ReservationResponseDto getReservationById(@PathVariable Long id) {
        return new ReservationResponseDto(reservationService.getReservationById(id));
    }

    // get reservations by table
    @Operation(summary = "Get reservations by table", description = "Roles: ADMIN, MANAGER, WAITER, CHEF")
    @GetMapping("/table/{tableId}")
    @Transactional(readOnly = true)
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER', 'WAITER', 'CHEF')")
    public List<ReservationResponseDto> getReservationsByTable(@PathVariable Long tableId) {
        return reservationService.getReservationsByTable(tableId).stream().map(ReservationResponseDto::new).toList();
    }

    // get reservations by status
    @Operation(summary = "Get reservations by status", description = "Roles: ADMIN, MANAGER, WAITER, CHEF")
    @GetMapping("/status/{status}")
    @Transactional(readOnly = true)
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER', 'WAITER', 'CHEF')")
    public List<ReservationResponseDto> getReservationsByStatus(@PathVariable ReservationStatus status) {
        return reservationService.getReservationsByStatus(status).stream().map(ReservationResponseDto::new).toList();
    }

    // search reservations by customer name
    @Operation(summary = "Search reservations", description = "Roles: ADMIN, MANAGER, WAITER")
    @GetMapping("/search")
    @Transactional(readOnly = true)
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER', 'WAITER')")
    public List<ReservationResponseDto> searchReservations(@RequestParam String customerName) {
        return reservationService.searchReservationsByCustomerName(customerName).stream().map(ReservationResponseDto::new).toList();
    }

    // search reservations by phone number
    @Operation(summary = "Get reservations by phone number", description = "Roles: ADMIN, MANAGER, WAITER")
    @GetMapping("/phone")
    @Transactional(readOnly = true)
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER', 'WAITER')")
    public List<ReservationResponseDto> getReservationsByPhoneNumber(@RequestParam String phoneNumber) {
        return reservationService.getReservationsByPhoneNumber(phoneNumber).stream().map(ReservationResponseDto::new).toList();
    }

    // update reservation status
    @Operation(summary = "Update reservation status", description = "Roles: ADMIN, MANAGER")
    @PutMapping("/{id}/status")
    @Transactional
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    public ReservationResponseDto updateReservationStatus(@PathVariable Long id, @RequestParam ReservationStatus status) {
        Reservation reservation = reservationService.updateReservationStatus(id, status);
        return new ReservationResponseDto(reservation);
    }

}
