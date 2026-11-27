package org.example.entities;

import org.example.enums.PricingType;

import java.time.LocalDateTime;

public class Ticket {
    Floor floor;
    Spot spot;
    PricingType pricingType;
    LocalDateTime entryTime;
    LocalDateTime exitTime;
    Integer price;

    public Ticket() {

    }

    public void setFloor(Floor floor) {
        this.floor = floor;
    }

    public Floor getFloor() {
        return this.floor;
    }

    public void setSpot(Spot spot) {
        this.spot = spot;
    }

    public Spot getSpot() {
        return this.spot;
    }

    public void setPricingType(PricingType pricingType) {
        this.pricingType = pricingType;
    }

    public PricingType getPricingType() {
        return this.pricingType;
    }

    public void setEntryTime(LocalDateTime entryTime) {
        this.entryTime = entryTime;
    }

    public LocalDateTime getEntryTime() {
        return this.entryTime;
    }

    public void setExitTime(LocalDateTime exitTime) {
        this.exitTime = exitTime;
    }

    public LocalDateTime getExitTime() {
        return this.exitTime;
    }

    public void setPrice(Integer price) {
        this.price = price;
    }

    public Integer getPrice() {
        return this.price;
    }
}
