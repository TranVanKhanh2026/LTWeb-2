package com.example.shop.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.ArrayList;
import java.util.List;

@AllArgsConstructor
@NoArgsConstructor
@Data
@Entity
@Table(name = "addresses")
public class Address {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id") // <- tên column thật trong MySQL
    private Long addressId;

    private String street; // số nhà + tên đường
    private String ward; // phường/xã
    private String district; // quận/huyện
    private String city; // thành phố/tỉnh
    private String country; // quốc gia
    private String note;
    @ManyToMany(mappedBy = "addresses", fetch = FetchType.LAZY)
    private List<User> users = new ArrayList<>();

    public Address(String street, String ward, String district, String city, String country, String note) {
        this.street = street;
        this.ward = ward;
        this.district = district;
        this.city = city;
        this.country = country;
        this.note = note;
    }
}
