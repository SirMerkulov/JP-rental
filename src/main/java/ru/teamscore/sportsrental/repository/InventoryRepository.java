package ru.teamscore.sportsrental.repository;

import ru.teamscore.sportsrental.model.Inventory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface InventoryRepository extends JpaRepository<Inventory, Long> {

    Optional<Inventory> findByInventoryNumber(String inventoryNumber);

    @Query("SELECT i FROM Inventory i WHERE i.writtenOff = false " +
           "AND i.id NOT IN (SELECT DISTINCT ri.inventory.id FROM RentalItem ri " +
           "JOIN ri.rental r WHERE r.returnDateTime IS NULL)")
    List<Inventory> findAvailableForRental();

    @Query("SELECT i FROM Inventory i WHERE i.category = :category " +
           "AND i.writtenOff = false " +
           "AND i.id NOT IN (SELECT DISTINCT ri.inventory.id FROM RentalItem ri " +
           "JOIN ri.rental r WHERE r.returnDateTime IS NULL)")
    List<Inventory> findAvailableByCategory(String category);

    @Query("SELECT i FROM Inventory i WHERE i.writtenOff = false")
    List<Inventory> findAllNotWrittenOff();

    @Query("SELECT COUNT(ri) FROM RentalItem ri WHERE ri.inventory.id = :inventoryId")
    long countRentalsByInventoryId(Long inventoryId);
}
