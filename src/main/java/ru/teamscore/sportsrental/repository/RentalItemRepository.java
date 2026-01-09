package ru.teamscore.sportsrental.repository;

import ru.teamscore.sportsrental.model.RentalItem;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface RentalItemRepository extends JpaRepository<RentalItem, Long> {

    @Query("SELECT ri FROM RentalItem ri WHERE ri.rental.id = :rentalId")
    List<RentalItem> findByRentalId(Long rentalId);

    @Query("SELECT ri FROM RentalItem ri WHERE ri.inventory.id = :inventoryId " +
           "AND ri.rental.returnDateTime IS NULL")
    List<RentalItem> findActiveByInventoryId(Long inventoryId);
}
