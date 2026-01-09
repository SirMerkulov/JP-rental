package ru.teamscore.sportsrental.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "rental")
public class Rental {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "issue_date_time", nullable = false)
    @NotNull(message = "Дата и время выдачи не могут быть null")
    private LocalDateTime issueDateTime;

    @Column(name = "hours_issued", nullable = false)
    @NotNull(message = "Количество часов выдачи не может быть null")
    @Min(value = 1, message = "Количество часов должно быть минимум 1")
    private Integer hoursIssued;

    @Column(name = "return_date_time")
    private LocalDateTime returnDateTime;

    @Column(name = "client_contacts", nullable = false, length = 255)
    @NotBlank(message = "Контакты клиента не могут быть пустыми")
    private String clientContacts;

    @Column(name = "total_cost", nullable = false, precision = 10, scale = 2)
    @NotNull(message = "Суммарная стоимость не может быть null")
    @DecimalMin(value = "0.0", inclusive = true, message = "Суммарная стоимость не может быть отрицательной")
    private BigDecimal totalCost;

    @OneToMany(mappedBy = "rental", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<RentalItem> rentalItems = new ArrayList<>();

    public Rental() {
    }

    public Rental(LocalDateTime issueDateTime, Integer hoursIssued, 
                 String clientContacts, BigDecimal totalCost) {
        this.issueDateTime = issueDateTime;
        this.hoursIssued = hoursIssued;
        this.clientContacts = clientContacts;
        this.totalCost = totalCost;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public LocalDateTime getIssueDateTime() {
        return issueDateTime;
    }

    public void setIssueDateTime(LocalDateTime issueDateTime) {
        this.issueDateTime = issueDateTime;
    }

    public Integer getHoursIssued() {
        return hoursIssued;
    }

    public void setHoursIssued(Integer hoursIssued) {
        this.hoursIssued = hoursIssued;
    }

    public LocalDateTime getReturnDateTime() {
        return returnDateTime;
    }

    public void setReturnDateTime(LocalDateTime returnDateTime) {
        this.returnDateTime = returnDateTime;
    }

    public String getClientContacts() {
        return clientContacts;
    }

    public void setClientContacts(String clientContacts) {
        this.clientContacts = clientContacts;
    }

    public BigDecimal getTotalCost() {
        return totalCost;
    }

    public void setTotalCost(BigDecimal totalCost) {
        this.totalCost = totalCost;
    }

    public List<RentalItem> getRentalItems() {
        return rentalItems;
    }

    public void setRentalItems(List<RentalItem> rentalItems) {
        this.rentalItems = rentalItems;
    }

    public boolean isReturned() {
        return returnDateTime != null;
    }

    public boolean isOverdue() {
        if (isReturned()) {
            return false;
        }
        LocalDateTime expectedReturnDateTime = issueDateTime.plusHours(hoursIssued);
        return LocalDateTime.now().isAfter(expectedReturnDateTime);
    }

    public long getOverdueHours() {
        if (!isOverdue()) {
            return 0;
        }
        LocalDateTime expectedReturnDateTime = issueDateTime.plusHours(hoursIssued);
        return java.time.Duration.between(expectedReturnDateTime, LocalDateTime.now()).toHours();
    }
}
