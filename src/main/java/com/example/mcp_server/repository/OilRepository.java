package com.example.mcp_server.repository;

import com.example.mcp_server.model.Oil;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface OilRepository extends JpaRepository<Oil, String> {

}