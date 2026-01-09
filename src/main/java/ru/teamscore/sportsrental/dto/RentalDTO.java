package ru.teamscore.sportsrental.dto;

import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public class RentalDTO {

    private Long id;

    @NotNull(message = "Дата и время выдачи не могут быть null")
    private LocalDateTime issueDateTime;

    @NotNull(message = "Количество часов выдачи не может быть null")
    @Min(value = 1, message = "Количество часов должно быть минимум 1")
    private Integer hoursIssued;

    private LocalDateTime returnDateTime;

    @NotBlank(message = "Контакты клиента не могут быть пустыми")
    private String clientContacts;

    @NotNull(message = "Суммарная стоимость не может быть null")
    @DecimalMin(value = "0.0", inclusive = true, message = "Суммарная стоимость не может быть отрицательной")
    private BigDecimal totalCost;

    @NotEmpty(message = "Список инвентаря не может быть пустым")
    private List<Long> inventoryIds;

    private Boolean isOverdue;
    private Long overdueHours;

    public RentalDTO() {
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

    public List<Long> getInventoryIds() {
        return inventoryIds;
    }

    public void setInventoryIds(List<Long> inventoryIds) {
        this.inventoryIds = inventoryIds;
    }

    public Boolean getIsOverdue() {
        return isOverdue;
    }

    public void setIsOverdue(Boolean isOverdue) {
        this.isOverdue = isOverdue;
    }

    public Long getOverdueHours() {
        return overdueHours;
    }

    public void setOverdueHours(Long overdueHours) {
        this.overdueHours = overdueHours;
    }
}
