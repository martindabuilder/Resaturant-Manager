package bg.tu_varna.ii.restaurantmanager.controller.page;

import bg.tu_varna.ii.restaurantmanager.serviceTests.BillService;
import bg.tu_varna.ii.restaurantmanager.serviceTests.DiscountService;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class BillPageController {

    private final BillService billService;
    private final DiscountService discountService;

    public BillPageController(BillService billService, DiscountService discountService) {
        this.billService = billService;
        this.discountService = discountService;
    }

    @GetMapping("/manager/bills")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    public String billsPage(Model model) {
        model.addAttribute("bills", billService.getAllBills());
        model.addAttribute("discounts", discountService.getAvailableDiscounts());

        return "manager-bills";
    }

    @PostMapping("/manager/bills/{billId}/discount")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    public String applyDiscount(@PathVariable Long billId, @RequestParam Long discountId, RedirectAttributes redirectAttributes) {

        billService.applyDiscount(billId, discountId);

        redirectAttributes.addFlashAttribute("successMessage", "The discount was applied successfully.");

        return "redirect:/manager/bills";
    }
}
