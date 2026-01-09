package ru.teamscore.sportsrental.dto;

import jakarta.validation.constraints.*;
import java.util.List;

public class CreateRentalRequestDTO {

    @NotNull(message = "Количество часов выдачи не может быть null")
    @Min(value = 1, message = "Количество часов должно быть минимум 1")
    private Integer hoursIssued;

    @NotBlank(message = "Контакты клиента не могут быть пустыми")
    private String clientContacts;

    @NotEmpty(message = "Список инвентаря не может быть пустым")
    private List<Long> inventoryIds;

    public CreateRentalRequestDTO() {
    }

    public CreateRentalRequestDTO(Integer hoursIssued, String clientContacts, List<Long> inventoryIds) {
        this.hoursIssued = hoursIssued;
        this.clientContacts = clientContacts;
        this.inventoryIds = inventoryIds;
    }

    public Integer getHoursIssued() {
        return hoursIssued;
    }

    public void setHoursIssued(Integer hoursIssued) {
        this.hoursIssued = hoursIssued;
    }

    public String getClientContacts() {
        return clientContacts;
    }

    public void setClientContacts(String clientContacts) {
        this.clientContacts = clientContacts;
    }

    public List<Long> getInventoryIds() {
        return inventoryIds;
    }

    public void setInventoryIds(List<Long> inventoryIds) {
        this.inventoryIds = inventoryIds;
    }
}
