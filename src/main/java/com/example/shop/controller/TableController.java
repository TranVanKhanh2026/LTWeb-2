package com.example.shop.controller;

import com.example.shop.entity.RestaurantTable;
import com.example.shop.entity.enums.TableStatus;
import com.example.shop.repository.RestaurantTableRepository;

import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/tables")
@SecurityRequirement(name = "E-commerce Application")
@RequiredArgsConstructor
public class TableController {

    private final RestaurantTableRepository tableRepository;

    @GetMapping("/employee/tables")
    public List<RestaurantTable> getAllTablesForEmployee() {
        return tableRepository.findAll();
    }

    @GetMapping

    public ResponseEntity<List<RestaurantTable>> getAllTables() {
        List<RestaurantTable> tables = tableRepository.findAll();
        return ResponseEntity.ok(tables);
    }

    @GetMapping("/available")
    @PreAuthorize("hasAnyAuthority('ADMIN','STAFF')")
    public ResponseEntity<List<RestaurantTable>> getAvailableTables() {
        List<RestaurantTable> availableTables = tableRepository.findByStatus(TableStatus.AVAILABLE);
        return ResponseEntity.ok(availableTables);
    }

    @PutMapping("/{tableId}/occupy")
    @PreAuthorize("hasAnyAuthority('ADMIN','STAFF')")
    public ResponseEntity<?> occupyTable(@PathVariable Long tableId) {
        return tableRepository.findById(tableId)
                .map(table -> {

                    if (table.getStatus() == TableStatus.OCCUPIED) {
                        return ResponseEntity.badRequest()
                                .body("Bàn đang có khách");
                    }

                    table.setStatus(TableStatus.OCCUPIED);
                    tableRepository.save(table);

                    return ResponseEntity.ok("Table occupied");
                })
                .orElse(ResponseEntity.notFound().build());
    }

    @PutMapping("/{tableId}/vacate")
    @PreAuthorize("hasAnyAuthority('ADMIN','STAFF')")
    public ResponseEntity<?> vacateTable(@PathVariable Long tableId) {
        return tableRepository.findById(tableId)
                .map(table -> {

                    if (table.getStatus() == TableStatus.AVAILABLE) {
                        return ResponseEntity.badRequest()
                                .body("Bàn đang trống");
                    }

                    table.setStatus(TableStatus.AVAILABLE);
                    tableRepository.save(table);

                    return ResponseEntity.ok("Table vacated");
                })
                .orElse(ResponseEntity.notFound().build());
    }

}