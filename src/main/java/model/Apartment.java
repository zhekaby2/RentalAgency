package model;

import java.math.BigDecimal;

public class Apartment {
    private int id;
    private int ownerId;
    private String address;
    private int rooms;
    private BigDecimal pricePerDay;
    private BigDecimal pricePerMonth;
    private ApartmentStatus status;

    public Apartment() {
    }

    public Apartment(int ownerId, String address, int rooms, BigDecimal pricePerDay, BigDecimal pricePerMonth, ApartmentStatus status) {
        this.ownerId = ownerId;
        this.address = address;
        this.rooms = rooms;
        this.pricePerDay = pricePerDay;
        this.pricePerMonth = pricePerMonth;
        this.status = status;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public int getOwnerId() { return ownerId; }
    public void setOwnerId(int ownerId) { this.ownerId = ownerId; }

    public String getAddress() { return address; }
    public void setAddress(String address) { this.address = address; }

    public int getRooms() { return rooms; }
    public void setRooms(int rooms) { this.rooms = rooms; }

    public BigDecimal getPricePerDay() { return pricePerDay; }
    public void setPricePerDay(BigDecimal pricePerDay) { this.pricePerDay = pricePerDay; }

    public BigDecimal getPricePerMonth() { return pricePerMonth; }
    public void setPricePerMonth(BigDecimal pricePerMonth) { this.pricePerMonth = pricePerMonth; }

    public ApartmentStatus getStatus() { return status; }
    public void setStatus(ApartmentStatus status) { this.status = status; }

    @Override
    public String toString() {
        return "Apartment{id=" + id + ", address='" + address + "', pricePerDay=" + pricePerDay
                + ", pricePerMonth=" + pricePerMonth + ", status=" + status + "}";
    }
}
