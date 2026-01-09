package ru.teamscore.sportsrental.service;

import ru.teamscore.sportsrental.dto.InventoryDTO;
import ru.teamscore.sportsrental.exception.BusinessException;
import ru.teamscore.sportsrental.exception.ResourceNotFoundException;
import ru.teamscore.sportsrental.model.Inventory;
import ru.teamscore.sportsrental.repository.InventoryRepository;
import ru.teamscore.sportsrental.repository.RentalItemRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class InventoryServiceTest {

    @Mock
    private InventoryRepository inventoryRepository;

    @Mock
    private RentalItemRepository rentalItemRepository;

    @InjectMocks
    private InventoryService inventoryService;

    private Inventory testInventory;
    private InventoryDTO testInventoryDTO;

    @BeforeEach
    void setUp() {
        testInventory = new Inventory();
        testInventory.setId(1L);
        testInventory.setInventoryNumber("TEST-001");
        testInventory.setName("Test Equipment");
        testInventory.setCategory("Test Category");
        testInventory.setAccountingCost(new BigDecimal("1000.00"));
        testInventory.setRentalCostPerHour(new BigDecimal("100.00"));
        testInventory.setWrittenOff(false);

        testInventoryDTO = new InventoryDTO();
        testInventoryDTO.setInventoryNumber("TEST-001");
        testInventoryDTO.setName("Test Equipment");
        testInventoryDTO.setCategory("Test Category");
        testInventoryDTO.setAccountingCost(new BigDecimal("1000.00"));
        testInventoryDTO.setRentalCostPerHour(new BigDecimal("100.00"));
        testInventoryDTO.setWrittenOff(false);
    }

    @Test
    void testGetAvailableInventory() {
        when(inventoryRepository.findAvailableForRental())
                .thenReturn(Collections.singletonList(testInventory));

        List<InventoryDTO> result = inventoryService.getAvailableInventory();

        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals("TEST-001", result.get(0).getInventoryNumber());
        verify(inventoryRepository).findAvailableForRental();
    }

    @Test
    void testGetAvailableInventoryByCategory() {
        when(inventoryRepository.findAvailableByCategory("Test Category"))
                .thenReturn(Collections.singletonList(testInventory));

        List<InventoryDTO> result = inventoryService.getAvailableInventoryByCategory("Test Category");

        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals("Test Category", result.get(0).getCategory());
        verify(inventoryRepository).findAvailableByCategory("Test Category");
    }

    @Test
    void testGetInventoryById_Success() {
        when(inventoryRepository.findById(1L)).thenReturn(Optional.of(testInventory));

        InventoryDTO result = inventoryService.getInventoryById(1L);

        assertNotNull(result);
        assertEquals("TEST-001", result.getInventoryNumber());
        verify(inventoryRepository).findById(1L);
    }

    @Test
    void testGetInventoryById_NotFound() {
        when(inventoryRepository.findById(1L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> {
            inventoryService.getInventoryById(1L);
        });

        verify(inventoryRepository).findById(1L);
    }

    @Test
    void testCreateInventory_Success() {
        when(inventoryRepository.findByInventoryNumber("TEST-001")).thenReturn(Optional.empty());
        when(inventoryRepository.save(any(Inventory.class))).thenReturn(testInventory);

        InventoryDTO result = inventoryService.createInventory(testInventoryDTO);

        assertNotNull(result);
        assertEquals("TEST-001", result.getInventoryNumber());
        verify(inventoryRepository).findByInventoryNumber("TEST-001");
        verify(inventoryRepository).save(any(Inventory.class));
    }

    @Test
    void testCreateInventory_DuplicateInventoryNumber() {
        when(inventoryRepository.findByInventoryNumber("TEST-001"))
                .thenReturn(Optional.of(testInventory));

        assertThrows(BusinessException.class, () -> {
            inventoryService.createInventory(testInventoryDTO);
        });

        verify(inventoryRepository).findByInventoryNumber("TEST-001");
        verify(inventoryRepository, never()).save(any(Inventory.class));
    }

    @Test
    void testUpdateInventory_Success() {
        testInventoryDTO.setId(1L);
        when(inventoryRepository.findById(1L)).thenReturn(Optional.of(testInventory));
        when(inventoryRepository.findByInventoryNumber("TEST-001"))
                .thenReturn(Optional.of(testInventory));
        when(inventoryRepository.save(any(Inventory.class))).thenReturn(testInventory);

        InventoryDTO result = inventoryService.updateInventory(1L, testInventoryDTO);

        assertNotNull(result);
        verify(inventoryRepository).findById(1L);
        verify(inventoryRepository).save(any(Inventory.class));
    }

    @Test
    void testUpdateInventory_NotFound() {
        testInventoryDTO.setId(1L);
        when(inventoryRepository.findById(1L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> {
            inventoryService.updateInventory(1L, testInventoryDTO);
        });

        verify(inventoryRepository).findById(1L);
        verify(inventoryRepository, never()).save(any(Inventory.class));
    }

    @Test
    void testUpdateInventory_DuplicateInventoryNumber() {
        InventoryDTO updatedDTO = new InventoryDTO();
        updatedDTO.setId(1L);
        updatedDTO.setInventoryNumber("TEST-002");

        Inventory existingInventory = new Inventory();
        existingInventory.setId(1L);
        existingInventory.setInventoryNumber("TEST-001");

        Inventory anotherInventory = new Inventory();
        anotherInventory.setId(2L);
        anotherInventory.setInventoryNumber("TEST-002");

        when(inventoryRepository.findById(1L)).thenReturn(Optional.of(existingInventory));
        when(inventoryRepository.findByInventoryNumber("TEST-002"))
                .thenReturn(Optional.of(anotherInventory));

        assertThrows(BusinessException.class, () -> {
            inventoryService.updateInventory(1L, updatedDTO);
        });

        verify(inventoryRepository).findById(1L);
        verify(inventoryRepository).findByInventoryNumber("TEST-002");
        verify(inventoryRepository, never()).save(any(Inventory.class));
    }

    @Test
    void testDeleteInventory_Success() {
        when(inventoryRepository.findById(1L)).thenReturn(Optional.of(testInventory));
        when(inventoryRepository.countRentalsByInventoryId(1L)).thenReturn(0L);

        inventoryService.deleteInventory(1L);

        verify(inventoryRepository).findById(1L);
        verify(inventoryRepository).countRentalsByInventoryId(1L);
        verify(inventoryRepository).delete(testInventory);
    }

    @Test
    void testDeleteInventory_HasRentals() {
        when(inventoryRepository.findById(1L)).thenReturn(Optional.of(testInventory));
        when(inventoryRepository.countRentalsByInventoryId(1L)).thenReturn(1L);

        assertThrows(BusinessException.class, () -> {
            inventoryService.deleteInventory(1L);
        });

        verify(inventoryRepository).findById(1L);
        verify(inventoryRepository).countRentalsByInventoryId(1L);
        verify(inventoryRepository, never()).delete(any(Inventory.class));
    }

    @Test
    void testWriteOffInventory_Success() {
        when(inventoryRepository.findById(1L)).thenReturn(Optional.of(testInventory));
        when(rentalItemRepository.findActiveByInventoryId(1L))
                .thenReturn(Collections.emptyList());
        when(inventoryRepository.save(any(Inventory.class))).thenReturn(testInventory);

        inventoryService.writeOffInventory(1L);

        assertTrue(testInventory.getWrittenOff());
        verify(inventoryRepository).findById(1L);
        verify(rentalItemRepository).findActiveByInventoryId(1L);
        verify(inventoryRepository).save(testInventory);
    }

    @Test
    void testWriteOffInventory_ActiveRental() {
        when(inventoryRepository.findById(1L)).thenReturn(Optional.of(testInventory));
        when(rentalItemRepository.findActiveByInventoryId(1L))
                .thenReturn(Collections.singletonList(null)); // Has active rental

        assertThrows(BusinessException.class, () -> {
            inventoryService.writeOffInventory(1L);
        });

        verify(inventoryRepository).findById(1L);
        verify(rentalItemRepository).findActiveByInventoryId(1L);
        verify(inventoryRepository, never()).save(any(Inventory.class));
    }
}
