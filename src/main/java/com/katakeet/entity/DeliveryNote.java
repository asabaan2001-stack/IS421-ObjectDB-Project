package com.katakeet.entity;

import javax.persistence.*;

/**
 * DeliveryNote = وصل التسليم (driver name, car plate, whether it arrived).
 * One delivery note belongs to exactly one batch.
 */
@Entity
public class DeliveryNote {

    @Id
    @GeneratedValue
    private long id;

    private String driverName;

    private String plateNumber;

    private boolean delivered;

    /** The other side of the 1:1 relation, owned by Batch. */
    @OneToOne(mappedBy = "deliveryNote")
    private Batch batch;

    public DeliveryNote() {
    }

    public DeliveryNote(String driverName, String plateNumber, boolean delivered) {
        this.driverName = driverName;
        this.plateNumber = plateNumber;
        this.delivered = delivered;
    }

    public long getId() {
        return id;
    }

    public String getDriverName() {
        return driverName;
    }

    public void setDriverName(String driverName) {
        this.driverName = driverName;
    }

    public String getPlateNumber() {
        return plateNumber;
    }

    public void setPlateNumber(String plateNumber) {
        this.plateNumber = plateNumber;
    }

    public boolean isDelivered() {
        return delivered;
    }

    public void setDelivered(boolean delivered) {
        this.delivered = delivered;
    }

    public Batch getBatch() {
        return batch;
    }

    public void setBatch(Batch batch) {
        this.batch = batch;
    }

    @Override
    public String toString() {
        return "Driver: " + driverName + ", plate: " + plateNumber + (delivered ? " (delivered)" : " (not delivered)");
    }
}
