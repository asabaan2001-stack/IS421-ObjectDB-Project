package com.chickdist.entity;

import java.time.LocalDate;
import javax.persistence.*;

/**
 * Batch = one purchase of chicks from a supplier, sold to one customer.
 */
@Entity
@NamedQueries({
    @NamedQuery(name = "Batch.findAll",
                query = "SELECT b FROM Batch b ORDER BY b.date DESC"),
    @NamedQuery(name = "Batch.findBetweenDates",
                query = "SELECT b FROM Batch b WHERE b.date BETWEEN :from AND :to ORDER BY b.date DESC")
})
public class Batch {

    @Id
    @GeneratedValue
    private long id;

    @Column(nullable = false)
    private LocalDate date;

    /** Number of chicks in the batch. */
    private int quantity;

    /** Selling price per chick. */
    private double sellPrice;

    /** Buying price per chick. */
    private double buyPrice;

    /** Many batches -> one customer. */
    @ManyToOne
    private Customer customer;

    /** Many batches -> one supplier. */
    @ManyToOne
    private Supplier supplier;

    public Batch() {
    }

    public Batch(LocalDate date, int quantity, double sellPrice, double buyPrice) {
        this.date = date;
        this.quantity = quantity;
        this.sellPrice = sellPrice;
        this.buyPrice = buyPrice;
    }

    public long getId() {
        return id;
    }

    public LocalDate getDate() {
        return date;
    }

    public void setDate(LocalDate date) {
        this.date = date;
    }

    public int getQuantity() {
        return quantity;
    }

    public void setQuantity(int quantity) {
        this.quantity = quantity;
    }

    public double getSellPrice() {
        return sellPrice;
    }

    public void setSellPrice(double sellPrice) {
        this.sellPrice = sellPrice;
    }

    public double getBuyPrice() {
        return buyPrice;
    }

    public void setBuyPrice(double buyPrice) {
        this.buyPrice = buyPrice;
    }

    public Customer getCustomer() {
        return customer;
    }

    public void setCustomer(Customer customer) {
        this.customer = customer;
        if (customer != null && !customer.getBatches().contains(this)) {
            customer.getBatches().add(this);
        }
    }

    public Supplier getSupplier() {
        return supplier;
    }

    public void setSupplier(Supplier supplier) {
        this.supplier = supplier;
        if (supplier != null && !supplier.getBatches().contains(this)) {
            supplier.getBatches().add(this);
        }
    }

    /** Profit of this batch = (sell - buy) * quantity. */
    public double getProfit() {
        return (sellPrice - buyPrice) * quantity;
    }

    /** Total value sold = sellPrice * quantity. */
    public double getTotalSell() {
        return sellPrice * quantity;
    }

    @Override
    public String toString() {
        return "Batch#" + id + " " + date + " qty=" + quantity;
    }
}
