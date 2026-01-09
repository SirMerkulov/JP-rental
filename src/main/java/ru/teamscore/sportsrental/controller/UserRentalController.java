package ru.teamscore.sportsrental.controller;

import ru.teamscore.sportsrental.dto.CreateRentalRequestDTO;
import ru.teamscore.sportsrental.dto.InventoryDTO;
import ru.teamscore.sportsrental.dto.RentalDTO;
import ru.teamscore.sportsrental.service.InventoryService;
import ru.teamscore.sportsrental.service.RentalService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/user")
public class UserRentalController {

    private final InventoryService inventoryService;
    private final RentalService rentalService;

    public UserRentalController(InventoryService inventoryService, RentalService rentalService) {
        this.inventoryService = inventoryService;
        this.rentalService = rentalService;
    }

    @GetMapping("/inventory")
    public ResponseEntity<List<InventoryDTO>> getAvailableInventory(
            @RequestParam(required = false) String category) {
        List<InventoryDTO> inventories;
        if (category != null && !category.isEmpty()) {
            inventories = inventoryService.getAvailableInventoryByCategory(category);
        } else {
            inventories = inventoryService.getAvailableInventory();
        }
        return ResponseEntity.ok(inventories);
    }

    @PostMapping("/rentals")
    public ResponseEntity<RentalDTO> createRental(@Valid @RequestBody CreateRentalRequestDTO request) {
        RentalDTO rental = rentalService.createRental(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(rental);
    }

    @GetMapping("/rentals/issued")
    public ResponseEntity<List<RentalDTO>> getIssuedRentals() {
        List<RentalDTO> rentals = rentalService.getIssuedRentals();
        return ResponseEntity.ok(rentals);
    }

    @PostMapping("/rentals/{id}/return")
    public ResponseEntity<RentalDTO> returnRental(@PathVariable Long id) {
        RentalDTO rental = rentalService.returnRental(id);
        return ResponseEntity.ok(rental);
    }
}
