package com.example.shop.repository;

import com.example.shop.entity.PurchaseOrder;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;
import java.util.List;

public interface PurchaseOrderRepository extends JpaRepository<PurchaseOrder, Long> {

    Optional<PurchaseOrder> findByPoNumber(String poNumber);

    @Query("""
                select distinct p
                from PurchaseOrder p
                left join fetch p.items i
                left join fetch i.product pr
                left join fetch p.supplier s
            """)
    List<PurchaseOrder> findAllWithItems();

    // đảm bảo có 1 phương thức fetch riêng cho id:
    @Query("""
                select distinct p
                from PurchaseOrder p
                left join fetch p.items i
                left join fetch i.product pr
                left join fetch p.supplier s
                where p.id = :id
            """)
    Optional<PurchaseOrder> findByIdWithItems(@Param("id") Long id);
}
