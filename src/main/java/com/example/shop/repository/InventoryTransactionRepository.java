package com.example.shop.repository;

import com.example.shop.entity.InventoryTransaction;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface InventoryTransactionRepository extends JpaRepository<InventoryTransaction, Long> {
    List<InventoryTransaction> findByRelatedIdAndType(Long relatedId, String type);
}
