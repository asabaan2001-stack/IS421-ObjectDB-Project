package com.katakeet.entity;

import java.util.ArrayList;
import java.util.List;
import javax.persistence.*;

/**
 * Supplier = شركة / مورد (hatchery that sells day-old chicks).
 */
@Entity
@NamedQueries({
    @NamedQuery(name = "Supplier.findAll",
                query = "SELECT s FROM Supplier s ORDER BY s.name"),
    @NamedQuery(name = "Supplier.findByMaxPrice",
                query = "SELECT s FROM Supplier s WHERE s.todayPrice <= :price ORDER BY s.todayPrice ASC")
})
public class Supplier {

    @Id
    @GeneratedValue
    private long id;

    @Column(nullable = false)
    private String name;

    /** Today's price per chick (سعر النهاردة). */
    private double todayPrice;

    /** Average chick weight in grams (الوزن). */
    private double weight;

    /** 1 supplier -> many batches. */
    @OneToMany(mappedBy = "supplier")
    private List<Batch> batches = new ArrayList<Batch>();

    public Supplier() {
    }

    public Supplier(String name, double todayPrice, double weight) {
        this.name = name;
        this.todayPrice = todayPrice;
        this.weight = weight;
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

    public double getTodayPrice() {
        return todayPrice;
    }

    public void setTodayPrice(double todayPrice) {
        this.todayPrice = todayPrice;
    }

    public double getWeight() {
        return weight;
    }

    public void setWeight(double weight) {
        this.weight = weight;
    }

    public List<Batch> getBatches() {
        return batches;
    }

    @Override
    public String toString() {
        return name;
    }
}
