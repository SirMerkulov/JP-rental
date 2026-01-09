package ru.teamscore.sportsrental.repository;

import ru.teamscore.sportsrental.model.Rental;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface RentalRepository extends JpaRepository<Rental, Long> {

    @Query("SELECT r FROM Rental r WHERE r.returnDateTime IS NULL ORDER BY r.issueDateTime ASC")
    List<Rental> findAllIssuedOrderByIssueDateTime();

    @Query("SELECT DISTINCT r FROM Rental r " +
           "JOIN r.rentalItems ri " +
           "JOIN ri.inventory i " +
           "WHERE r.returnDateTime IS NULL " +
           "AND i.writtenOff = false " +
           "ORDER BY r.issueDateTime ASC")
    List<Rental> findOverdueNotWrittenOff();

    @Query("SELECT r FROM Rental r " +
           "WHERE r.returnDateTime IS NOT NULL " +
           "AND r.returnDateTime >= :startDate " +
           "AND r.returnDateTime < :endDate " +
           "ORDER BY r.returnDateTime")
    List<Rental> findCompletedInPeriod(LocalDateTime startDate, LocalDateTime endDate);

    @Query("SELECT r FROM Rental r " +
           "WHERE DATE(r.issueDateTime) = DATE(:date) " +
           "AND r.returnDateTime IS NOT NULL")
    List<Rental> findCompletedByDate(LocalDateTime date);
}
