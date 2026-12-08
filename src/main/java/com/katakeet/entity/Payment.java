package com.katakeet.entity;

import java.time.LocalDate;
import javax.persistence.*;

/**
 * Payment = دفعة فلوس (deposit or settlement paid by a customer).
 */
@Entity
@NamedQueries({
    @NamedQuery(name = "Payment.findAll",
                query = "SELECT p FROM Payment p ORDER BY p.date DESC"),
    @NamedQuery(name = "Payment.findByCustomer",
                query = "SELECT p FROM Payment p WHERE p.customer.id = :customerId ORDER BY p.date DESC")
})
public class Payment {

    @Id
    @GeneratedValue
    private long id;

    @Column(nullable = false)
    private LocalDate date;

    private double amount;

    @Enumerated(EnumType.STRING)
    private PaymentType type;

    /** Many payments -> one customer. */
    @ManyToOne
    private Customer customer;

    /** Many payments -> one batch (may be null for a general settlement). */
    @ManyToOne
    private Batch batch;

    public Payment() {
    }

    public Payment(LocalDate date, double amount, PaymentType type) {
        this.date = date;
        this.amount = amount;
        this.type = type;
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

    public double getAmount() {
        return amount;
    }

    public void setAmount(double amount) {
        this.amount = amount;
    }

    public PaymentType getType() {
        return type;
    }

    public void setType(PaymentType type) {
        this.type = type;
    }

    public Customer getCustomer() {
        return customer;
    }

    public void setCustomer(Customer customer) {
        this.customer = customer;
        if (customer != null && !customer.getPayments().contains(this)) {
            customer.getPayments().add(this);
        }
    }

    public Batch getBatch() {
        return batch;
    }

    public void setBatch(Batch batch) {
        this.batch = batch;
        if (batch != null && !batch.getPayments().contains(this)) {
            batch.getPayments().add(this);
        }
    }

    @Override
    public String toString() {
        return "Payment#" + id + " " + date + " " + amount + " (" + type + ")";
    }
}
