package com.chickdist.entity;

import java.util.ArrayList;
import java.util.List;
import javax.persistence.*;

/**
 * Customer = the farm owner or trader who buys chicks.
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

    /** Minimum quantity the customer accepts in one deal. */
    private int minQuantity;

    /** 1 customer -> many batches. */
    @OneToMany(mappedBy = "customer")
    private List<Batch> batches = new ArrayList<Batch>();

    /** Many customers <-> many suppliers (the suppliers a customer prefers). */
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

    public List<Supplier> getPreferredSuppliers() {
        return preferredSuppliers;
    }

    public void addPreferredSupplier(Supplier supplier) {
        if (supplier != null && !preferredSuppliers.contains(supplier)) {
            preferredSuppliers.add(supplier);
        }
    }

    @Override
    public String toString() {
        return name + " - " + governorate;
    }
}
