package com.katakeet.entity;

import java.util.ArrayList;
import java.util.List;
import javax.persistence.*;

/**
 * Customer = عميل (poultry farm owner / trader who buys chicks).
 */
@Entity
@NamedQueries({
    @NamedQuery(name = "Customer.findAll",
                query = "SELECT c FROM Customer c ORDER BY c.name"),
    @NamedQuery(name = "Customer.findByGovernorate",
                query = "SELECT c FROM Customer c WHERE c.governorate = :gov ORDER BY c.name")
})
public class Customer {

    @Id
    @GeneratedValue
    private long id;

    @Column(nullable = false)
    private String name;

    private String phone;

    private String governorate;

    /** Minimum quantity the customer accepts in one deal (أقل كمية). */
    private int minQuantity;

    /** 1 customer -> many batches. */
    @OneToMany(mappedBy = "customer")
    private List<Batch> batches = new ArrayList<Batch>();

    /** 1 customer -> many payments. */
    @OneToMany(mappedBy = "customer")
    private List<Payment> payments = new ArrayList<Payment>();

    /** Many customers <-> many suppliers (preferred suppliers of a customer). */
    @ManyToMany
    private List<Supplier> preferredSuppliers = new ArrayList<Supplier>();

    public Customer() {
    }

    public Customer(String name, String phone, String governorate, int minQuantity) {
        this.name = name;
        this.phone = phone;
        this.governorate = governorate;
        this.minQuantity = minQuantity;
    }

    public long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public String getGovernorate() {
        return governorate;
    }

    public void setGovernorate(String governorate) {
        this.governorate = governorate;
    }

    public int getMinQuantity() {
        return minQuantity;
    }

    public void setMinQuantity(int minQuantity) {
        this.minQuantity = minQuantity;
    }

    public List<Batch> getBatches() {
        return batches;
    }

    public List<Payment> getPayments() {
        return payments;
    }

    public List<Supplier> getPreferredSuppliers() {
        return preferredSuppliers;
    }

    public void addPreferredSupplier(Supplier supplier) {
        if (!preferredSuppliers.contains(supplier)) {
            preferredSuppliers.add(supplier);
        }
    }

    @Override
    public String toString() {
        return name + " - " + governorate;
    }
}
