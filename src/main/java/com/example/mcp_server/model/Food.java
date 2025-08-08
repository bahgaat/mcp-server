package com.example.mcp_server.model;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.Data;

@Entity
@Table(name = "foods")
@Data
public class Food {
    @Id
    private String name;
    private int calories;
    private double carbs;
    private double protein;
    private double fat;

    @ManyToOne
    @JoinColumn(name = "oilName")
    private Oil oil;
}