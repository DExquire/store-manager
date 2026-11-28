package com.portfolio.store.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;

@Entity
@Table(name = "stores")
public class Store {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank
    private String name;
    @NotBlank
    private String city;
    private String address;
    private String manager;

    @Enumerated(EnumType.STRING)
    private Status status = Status.OPEN;

    @PositiveOrZero
    private int employees;
    @PositiveOrZero
    private BigDecimal monthlyRevenue = BigDecimal.ZERO;

    public enum Status { OPEN, CLOSED, REMODELING }

    public Store() {}
    public Store(String name, String city, String address, String manager, Status status, int employees, BigDecimal monthlyRevenue) {
        this.name = name; this.city = city; this.address = address; this.manager = manager;
        this.status = status; this.employees = employees; this.monthlyRevenue = monthlyRevenue;
    }
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getCity() { return city; }
    public void setCity(String city) { this.city = city; }
    public String getAddress() { return address; }
    public void setAddress(String address) { this.address = address; }
    public String getManager() { return manager; }
    public void setManager(String manager) { this.manager = manager; }
    public Status getStatus() { return status; }
    public void setStatus(Status status) { this.status = status; }
    public int getEmployees() { return employees; }
    public void setEmployees(int employees) { this.employees = employees; }
    public BigDecimal getMonthlyRevenue() { return monthlyRevenue; }
    public void setMonthlyRevenue(BigDecimal monthlyRevenue) { this.monthlyRevenue = monthlyRevenue; }
}
