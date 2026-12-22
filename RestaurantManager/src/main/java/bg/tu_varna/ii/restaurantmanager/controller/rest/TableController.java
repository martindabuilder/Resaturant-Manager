package bg.tu_varna.ii.restaurantmanager.controller.rest;

import bg.tu_varna.ii.restaurantmanager.model.dto.request.TableRequestDto;
import bg.tu_varna.ii.restaurantmanager.model.dto.response.TableResponseDto;
import bg.tu_varna.ii.restaurantmanager.model.entity.RestaurantTable;
import bg.tu_varna.ii.restaurantmanager.model.entity.functionality.TableStatus;
import bg.tu_varna.ii.restaurantmanager.service.TableService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Tag(name = " table")
@RestController
@RequestMapping("/restaurant/tables")
public class TableController {
    private final TableService tableService;

    public TableController(TableService tableService) {
        this.tableService = tableService;
    }

    // create a new table
    @Operation(summary = "Create table", description = "Roles: ADMIN, MANAGER")
    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    public TableResponseDto createTable(@Valid @RequestBody TableRequestDto request) {
        RestaurantTable table = tableService.createTable(request.getTableNumber(), request.getCapacity());

        return new TableResponseDto(table);
    }

    // get all tables
    @Operation(summary = "Get all tables", description = "Roles: ADMIN, MANAGER, CHEF, WAITER")
    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER', 'CHEF', 'WAITER')")
    public List<TableResponseDto> getAllTables() {
        return tableService.getAllTables().stream().map(TableResponseDto::new).toList();
    }

    // get a table by its id
    @Operation(summary = "Get table by id", description = "Roles: ADMIN, MANAGER, CHEF, WAITER")
    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER', 'CHEF', 'WAITER')")
    public TableResponseDto getTableById(@PathVariable Long id) {
        return new TableResponseDto(tableService.getTableById(id));
    }

    // get a table by its number
    @Operation(summary = "Get table by number", description = "Roles: ADMIN, MANAGER, CHEF, WAITER")
    @GetMapping("/number/{tableNumber}")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER', 'CHEF', 'WAITER')")
    public TableResponseDto getTableByNumber(@PathVariable Integer tableNumber) {
        return new TableResponseDto(tableService.getTableByNumber(tableNumber));
    }

    // update a table's information
    @Operation(summary = "Update table", description = "Roles: ADMIN, MANAGER")
    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    public TableResponseDto updateTable(
            @PathVariable Long id,
            @Valid @RequestBody TableRequestDto request) {
        return new TableResponseDto(tableService.updateTable(id, request.getTableNumber(), request.getCapacity()));
    }

    // update table status
    @Operation(summary = "Update table status", description = "Roles: ADMIN, MANAGER")
    @PutMapping("/{id}/status")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    public TableResponseDto updateTableStatus(@PathVariable Long id, @RequestParam TableStatus status) {
        return new TableResponseDto(tableService.updateTableStatus(id, status));
    }

    // activate table
    @Operation(summary = "Activate table", description = "Roles: ADMIN, MANAGER")
    @PutMapping("/{id}/activate")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    public TableResponseDto activateTable(@PathVariable Long id) {
        return new TableResponseDto(tableService.activateTable(id));
    }

    // deactivate a table
    @Operation(summary = "Deactivate table", description = "Roles: ADMIN, MANAGER")
    @PutMapping("/{id}/deactivate")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    public TableResponseDto deactivateTable(@PathVariable Long id) {
        return new TableResponseDto(tableService.deactivateTable(id));
    }

    // filter tables by status
    @Operation(summary = "Get tables by status", description = "Roles: ADMIN, MANAGER, CHEF, WAITER")
    @GetMapping("/status")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER', 'CHEF', 'WAITER')")
    public List<TableResponseDto> getTablesByStatus(@RequestParam TableStatus status) {
        return tableService.getTablesByStatus(status).stream().map(TableResponseDto::new).toList();
    }

    // filter tables by their availability
    @Operation(summary = "Get tables by active status", description = "Roles: ADMIN, MANAGER")
    @GetMapping("/active")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER')")
    public List<TableResponseDto> getTablesByActiveStatus(@RequestParam boolean active) {
        return tableService.getTablesByActiveStatus(active).stream().map(TableResponseDto::new).toList();
    }

    // find tables with enough capacity
    @Operation(summary = "Get tables by capacity", description = "Roles: ADMIN, MANAGER, WAITER")
    @GetMapping("/capacity")
    @PreAuthorize("hasAnyRole('ADMIN', 'MANAGER', 'WAITER')")
    public List<TableResponseDto> getTablesByCapacity(@RequestParam Integer capacity) {
        return tableService.getTablesByCapacity(capacity).stream().map(TableResponseDto::new).toList();
    }
}