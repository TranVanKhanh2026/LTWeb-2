package com.example.shop.repository;

import com.example.shop.entity.MenuItem;
import com.example.shop.payloads.MenuItemDTO;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface MenuItemRepo extends JpaRepository<MenuItem,Long> {
    List<MenuItemDTO> findByCategoryId(Long categoryId);
    List<MenuItemDTO>findByIsExceptionTrue();
}
