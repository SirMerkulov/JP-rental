package ru.teamscore.sportsrental.controller;

import ru.teamscore.sportsrental.dto.DailyRevenueDTO;
import ru.teamscore.sportsrental.dto.InventoryDTO;
import ru.teamscore.sportsrental.dto.OverdueRentalDTO;
import ru.teamscore.sportsrental.service.InventoryService;
import ru.teamscore.sportsrental.service.RentalService;
import jakarta.validation.Valid;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/admin")
public class AdminController {

    private final InventoryService inventoryService;
    private final RentalService rentalService;

    public AdminController(InventoryService inventoryService, RentalService rentalService) {
        this.inventoryService = inventoryService;
        this.rentalService = rentalService;
    }

    @GetMapping("/inventory")
    public ResponseEntity<List<InventoryDTO>> getAllInventory() {
        List<InventoryDTO> inventories = inventoryService.getAllInventory();
        return ResponseEntity.ok(inventories);
    }

    @GetMapping("/inventory/{id}")
    public ResponseEntity<InventoryDTO> getInventoryById(@PathVariable Long id) {
        InventoryDTO inventory = inventoryService.getInventoryById(id);
        return ResponseEntity.ok(inventory);
    }

    @PostMapping("/inventory")
    public ResponseEntity<InventoryDTO> createInventory(@Valid @RequestBody InventoryDTO inventoryDTO) {
        InventoryDTO created = inventoryService.createInventory(inventoryDTO);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    @PutMapping("/inventory/{id}")
    public ResponseEntity<InventoryDTO> updateInventory(
            @PathVariable Long id,
            @Valid @RequestBody InventoryDTO inventoryDTO) {
        InventoryDTO updated = inventoryService.updateInventory(id, inventoryDTO);
        return ResponseEntity.ok(updated);
    }

    @DeleteMapping("/inventory/{id}")
    public ResponseEntity<Void> deleteInventory(@PathVariable Long id) {
        inventoryService.deleteInventory(id);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/inventory/{id}/write-off")
    public ResponseEntity<Void> writeOffInventory(@PathVariable Long id) {
        inventoryService.writeOffInventory(id);
        return ResponseEntity.ok().build();
    }

    @GetMapping("/rentals/overdue")
    public ResponseEntity<List<OverdueRentalDTO>> getOverdueRentals() {
        List<OverdueRentalDTO> overdueRentals = rentalService.getOverdueRentals();
        return ResponseEntity.ok(overdueRentals);
    }

    @GetMapping("/revenue/daily")
    public ResponseEntity<List<DailyRevenueDTO>> getDailyRevenue(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {
        List<DailyRevenueDTO> revenue = rentalService.getDailyRevenue(startDate, endDate);
        return ResponseEntity.ok(revenue);
    }
}
