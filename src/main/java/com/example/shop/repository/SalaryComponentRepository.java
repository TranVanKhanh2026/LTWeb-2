package com.example.shop.repository;

import com.example.shop.entity.SalaryComponent;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface SalaryComponentRepository extends JpaRepository<SalaryComponent, Long> {

    List<SalaryComponent> findByType(String type);

    List<SalaryComponent> findByTypeOrderByNameAsc(String type);
}