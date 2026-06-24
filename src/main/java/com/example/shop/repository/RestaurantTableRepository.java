package com.example.shop.repository;

import com.example.shop.entity.RestaurantTable;
import com.example.shop.entity.enums.TableStatus;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface RestaurantTableRepository extends JpaRepository<RestaurantTable, Long> {
    List<RestaurantTable> findByStatus(TableStatus status);

    boolean existsByTableNumber(Long tableNumber);
}