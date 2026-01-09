package ru.teamscore.sportsrental.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;

@Entity
@Table(name = "inventory")
public class Inventory {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "inventory_number", unique = true, nullable = false, length = 100)
    @NotBlank(message = "Инвентарный номер не может быть пустым")
    @Pattern(regexp = "^[a-zA-Zа-яА-Я0-9.\\-]+$", message = "Инвентарный номер может содержать только буквы, цифры, точки и дефисы")
    private String inventoryNumber;

    @Column(name = "name", nullable = false, length = 255)
    @NotBlank(message = "Название не может быть пустым")
    private String name;

    @Column(name = "category", nullable = false, length = 100)
    @NotBlank(message = "Категория не может быть пустой")
    private String category;

    @Column(name = "accounting_cost", nullable = false, precision = 10, scale = 2)
    @NotNull(message = "Учетная стоимость не может быть null")
    @DecimalMin(value = "0.0", inclusive = false, message = "Учетная стоимость должна быть больше 0")
    private BigDecimal accountingCost;

    @Column(name = "rental_cost_per_hour", nullable = false, precision = 10, scale = 2)
    @NotNull(message = "Стоимость проката в час не может быть null")
    @DecimalMin(value = "0.0", inclusive = false, message = "Стоимость проката в час должна быть больше 0")
    private BigDecimal rentalCostPerHour;

    @Column(name = "written_off", nullable = false)
    private Boolean writtenOff = false;

    public Inventory() {
    }

    public Inventory(String inventoryNumber, String name, String category, 
                    BigDecimal accountingCost, BigDecimal rentalCostPerHour) {
        this.inventoryNumber = inventoryNumber;
        this.name = name;
        this.category = category;
        this.accountingCost = accountingCost;
        this.rentalCostPerHour = rentalCostPerHour;
        this.writtenOff = false;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getInventoryNumber() {
        return inventoryNumber;
    }

    public void setInventoryNumber(String inventoryNumber) {
        this.inventoryNumber = inventoryNumber;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public BigDecimal getAccountingCost() {
        return accountingCost;
    }

    public void setAccountingCost(BigDecimal accountingCost) {
        this.accountingCost = accountingCost;
    }

    public BigDecimal getRentalCostPerHour() {
        return rentalCostPerHour;
    }

    public void setRentalCostPerHour(BigDecimal rentalCostPerHour) {
        this.rentalCostPerHour = rentalCostPerHour;
    }

    public Boolean getWrittenOff() {
        return writtenOff;
    }

    public void setWrittenOff(Boolean writtenOff) {
        this.writtenOff = writtenOff;
    }
}
