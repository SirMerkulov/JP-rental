package ru.teamscore.sportsrental.service;

import com.example.sportsrental.dto.*;
import ru.teamscore.sportsrental.dto.CreateRentalRequestDTO;
import ru.teamscore.sportsrental.dto.DailyRevenueDTO;
import ru.teamscore.sportsrental.dto.OverdueRentalDTO;
import ru.teamscore.sportsrental.dto.RentalDTO;
import ru.teamscore.sportsrental.exception.BusinessException;
import ru.teamscore.sportsrental.exception.ResourceNotFoundException;
import ru.teamscore.sportsrental.model.Inventory;
import ru.teamscore.sportsrental.model.Rental;
import ru.teamscore.sportsrental.model.RentalItem;
import ru.teamscore.sportsrental.repository.InventoryRepository;
import ru.teamscore.sportsrental.repository.RentalItemRepository;
import ru.teamscore.sportsrental.repository.RentalRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@Transactional
public class RentalService {

    private final RentalRepository rentalRepository;
    private final InventoryRepository inventoryRepository;
    private final RentalItemRepository rentalItemRepository;
    private final InventoryService inventoryService;

    public RentalService(RentalRepository rentalRepository,
                        InventoryRepository inventoryRepository,
                        RentalItemRepository rentalItemRepository,
                        InventoryService inventoryService) {
        this.rentalRepository = rentalRepository;
        this.inventoryRepository = inventoryRepository;
        this.rentalItemRepository = rentalItemRepository;
        this.inventoryService = inventoryService;
    }

    public RentalDTO createRental(CreateRentalRequestDTO request) {
        LocalDateTime now = LocalDateTime.now();

        // Проверяем доступность всех инвентарей
        List<Inventory> inventories = request.getInventoryIds().stream()
                .map(id -> {
                    Inventory inventory = inventoryService.findById(id);
                    if (inventory.getWrittenOff()) {
                        throw new BusinessException("Инвентарь с id " + id + " списан");
                    }
                    // Проверяем, что инвентарь не в активном прокате
                    if (!rentalItemRepository.findActiveByInventoryId(id).isEmpty()) {
                        throw new BusinessException("Инвентарь с id " + id + " уже выдан в прокат");
                    }
                    return inventory;
                })
                .collect(Collectors.toList());

        // Рассчитываем суммарную стоимость
        BigDecimal totalCost = calculateTotalCost(inventories, request.getHoursIssued());

        // Создаем прокат
        Rental rental = new Rental();
        rental.setIssueDateTime(now);
        rental.setHoursIssued(request.getHoursIssued());
        rental.setClientContacts(request.getClientContacts());
        rental.setTotalCost(totalCost);
        rental.setReturnDateTime(null);

        Rental savedRental = rentalRepository.save(rental);

        // Создаем записи о выданном инвентаре
        for (Inventory inventory : inventories) {
            RentalItem rentalItem = new RentalItem();
            rentalItem.setRental(savedRental);
            rentalItem.setInventory(inventory);
            rentalItem.setRentalCostAtIssue(inventory.getRentalCostPerHour());
            savedRental.getRentalItems().add(rentalItem);
        }

        rentalRepository.save(savedRental);

        return convertToDTO(savedRental);
    }

    public List<RentalDTO> getIssuedRentals() {
        List<Rental> rentals = rentalRepository.findAllIssuedOrderByIssueDateTime();
        return rentals.stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    public RentalDTO returnRental(Long id) {
        Rental rental = rentalRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Прокат с id " + id + " не найден"));

        if (rental.getReturnDateTime() != null) {
            throw new BusinessException("Прокат с id " + id + " уже возвращен");
        }

        rental.setReturnDateTime(LocalDateTime.now());
        Rental saved = rentalRepository.save(rental);
        return convertToDTO(saved);
    }

    public List<OverdueRentalDTO> getOverdueRentals() {
        List<Rental> allNotReturned = rentalRepository.findOverdueNotWrittenOff();
        LocalDateTime now = LocalDateTime.now();
        
        return allNotReturned.stream()
                .filter(rental -> {
                    LocalDateTime expectedReturn = rental.getIssueDateTime()
                            .plusHours(rental.getHoursIssued());
                    return now.isAfter(expectedReturn);
                })
                .map(rental -> new OverdueRentalDTO(
                        rental.getId(),
                        rental.getIssueDateTime(),
                        rental.getHoursIssued(),
                        rental.getOverdueHours(),
                        rental.getClientContacts()
                ))
                .collect(Collectors.toList());
    }

    public List<DailyRevenueDTO> getDailyRevenue(LocalDate startDate, LocalDate endDate) {
        LocalDateTime startDateTime = startDate.atStartOfDay();
        LocalDateTime endDateTime = endDate.plusDays(1).atStartOfDay();

        List<Rental> completedRentals = rentalRepository.findCompletedInPeriod(startDateTime, endDateTime);

        // Группируем по датам
        return completedRentals.stream()
                .collect(Collectors.groupingBy(
                        rental -> rental.getReturnDateTime().toLocalDate(),
                        Collectors.reducing(
                                BigDecimal.ZERO,
                                Rental::getTotalCost,
                                BigDecimal::add
                        )
                ))
                .entrySet().stream()
                .map(entry -> new DailyRevenueDTO(entry.getKey(), entry.getValue()))
                .sorted((a, b) -> a.getDate().compareTo(b.getDate()))
                .collect(Collectors.toList());
    }

    private BigDecimal calculateTotalCost(List<Inventory> inventories, Integer hours) {
        BigDecimal totalCostPerHour = inventories.stream()
                .map(Inventory::getRentalCostPerHour)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        return totalCostPerHour.multiply(BigDecimal.valueOf(hours));
    }

    private RentalDTO convertToDTO(Rental rental) {
        RentalDTO dto = new RentalDTO();
        dto.setId(rental.getId());
        dto.setIssueDateTime(rental.getIssueDateTime());
        dto.setHoursIssued(rental.getHoursIssued());
        dto.setReturnDateTime(rental.getReturnDateTime());
        dto.setClientContacts(rental.getClientContacts());
        dto.setTotalCost(rental.getTotalCost());

        List<Long> inventoryIds = rental.getRentalItems().stream()
                .map(item -> item.getInventory().getId())
                .collect(Collectors.toList());
        dto.setInventoryIds(inventoryIds);

        dto.setIsOverdue(rental.isOverdue());
        dto.setOverdueHours(rental.getOverdueHours());

        return dto;
    }
}
