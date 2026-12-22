package bg.tu_varna.ii.restaurantmanager.controller.rest;
import bg.tu_varna.ii.restaurantmanager.model.dto.response.BillResponseDto;
import bg.tu_varna.ii.restaurantmanager.service.BillService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;


@Tag(name = " bill")
@RestController
@RequestMapping("/restaurant/bills")
public class BillController {
    private final BillService billService;

    public BillController(BillService billService) {
        this.billService = billService;
    }

    // create bill for a certain order
    @Operation(summary = "Create bill", description = "Roles: WAITER")
    @PostMapping("/order/{orderId}")
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasRole('WAITER')")
    public BillResponseDto createBill(@PathVariable Long orderId) {
        return new BillResponseDto(billService.createBill(orderId));
    }

    // get bill by its id
    @Operation(summary = "Get bill by id", description = "Roles: WAITER, ADMIN, MANAGER")
    @GetMapping("/{billId}")
    @Transactional(readOnly = true)
    @PreAuthorize("hasAnyRole('WAITER', 'ADMIN', 'MANAGER')")
    public BillResponseDto getBillById(@PathVariable Long billId) {
        return new BillResponseDto(billService.getBillById(billId));
    }

    // get a bill by its order id
    @Operation(summary = "Get bill by order", description = "Roles: WAITER, ADMIN, MANAGER")
    @GetMapping("/order/{orderId}")
    @Transactional(readOnly = true)
    @PreAuthorize("hasAnyRole('WAITER', 'ADMIN', 'MANAGER')")
    public BillResponseDto getBillByOrder(@PathVariable Long orderId) {
        return new BillResponseDto(billService.getBillByOrder(orderId));
    }

    // Apply a discount to a bill
    @Operation(summary = "Apply discount", description = "Roles: MANAGER")
    @PutMapping("/{billId}/discount/{discountId}")
    @Transactional
    @PreAuthorize("hasRole('MANAGER')")
    public BillResponseDto applyDiscount(@PathVariable Long billId, @PathVariable Long discountId) {
        return new BillResponseDto(billService.applyDiscount(billId, discountId));
    }


}
