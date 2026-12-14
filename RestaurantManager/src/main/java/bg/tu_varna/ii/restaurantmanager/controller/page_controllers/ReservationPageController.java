package bg.tu_varna.ii.restaurantmanager.controller.page_controllers;
import bg.tu_varna.ii.restaurantmanager.model.entity.functionality.ReservationStatus;
import bg.tu_varna.ii.restaurantmanager.service.ReservationService;
import bg.tu_varna.ii.restaurantmanager.service.TableService;
import jakarta.servlet.http.HttpSession;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.time.LocalDateTime;

@Controller
public class ReservationPageController {
    private final ReservationService reservationService;
    private final TableService tableService;

    public ReservationPageController(ReservationService reservationService, TableService tableService) {
        this.reservationService = reservationService;
        this.tableService = tableService;
    }

    // Public customer reservation form
    @GetMapping("/reservation")
    public String reservationForm(Model model) {
        model.addAttribute("tables", tableService.getAvailableTables());
        return "reservation-form";
    }

    // Submit reservation
    @PostMapping("/reservation/submit")
    public String submitReservation(
            @RequestParam Long tableId,
            @RequestParam String customerName,
            @RequestParam String phoneNumber,
            @RequestParam Integer guestCount,
            @RequestParam
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME)
            LocalDateTime startTime,
            @RequestParam
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME)
            LocalDateTime endTime,
            HttpSession session) {

        var reservation = reservationService.createReservation(
                tableId,
                customerName,
                phoneNumber,
                guestCount,
                startTime,
                endTime
        );

        session.setAttribute("customerReservationId", reservation.getId());

        return "redirect:/reservation-success";
    }

    // Reservation confirmation page
    @GetMapping("/reservation-success")
    public String reservationSuccess(HttpSession session, Model model) {

        Object reservationIdObject =
                session.getAttribute("customerReservationId");

        if (reservationIdObject instanceof Long reservationId) {

            var reservation =
                    reservationService.getReservationById(reservationId);

            model.addAttribute("reservation", reservation);
            model.addAttribute("reservationId", reservationId);
            model.addAttribute("reservationStatus", reservation.getStatus().name());
            model.addAttribute("tableId", reservation.getTable().getId());
            model.addAttribute("tableNumber", reservation.getTable().getTableNumber());
        }

        return "reservation-success";
    }

    // Staff reservation list
    @GetMapping("/reservations")
    public String reservationsPage(Model model) {
        model.addAttribute("reservations", reservationService.getAllReservationDtos());

        return "reservations";
    }

    // ADMIN and MANAGER confirm a reservation
    @PostMapping("/reservations/{id}/confirm")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    public String confirmReservation(@PathVariable Long id) {
        reservationService.updateReservationStatus(id, ReservationStatus.CONFIRMED);
        return "redirect:/reservations";
    }

    // ADMIN and MANAGER cancel a reservation
    @PostMapping("/reservations/{id}/cancel")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    public String cancelReservation(@PathVariable Long id) {
        reservationService.updateReservationStatus(id, ReservationStatus.CANCELLED);
        return "redirect:/reservations";
    }

    // Staff marks that the customer has arrived
    @PostMapping("/reservations/{id}/seat")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER', 'WAITER')")
    public String seatReservation(@PathVariable Long id) {
        reservationService.updateReservationStatus(id, ReservationStatus.SEATED);
        return "redirect:/reservations";
    }

    // Staff completes the reservation
    @PostMapping("/reservations/{id}/complete")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER', 'WAITER')")
    public String completeReservation(@PathVariable Long id) {
        reservationService.updateReservationStatus(id, ReservationStatus.COMPLETED);
        return "redirect:/reservations";
    }

}
