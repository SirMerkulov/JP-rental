package ru.teamscore.sportsrental.service;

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
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class RentalServiceTest {

    @Mock
    private RentalRepository rentalRepository;

    @Mock
    private InventoryRepository inventoryRepository;

    @Mock
    private RentalItemRepository rentalItemRepository;

    @Mock
    private InventoryService inventoryService;

    @InjectMocks
    private RentalService rentalService;

    private Inventory testInventory1;
    private Inventory testInventory2;
    private Rental testRental;
    private CreateRentalRequestDTO createRequest;

    @BeforeEach
    void setUp() {
        testInventory1 = new Inventory();
        testInventory1.setId(1L);
        testInventory1.setInventoryNumber("TEST-001");
        testInventory1.setName("Test Equipment 1");
        testInventory1.setCategory("Test Category");
        testInventory1.setAccountingCost(new BigDecimal("1000.00"));
        testInventory1.setRentalCostPerHour(new BigDecimal("100.00"));
        testInventory1.setWrittenOff(false);

        testInventory2 = new Inventory();
        testInventory2.setId(2L);
        testInventory2.setInventoryNumber("TEST-002");
        testInventory2.setName("Test Equipment 2");
        testInventory2.setCategory("Test Category");
        testInventory2.setAccountingCost(new BigDecimal("1500.00"));
        testInventory2.setRentalCostPerHour(new BigDecimal("150.00"));
        testInventory2.setWrittenOff(false);

        testRental = new Rental();
        testRental.setId(1L);
        testRental.setIssueDateTime(LocalDateTime.now().minusHours(5));
        testRental.setHoursIssued(2);
        testRental.setClientContacts("Test Client, +7-900-123-45-67");
        testRental.setTotalCost(new BigDecimal("500.00"));
        testRental.setReturnDateTime(null);
        testRental.setRentalItems(new ArrayList<>());

        createRequest = new CreateRentalRequestDTO();
        createRequest.setHoursIssued(2);
        createRequest.setClientContacts("Test Client, +7-900-123-45-67");
        createRequest.setInventoryIds(List.of(1L, 2L));
    }

    @Test
    void testCreateRental_Success() {
        when(inventoryService.findById(1L)).thenReturn(testInventory1);
        when(inventoryService.findById(2L)).thenReturn(testInventory2);
        when(rentalItemRepository.findActiveByInventoryId(1L))
                .thenReturn(Collections.emptyList());
        when(rentalItemRepository.findActiveByInventoryId(2L))
                .thenReturn(Collections.emptyList());
        when(rentalRepository.save(any(Rental.class))).thenAnswer(invocation -> {
            Rental rental = invocation.getArgument(0);
            rental.setId(1L);
            return rental;
        });

        RentalDTO result = rentalService.createRental(createRequest);

        assertNotNull(result);
        assertEquals(2, result.getHoursIssued());
        assertEquals("Test Client, +7-900-123-45-67", result.getClientContacts());
        assertEquals(new BigDecimal("500.00"), result.getTotalCost()); // (100 + 150) * 2 = 500
        assertNotNull(result.getIssueDateTime());
        assertNull(result.getReturnDateTime());

        verify(inventoryService, times(2)).findById(anyLong());
        verify(rentalItemRepository, times(2)).findActiveByInventoryId(anyLong());
        verify(rentalRepository, times(2)).save(any(Rental.class));
    }

    @Test
    void testCreateRental_InventoryWrittenOff() {
        testInventory1.setWrittenOff(true);
        when(inventoryService.findById(1L)).thenReturn(testInventory1);

        assertThrows(BusinessException.class, () -> {
            rentalService.createRental(createRequest);
        });

        verify(inventoryService).findById(1L);
        verify(rentalRepository, never()).save(any(Rental.class));
    }

    @Test
    void testCreateRental_InventoryAlreadyRented() {
        when(inventoryService.findById(1L)).thenReturn(testInventory1);
        when(rentalItemRepository.findActiveByInventoryId(1L))
                .thenReturn(Collections.singletonList(new RentalItem()));

        assertThrows(BusinessException.class, () -> {
            rentalService.createRental(createRequest);
        });

        verify(inventoryService).findById(1L);
        verify(rentalItemRepository).findActiveByInventoryId(1L);
        verify(rentalRepository, never()).save(any(Rental.class));
    }

    @Test
    void testGetIssuedRentals() {
        List<Rental> rentals = Collections.singletonList(testRental);
        when(rentalRepository.findAllIssuedOrderByIssueDateTime()).thenReturn(rentals);

        List<RentalDTO> result = rentalService.getIssuedRentals();

        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals(1L, result.get(0).getId());
        verify(rentalRepository).findAllIssuedOrderByIssueDateTime();
    }

    @Test
    void testReturnRental_Success() {
        when(rentalRepository.findById(1L)).thenReturn(Optional.of(testRental));
        when(rentalRepository.save(any(Rental.class))).thenReturn(testRental);

        RentalDTO result = rentalService.returnRental(1L);

        assertNotNull(result);
        assertNotNull(result.getReturnDateTime());
        verify(rentalRepository).findById(1L);
        verify(rentalRepository).save(any(Rental.class));
    }

    @Test
    void testReturnRental_NotFound() {
        when(rentalRepository.findById(1L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> {
            rentalService.returnRental(1L);
        });

        verify(rentalRepository).findById(1L);
        verify(rentalRepository, never()).save(any(Rental.class));
    }

    @Test
    void testReturnRental_AlreadyReturned() {
        testRental.setReturnDateTime(LocalDateTime.now());
        when(rentalRepository.findById(1L)).thenReturn(Optional.of(testRental));

        assertThrows(BusinessException.class, () -> {
            rentalService.returnRental(1L);
        });

        verify(rentalRepository).findById(1L);
        verify(rentalRepository, never()).save(any(Rental.class));
    }

    @Test
    void testGetOverdueRentals() {
        Rental overdueRental = new Rental();
        overdueRental.setId(1L);
        overdueRental.setIssueDateTime(LocalDateTime.now().minusDays(3));
        overdueRental.setHoursIssued(1);
        overdueRental.setClientContacts("Test Client, +7-900-123-45-67");
        overdueRental.setTotalCost(new BigDecimal("100.00"));
        overdueRental.setReturnDateTime(null);

        when(rentalRepository.findOverdueNotWrittenOff())
                .thenReturn(Collections.singletonList(overdueRental));

        List<OverdueRentalDTO> result = rentalService.getOverdueRentals();

        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals(1L, result.get(0).getRentalId());
        assertTrue(result.get(0).getOverdueHours() > 0);
        verify(rentalRepository).findOverdueNotWrittenOff();
    }

    @Test
    void testGetDailyRevenue() {
        LocalDate startDate = LocalDate.of(2024, 1, 15);
        LocalDate endDate = LocalDate.of(2024, 1, 17);

        Rental rental1 = new Rental();
        rental1.setReturnDateTime(LocalDateTime.of(2024, 1, 15, 12, 0));
        rental1.setTotalCost(new BigDecimal("1000.00"));

        Rental rental2 = new Rental();
        rental2.setReturnDateTime(LocalDateTime.of(2024, 1, 15, 14, 0));
        rental2.setTotalCost(new BigDecimal("500.00"));

        Rental rental3 = new Rental();
        rental3.setReturnDateTime(LocalDateTime.of(2024, 1, 16, 10, 0));
        rental3.setTotalCost(new BigDecimal("800.00"));

        when(rentalRepository.findCompletedInPeriod(any(LocalDateTime.class), any(LocalDateTime.class)))
                .thenReturn(List.of(rental1, rental2, rental3));

        List<DailyRevenueDTO> result = rentalService.getDailyRevenue(startDate, endDate);

        assertNotNull(result);
        assertEquals(2, result.size());
        DailyRevenueDTO day1 = result.stream()
                .filter(r -> r.getDate().equals(LocalDate.of(2024, 1, 15)))
                .findFirst()
                .orElse(null);
        assertNotNull(day1);
        assertEquals(new BigDecimal("1500.00"), day1.getTotalRevenue());

        verify(rentalRepository).findCompletedInPeriod(any(LocalDateTime.class), any(LocalDateTime.class));
    }
}
