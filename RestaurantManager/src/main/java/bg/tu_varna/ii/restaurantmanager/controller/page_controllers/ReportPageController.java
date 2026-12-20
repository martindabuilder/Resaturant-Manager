package bg.tu_varna.ii.restaurantmanager.controller.page_controllers;

import bg.tu_varna.ii.restaurantmanager.service.ReportService;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Controller
public class ReportPageController {

    private final ReportService reportService;

    public ReportPageController(ReportService reportService) {
        this.reportService = reportService;
    }

    @GetMapping("/reports")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    public String reportsPage(
            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate startDate,

            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate endDate,

            Model model) {

        // Ако няма избран период, използваме текущия месец.
        if (startDate == null) {
            startDate = LocalDate.now().withDayOfMonth(1);
        }

        if (endDate == null) {
            endDate = LocalDate.now();
        }

        model.addAttribute("startDate", startDate);
        model.addAttribute("endDate", endDate);

        if (startDate.isAfter(endDate)) {
            model.addAttribute("error",
                    "Началната дата не може да бъде след крайната дата.");
            return "reports";
        }

        LocalDateTime start = startDate.atStartOfDay();
        LocalDateTime end = endDate.plusDays(1).atStartOfDay().minusNanos(1);

        model.addAttribute("currentOrders",
                reportService.getCurrentOrders(start, end));

        model.addAttribute("tableOccupancy",
                reportService.getTableOccupancy());

        model.addAttribute("salesByDish",
                reportService.getSalesByDish(start, end));

        model.addAttribute("salesByCategory",
                reportService.getSalesByCategory(start, end));

        model.addAttribute("salesByWaiter",
                reportService.getSalesByWaiter(start, end));

        model.addAttribute("revenueByPaymentMethod",
                reportService.getRevenueByPaymentMethod(start, end));

        model.addAttribute("revenueByShift",
                reportService.getRevenueByShift(start, end));

        model.addAttribute("appliedDiscounts",
                reportService.getAppliedDiscounts(start, end));

        return "reports";
    }
}
