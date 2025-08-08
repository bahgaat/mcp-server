package com.example.mcp_server.model;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Data;

@Entity
@Table(name = "oils")
@Data
public class Oil {
    @Id
    private String name;
    private boolean isHealthy;
    private String fatType;
}