package com.example.shop.repository;

import com.example.shop.entity.User;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface UserRepo extends ShareRepo<User, Long> {
    @Query("SELECT u FROM User u JOIN FETCH u.addresses a WHERE a.addressId=?1")
    List<User> findBYAddress(Long addressId);

    Optional<User> findByEmail(String email);

    Optional<User> findByPhone(String phone);
}
