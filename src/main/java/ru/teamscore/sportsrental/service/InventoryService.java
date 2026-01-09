package ru.teamscore.sportsrental.service;

import ru.teamscore.sportsrental.dto.InventoryDTO;
import ru.teamscore.sportsrental.exception.BusinessException;
import ru.teamscore.sportsrental.exception.ResourceNotFoundException;
import ru.teamscore.sportsrental.model.Inventory;
import ru.teamscore.sportsrental.repository.InventoryRepository;
import ru.teamscore.sportsrental.repository.RentalItemRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@Transactional
public class InventoryService {

    private final InventoryRepository inventoryRepository;
    private final RentalItemRepository rentalItemRepository;

    public InventoryService(InventoryRepository inventoryRepository, 
                           RentalItemRepository rentalItemRepository) {
        this.inventoryRepository = inventoryRepository;
        this.rentalItemRepository = rentalItemRepository;
    }

    public List<InventoryDTO> getAvailableInventory() {
        List<Inventory> inventories = inventoryRepository.findAvailableForRental();
        return inventories.stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    public List<InventoryDTO> getAvailableInventoryByCategory(String category) {
        List<Inventory> inventories = inventoryRepository.findAvailableByCategory(category);
        return inventories.stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    public InventoryDTO getInventoryById(Long id) {
        Inventory inventory = inventoryRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Инвентарь с id " + id + " не найден"));
        return convertToDTO(inventory);
    }

    public InventoryDTO createInventory(InventoryDTO inventoryDTO) {
        if (inventoryRepository.findByInventoryNumber(inventoryDTO.getInventoryNumber()).isPresent()) {
            throw new BusinessException("Инвентарь с номером " + inventoryDTO.getInventoryNumber() + " уже существует");
        }

        Inventory inventory = new Inventory();
        inventory.setInventoryNumber(inventoryDTO.getInventoryNumber());
        inventory.setName(inventoryDTO.getName());
        inventory.setCategory(inventoryDTO.getCategory());
        inventory.setAccountingCost(inventoryDTO.getAccountingCost());
        inventory.setRentalCostPerHour(inventoryDTO.getRentalCostPerHour());
        inventory.setWrittenOff(false);

        Inventory saved = inventoryRepository.save(inventory);
        return convertToDTO(saved);
    }

    public InventoryDTO updateInventory(Long id, InventoryDTO inventoryDTO) {
        Inventory inventory = inventoryRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Инвентарь с id " + id + " не найден"));

        // Проверка уникальности инвентарного номера, если он изменился
        if (!inventory.getInventoryNumber().equals(inventoryDTO.getInventoryNumber())) {
            if (inventoryRepository.findByInventoryNumber(inventoryDTO.getInventoryNumber()).isPresent()) {
                throw new BusinessException("Инвентарь с номером " + inventoryDTO.getInventoryNumber() + " уже существует");
            }
        }

        inventory.setInventoryNumber(inventoryDTO.getInventoryNumber());
        inventory.setName(inventoryDTO.getName());
        inventory.setCategory(inventoryDTO.getCategory());
        inventory.setAccountingCost(inventoryDTO.getAccountingCost());
        inventory.setRentalCostPerHour(inventoryDTO.getRentalCostPerHour());

        Inventory saved = inventoryRepository.save(inventory);
        return convertToDTO(saved);
    }

    public void deleteInventory(Long id) {
        Inventory inventory = inventoryRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Инвентарь с id " + id + " не найден"));

        long rentalCount = inventoryRepository.countRentalsByInventoryId(id);
        if (rentalCount > 0) {
            throw new BusinessException("Нельзя удалить инвентарь, который уже был выдан в прокат");
        }

        inventoryRepository.delete(inventory);
    }

    public void writeOffInventory(Long id) {
        Inventory inventory = inventoryRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Инвентарь с id " + id + " не найден"));

        // Проверяем, что инвентарь не находится в активном прокате
        if (!rentalItemRepository.findActiveByInventoryId(id).isEmpty()) {
            throw new BusinessException("Нельзя списать инвентарь, который находится в активном прокате");
        }

        inventory.setWrittenOff(true);
        inventoryRepository.save(inventory);
    }

    public List<InventoryDTO> getAllInventory() {
        List<Inventory> inventories = inventoryRepository.findAllNotWrittenOff();
        return inventories.stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public Inventory findById(Long id) {
        return inventoryRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Инвентарь с id " + id + " не найден"));
    }

    private InventoryDTO convertToDTO(Inventory inventory) {
        return new InventoryDTO(
                inventory.getId(),
                inventory.getInventoryNumber(),
                inventory.getName(),
                inventory.getCategory(),
                inventory.getAccountingCost(),
                inventory.getRentalCostPerHour(),
                inventory.getWrittenOff()
        );
    }
}
