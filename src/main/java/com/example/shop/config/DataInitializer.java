package com.example.shop.config;

import com.example.shop.entity.RestaurantTable;
import com.example.shop.entity.TableType;
import com.example.shop.entity.enums.TableStatus;
import com.example.shop.repository.RestaurantTableRepository;
import com.example.shop.repository.TableTypeRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class DataInitializer implements CommandLineRunner {

    private final TableTypeRepository tableTypeRepository;
    private final RestaurantTableRepository tableRepository;

    @Override
    public void run(String... args) throws Exception {
        // 1. Tạo TableType mẫu nếu chưa có
        if (tableTypeRepository.count() == 0) {
            TableType type2Seat = new TableType();
            type2Seat.setName("2-Seat Table");
            type2Seat.setDescription("Bàn 2 chỗ");
            type2Seat.setSeatCount(2);
            tableTypeRepository.save(type2Seat);

            TableType type4Seat = new TableType();
            type4Seat.setName("4-Seat Table");
            type4Seat.setDescription("Bàn 4 chỗ");
            type4Seat.setSeatCount(4);
            tableTypeRepository.save(type4Seat);

            TableType type6Seat = new TableType();
            type6Seat.setName("6-Seat Table");
            type6Seat.setDescription("Bàn 6 chỗ");
            type6Seat.setSeatCount(6);
            tableTypeRepository.save(type6Seat);

            System.out.println("✅ Created default table types");
        }

        // 2. Tạo 10 bàn mẫu nếu chưa có
        if (tableRepository.count() == 0) {
            TableType defaultType = tableTypeRepository.findAll().get(0);

            // Tạo 10 bàn từ Bàn 1 đến Bàn 10
            for (long i = 1; i <= 10; i++) {
                RestaurantTable table = new RestaurantTable();
                table.setTableNumber(i);
                table.setCapacity(i <= 5 ? 4 : 6); // Bàn 1–5: 4 chỗ, 6–10: 6 chỗ
                table.setStatus(TableStatus.AVAILABLE); // ✅ RẤT QUAN TRỌNG
                table.setTableType(defaultType);
                tableRepository.save(table);
            }

            System.out.println("✅ Created 10 restaurant tables");
        }
    }
}