package bg.tu_varna.ii.restaurantmanager.controller.rest;
import bg.tu_varna.ii.restaurantmanager.model.dto.request.OrderItemRequestDto;
import bg.tu_varna.ii.restaurantmanager.model.dto.request.OrderRequestDto;
import bg.tu_varna.ii.restaurantmanager.model.dto.response.OrderItemResponseDto;
import bg.tu_varna.ii.restaurantmanager.model.dto.response.OrderResponseDto;
import bg.tu_varna.ii.restaurantmanager.model.entity.functionality.OrderItemStatus;
import bg.tu_varna.ii.restaurantmanager.service.OrderService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = " order")
@RestController
@RequestMapping("/restaurant/orders")
public class OrderController {
    private final OrderService orderService;

    public OrderController(OrderService orderService) {
        this.orderService = orderService;
    }

    //creates a new order, can be used by a waiter only
    @Operation(summary = "Create order", description = "Roles: WAITER")
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasAnyRole('WAITER')")
    public OrderResponseDto createOrder(
            @Valid @RequestBody OrderRequestDto request,
            org.springframework.security.core.Authentication authentication) {
        return new OrderResponseDto(orderService.createOrder(request.getTableId(), authentication.getName()));
    }

    // complete an order, accessible only to a waiter
    @Operation(summary = "Complete order", description = "Roles: WAITER")
    @PatchMapping("/{orderId}/complete")
    @PreAuthorize("hasRole('WAITER')")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void completeOrder(@PathVariable Long orderId) {orderService.completeOrder(orderId);
    }

    // get all orders, can be used by any role
    @Operation(summary = "Get all orders", description = "Roles: WAITER, ADMIN, MANAGER, CHEF")
    @GetMapping
    @PreAuthorize("hasAnyRole('WAITER', 'ADMIN', 'MANAGER', 'CHEF')")
    public List<OrderResponseDto> getAllOrders() {
        return orderService.getAllOrders().stream().map(OrderResponseDto::new).toList();
    }

    // get all orders by a certain id
    @Operation(summary = "Get order by id", description = "Roles: WAITER, ADMIN, MANAGER, CHEF")
    @GetMapping("/{orderId}")
    @PreAuthorize("hasAnyRole('WAITER', 'ADMIN', 'MANAGER', 'CHEF')")
    public OrderResponseDto getOrderById(@PathVariable Long orderId) {
        return new OrderResponseDto(orderService.getOrderById(orderId));
    }

    // get all orders by a table
    @Operation(summary = "Get order by table", description = "Roles: WAITER, ADMIN, MANAGER, CHEF")
    @GetMapping("/table/{tableId}")
    @PreAuthorize("hasAnyRole('WAITER', 'ADMIN', 'MANAGER', 'CHEF')")
    public List<OrderResponseDto> getOrderByTable(@PathVariable Long tableId) {
        return orderService.getOrderByTable(tableId).stream().map(OrderResponseDto::new).toList();
    }

    // all orders by a waiter
    @Operation(summary = "Get orders by waiter", description = "Roles: WAITER, ADMIN, MANAGER, CHEF")
    @GetMapping("/waiter/{waiterId}")
    @PreAuthorize("hasAnyRole('WAITER', 'ADMIN', 'MANAGER', 'CHEF')")
    public List<OrderResponseDto> getOrdersByWaiter(@PathVariable Long waiterId) {
        return orderService.getOrderByWaiter(waiterId).stream().map(OrderResponseDto::new).toList();
    }

    // add a dish to an order, accessible only to a waiter
    @Operation(summary = "Add item", description = "Roles: WAITER")
    @PostMapping("/{orderId}/items")
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasRole('WAITER')")
    public OrderItemResponseDto addItem(
            @PathVariable Long orderId,
            @Valid @RequestBody OrderItemRequestDto request) {
        return new OrderItemResponseDto(orderService.addItem(orderId, request.getDishId(), request.getQuantity()));
    }

    // remove a dish from an order, accessible only to a waiter only
    @Operation(summary = "Remove item", description = "Roles: WAITER")
    @DeleteMapping("/{orderId}/items/{itemId}")
    @PreAuthorize("hasRole('WAITER')")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void removeItem(@PathVariable Long orderId, @PathVariable Long itemId) {
        orderService.removeItem(orderId, itemId);
    }

    // update the item status in an order, accessible only to a chef only
    @Operation(summary = "Update order item status", description = "Roles: CHEF, WAITER")
    @PatchMapping("/items/{itemId}/status")
    @PreAuthorize("hasAnyRole('CHEF', 'WAITER')")
    public OrderItemResponseDto updateOrderItemStatus(@PathVariable Long itemId, @RequestParam OrderItemStatus status) {
        return new OrderItemResponseDto(orderService.updateOrderItemStatus(itemId, status));
    }
}
