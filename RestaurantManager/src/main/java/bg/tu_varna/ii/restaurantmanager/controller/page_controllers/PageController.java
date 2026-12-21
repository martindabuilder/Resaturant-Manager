
package bg.tu_varna.ii.restaurantmanager.controller.page_controllers;

import bg.tu_varna.ii.restaurantmanager.exception.BusinessRuleException;
import bg.tu_varna.ii.restaurantmanager.model.dto.response.OrderResponseDto;
import bg.tu_varna.ii.restaurantmanager.model.entity.functionality.OrderItemStatus;
import bg.tu_varna.ii.restaurantmanager.model.entity.functionality.ReservationStatus;
import bg.tu_varna.ii.restaurantmanager.model.entity.functionality.TableStatus;
import bg.tu_varna.ii.restaurantmanager.repository.UserRepository;
import bg.tu_varna.ii.restaurantmanager.service.*;
import jakarta.servlet.http.HttpSession;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.time.LocalDateTime;

@Controller
public class PageController {

    private final TableService tableService;
    private final DishService dishService;
    private final CategoryService categoryService;
    private final OrderService orderService;
    private final UserService userService;
    private final ReservationService reservationService;
    private final NotificationService notificationService;
    private final UserRepository userRepository;

    public PageController(
            TableService tableService,
            DishService dishService,
            CategoryService categoryService,
            OrderService orderService,
            UserService userService,
            ReservationService reservationService,
            NotificationService notificationService,
            UserRepository userRepository) {

        this.tableService = tableService;
        this.dishService = dishService;
        this.categoryService = categoryService;
        this.orderService = orderService;
        this.userService = userService;
        this.reservationService = reservationService;
        this.notificationService = notificationService;
        this.userRepository = userRepository;
    }

    @GetMapping("/")
    public String homePage() {
        return "home";
    }

    @GetMapping("/login")
    public String loginPage() {
        return "login";
    }

    @GetMapping("/dashboard")
    public String dashboard(Authentication authentication, Model model) {
        model.addAttribute("username", authentication.getName());

        String role = authentication.getAuthorities().stream()
                .findFirst()
                .map(authority -> authority.getAuthority().replace("ROLE_", ""))
                .orElse("UNKNOWN");

        model.addAttribute("role", role);

        var user = userRepository.findByUsername(authentication.getName())
                .orElseThrow(() -> new IllegalStateException("Authenticated user not found."));

        var notifications = notificationService.getUserNotifications(user.getId())
                .stream()
                .map(bg.tu_varna.ii.restaurantmanager.model.dto.response.NotificationResponseDto::new)
                .toList();

        model.addAttribute("notifications", notifications);

        model.addAttribute(
                "unreadNotificationCount",
                notificationService.getUnreadNotificationCount(user.getId())
        );

        return "dashboard";
    }

    @PostMapping("/notifications/{notificationId}/read")
    public String markNotificationAsRead(@PathVariable Long notificationId, Authentication authentication) throws IllegalAccessException {
        var user = userRepository.findByUsername(authentication.getName()).orElseThrow(() -> new IllegalStateException("Authenticated user not found."));
        notificationService.markAsRead(notificationId, user.getId());

        return "redirect:/dashboard";
    }

    @GetMapping("/tables-selection")
    public String tablesSelection(Model model) {
        model.addAttribute("tables", tableService.getAvailableTables());
        return "tables-selection";
    }

    @GetMapping("/reservation-access")
    public String reservationAccessPage() {
        return "reservation-access";
    }

    @PostMapping("/reservation-access/verify")
    public String verifyReservation(@RequestParam String customerName, @RequestParam String phoneNumber, HttpSession session, Model model) {
        try {
            var reservation = reservationService.findReservationForCustomer(customerName, phoneNumber);

            session.setAttribute("customerReservationId", reservation.getId());

            return "redirect:/menu?tableId=" + reservation.getTable().getId();

        } catch (BusinessRuleException exception) {
            model.addAttribute("error", exception.getMessage());
            return "reservation-access";
        }
    }

    @GetMapping("/menu")
    public String menuPage(@RequestParam Long tableId, HttpSession session, Model model) {
        var table = tableService.getTableById(tableId);

        if (!table.isActive()) {
            throw new BusinessRuleException("Масата не е активна.");
        }

        boolean isAvailable = table.getStatus() == TableStatus.AVAILABLE;
        boolean hasSeatedReservation = false;

        Object reservationIdObject = session.getAttribute("customerReservationId");

        if (reservationIdObject instanceof Long reservationId) {
            var reservation = reservationService.getReservationById(reservationId);

            LocalDateTime now = LocalDateTime.now();

            hasSeatedReservation =
                    reservation.getTable().getId().equals(tableId)
                            && reservation.getStatus() == ReservationStatus.SEATED
                            && !now.isBefore(reservation.getStartTime())
                            && now.isBefore(reservation.getEndTime());
        }

        if (!isAvailable && !hasSeatedReservation) {
            throw new BusinessRuleException("Нямате право да поръчвате от тази маса.");
        }

        model.addAttribute("dishes", dishService.getAllDishes());
        model.addAttribute("categories", categoryService.getCategoriesByStatus(true));
        model.addAttribute("tableId", tableId);

        return "menu";
    }


    @GetMapping("/order-success")
    public String orderSuccess(
            @RequestParam Long orderId,
            HttpSession session,
            Model model) {

        Object customerOrderId = session.getAttribute("customerOrderId");

        if (!(customerOrderId instanceof Long id) || !id.equals(orderId)) {
            throw new BusinessRuleException(
                    "Нямате достъп до тази поръчка."
            );
        }

        var order = orderService.getOrderById(orderId);

        model.addAttribute("orderId", order.getId());
        model.addAttribute("tableNumber", order.getTable().getTableNumber());
        model.addAttribute("orderStatus", order.getStatus().name());

        var activeItems = order.getItems().stream()
                .filter(item -> item.getStatus() != OrderItemStatus.CANCELLED)
                .toList();

        boolean allItemsServed = !activeItems.isEmpty()
                && activeItems.stream()
                .allMatch(item -> item.getStatus() == OrderItemStatus.SERVED);

        model.addAttribute("allItemsServed", allItemsServed);

        return "order-success";
    }


    @GetMapping("/orders")
    public String ordersPage(Authentication authentication, Model model) {

        String role = authentication.getAuthorities().stream()
                .findFirst()
                .map(authority -> authority.getAuthority().replace("ROLE_", ""))
                .orElse("UNKNOWN");

        var orders = switch (role) {
            case "WAITER" -> orderService
                    .getOrdersByWaiterUsername(authentication.getName());

            case "ADMIN", "MANAGER", "CHEF" -> orderService.getAllOrders();

            default -> throw new IllegalStateException("Unknown user role.");
        };

        model.addAttribute("orders", orders.stream().map(OrderResponseDto::new).toList());

        model.addAttribute("role", role);

        return "orders";
    }

    @PostMapping("/orders/items/{itemId}/status")
    @PreAuthorize("hasAnyRole('CHEF', 'WAITER')")
    public String updateOrderItemStatus(
            @PathVariable Long itemId,
            @RequestParam OrderItemStatus status) {

        orderService.updateOrderItemStatus(itemId, status);

        return "redirect:/orders";
    }



    @GetMapping("/access-denied")
    public String accessDenied() {
        return "access-denied";
    }

}
