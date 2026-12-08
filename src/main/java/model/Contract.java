package model;

import java.math.BigDecimal;
import java.time.LocalDate;

public class Contract {
    private int id;
    private int apartmentId;
    private String clientName;
    private LocalDate startDate;
    private LocalDate endDate;
    private BigDecimal totalPrice;
    private ContractStatus status;

    public Contract() {}

    public Contract(int apartmentId, String clientName, LocalDate startDate, LocalDate endDate, BigDecimal totalPrice, ContractStatus status) {
        this.apartmentId = apartmentId;
        this.clientName = clientName;
        this.startDate = startDate;
        this.endDate = endDate;
        this.totalPrice = totalPrice;
        this.status = status;
    }

    // Геттеры и сеттеры
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public int getApartmentId() { return apartmentId; }
    public void setApartmentId(int apartmentId) { this.apartmentId = apartmentId; }
    public String getClientName() { return clientName; }
    public void setClientName(String clientName) { this.clientName = clientName; }
    public LocalDate getStartDate() { return startDate; }
    public void setStartDate(LocalDate startDate) { this.startDate = startDate; }
    public LocalDate getEndDate() { return endDate; }
    public void setEndDate(LocalDate endDate) { this.endDate = endDate; }
    public BigDecimal getTotalPrice() { return totalPrice; }
    public void setTotalPrice(BigDecimal totalPrice) { this.totalPrice = totalPrice; }
    public ContractStatus getStatus() { return status; }
    public void setStatus(ContractStatus status) { this.status = status; }
}
