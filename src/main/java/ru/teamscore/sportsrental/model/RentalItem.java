package ru.teamscore.sportsrental.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;

@Entity
@Table(name = "rental_item")
public class RentalItem {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "rental_id", nullable = false)
    @NotNull
    private Rental rental;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "inventory_id", nullable = false)
    @NotNull
    private Inventory inventory;

    @Column(name = "rental_cost_at_issue", nullable = false, precision = 10, scale = 2)
    @NotNull(message = "Стоимость проката на момент выдачи не может быть null")
    private BigDecimal rentalCostAtIssue;

    public RentalItem() {
    }

    public RentalItem(Rental rental, Inventory inventory, BigDecimal rentalCostAtIssue) {
        this.rental = rental;
        this.inventory = inventory;
        this.rentalCostAtIssue = rentalCostAtIssue;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Rental getRental() {
        return rental;
    }

    public void setRental(Rental rental) {
        this.rental = rental;
    }

    public Inventory getInventory() {
        return inventory;
    }

    public void setInventory(Inventory inventory) {
        this.inventory = inventory;
    }

    public BigDecimal getRentalCostAtIssue() {
        return rentalCostAtIssue;
    }

    public void setRentalCostAtIssue(BigDecimal rentalCostAtIssue) {
        this.rentalCostAtIssue = rentalCostAtIssue;
    }
}
