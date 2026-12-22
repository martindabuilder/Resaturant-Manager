
package bg.tu_varna.ii.restaurantmanager.controller.page;

import bg.tu_varna.ii.restaurantmanager.exception.BusinessRuleException;
import bg.tu_varna.ii.restaurantmanager.model.dto.response.DishResponseDto;
import bg.tu_varna.ii.restaurantmanager.model.entity.functionality.ReservationStatus;
import bg.tu_varna.ii.restaurantmanager.model.entity.functionality.TableStatus;
import bg.tu_varna.ii.restaurantmanager.serviceTests.DishService;
import bg.tu_varna.ii.restaurantmanager.serviceTests.OrderService;
import bg.tu_varna.ii.restaurantmanager.serviceTests.ReservationService;
import bg.tu_varna.ii.restaurantmanager.serviceTests.TableService;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.Map;

@Controller
public class CustomerCartPageController {

    private final DishService dishService;
    private final OrderService orderService;
    private final TableService tableService;
    private final ReservationService reservationService;

    public CustomerCartPageController(
            DishService dishService,
            OrderService orderService, TableService tableService, ReservationService reservationService) {
        this.dishService = dishService;
        this.orderService = orderService;
        this.tableService = tableService;
        this.reservationService = reservationService;
    }

    @SuppressWarnings("unchecked")
    private Map<Long, Integer> getCart(HttpSession session) {
        Map<Long, Integer> cart =
                (Map<Long, Integer>) session.getAttribute("customerCart");

        if (cart == null) {
            cart = new LinkedHashMap<>();
            session.setAttribute("customerCart", cart);
        }

        return cart;
    }

    private void validateTableAccess(Long tableId, HttpSession session) {
        var table = tableService.getTableById(tableId);

        if (!table.isActive()) {
            throw new BusinessRuleException("The table is not active.");
        }

        Object reservationIdObject = session.getAttribute("customerReservationId");

        if (reservationIdObject instanceof Long reservationId) {

            var reservation = reservationService.getReservationById(reservationId);

            LocalDateTime now = LocalDateTime.now();

            boolean validReservation =
                    reservation.getTable().getId().equals(tableId)
                            && reservation.getStatus() == ReservationStatus.SEATED
                            && !now.isBefore(reservation.getStartTime())
                            && now.isBefore(reservation.getEndTime());

            if (!validReservation) {
                throw new BusinessRuleException("You are not allowed to order from this table with this reservation.");
            }

            return;
        }

        if (table.getStatus() != TableStatus.AVAILABLE) {
            throw new BusinessRuleException("The table is not available for ordering.");
        }
    }

    @PostMapping("/cart/add")
    public String addToCart(
            @RequestParam Long tableId,
            @RequestParam Long dishId,
            HttpSession session) {

        validateTableAccess(tableId, session);

        DishResponseDto dish = dishService.getDishById(dishId);

        if (!dish.isAvailable()) {
            throw new BusinessRuleException("This dish is unavailable.");
        }

        Object selectedTable = session.getAttribute("customerTableId");

        if (selectedTable != null && !selectedTable.equals(tableId)) {
            getCart(session).clear();
        }

        session.setAttribute("customerTableId", tableId);

        Map<Long, Integer> cart = getCart(session);
        cart.merge(dishId, 1, Integer::sum);

        return "redirect:/cart?tableId=" + tableId;
    }

    @PostMapping("/cart/remove")
    public String removeFromCart(@RequestParam Long tableId, @RequestParam Long dishId, HttpSession session) {
        validateTableAccess(tableId, session);

        Object selectedTable = session.getAttribute("customerTableId");

        if (selectedTable == null || !selectedTable.equals(tableId)) {
            throw new BusinessRuleException("The selected table does not match the table in the cart.");
        }

        getCart(session).remove(dishId);

        return "redirect:/cart?tableId=" + tableId;
    }

    @GetMapping("/cart")
    public String viewCart(@RequestParam Long tableId, HttpSession session, Model model) {
        validateTableAccess(tableId, session);

        Object selectedTable = session.getAttribute("customerTableId");

        if (selectedTable == null || !selectedTable.equals(tableId)) {
            throw new BusinessRuleException("The selected table does not match the table in the cart.");
        }


        Map<Long, Integer> cart = getCart(session);

        var cartDishes = new ArrayList<DishResponseDto>();
        Map<Long, BigDecimal> subtotals = new LinkedHashMap<>();

        BigDecimal total = BigDecimal.ZERO;

        for (Map.Entry<Long, Integer> entry : cart.entrySet()) {
            DishResponseDto dish = dishService.getDishById(entry.getKey());

            cartDishes.add(dish);

            BigDecimal subtotal = dish.getPrice()
                    .multiply(BigDecimal.valueOf(entry.getValue()));

            subtotals.put(dish.getId(), subtotal);
            total = total.add(subtotal);
        }

        model.addAttribute("cartItems", cart);
        model.addAttribute("cartDishes", cartDishes);
        model.addAttribute("subtotals", subtotals);
        model.addAttribute("total", total);
        model.addAttribute("tableId", tableId);

        return "cart";
    }


    @PostMapping("/cart/submit")
    public String submitOrder(@RequestParam Long tableId, HttpSession session) {

        Map<Long, Integer> cart = getCart(session);

        validateTableAccess(tableId, session);

        if (cart.isEmpty()) {
            throw new BusinessRuleException("The cart is empty.");
        }

        // Проверяваме дали клиентът изпраща поръчка
        // за същата маса, която е избрал.
        Object selectedTable = session.getAttribute("customerTableId");

        if (selectedTable == null || !selectedTable.equals(tableId)) {
            throw new BusinessRuleException("The selected table does not match the table in the cart.");
        }

        Object reservationIdObject =
                session.getAttribute("customerReservationId");

        var order = (reservationIdObject instanceof Long reservationId)
                ? orderService.submitCustomerOrderForReservation(
                tableId, reservationId, cart)
                : orderService.submitCustomerOrder(tableId, cart);

        session.setAttribute("customerOrderId", order.getId());
        session.removeAttribute("customerCart");
        session.removeAttribute("customerTableId");
        session.removeAttribute("customerReservationId");

        return "redirect:/order-success?orderId=" + order.getId();
    }

}
