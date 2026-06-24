package com.example.shop.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import com.fasterxml.jackson.annotation.JsonIgnore;

@AllArgsConstructor
@NoArgsConstructor
@Data
@Entity
@Table(name = "users")
public class User {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "Name can not be blank")
    @Size(max = 20, min = 5, message = "Name must be between 5 and 20 characters!")
    private String userName;

    @NotBlank(message = "Email can not be blank!")
    @Email(message = "Invalid email!")
    @Column(unique = true, nullable = false)
    private String email;

    @NotBlank(message = "Password can not be blank")
    @JsonIgnore // ✅ Ẩn password khỏi JSON response
    private String password;

    private String phone;

    @ManyToMany(fetch = FetchType.EAGER)
    @JoinTable(name = "user_roles", joinColumns = @JoinColumn(name = "userId"), inverseJoinColumns = @JoinColumn(name = "roleId"))
    @JsonIgnore // ✅ Ẩn roles để tránh dữ liệu dư thừa
    private Set<Role> roles = new HashSet<>();

    @ManyToMany
    @JoinTable(name = "user_address", joinColumns = @JoinColumn(name = "user_id"), inverseJoinColumns = @JoinColumn(name = "address_id"))
    @JsonIgnore // ✅ Ẩn addresses
    private Set<Address> addresses;

    @ManyToMany(cascade = { CascadeType.MERGE, CascadeType.PERSIST }, fetch = FetchType.EAGER)
    @JoinTable(name = "user_position", joinColumns = @JoinColumn(name = "userId"), inverseJoinColumns = @JoinColumn(name = "positionId"))
    @JsonIgnore // ✅ Ẩn positions
    private Set<Position> positions = new HashSet<>();

    @Past(message = "Data of birth is in wrong format")
    private LocalDate brithDay;

    private String updateBy;
    private LocalDateTime createAt;
    private LocalDateTime updateAt;

    @PrePersist
    private void onCreateAt() {
        this.createAt = LocalDateTime.now();
    }

    @PreUpdate
    private void onUpdateAt() {
        this.updateAt = LocalDateTime.now();
    }

    /**
     * ✅ GIỮ NGUYÊN @JsonIgnore để tránh infinite recursion
     */
    @OneToOne(mappedBy = "user", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    @JsonIgnore
    private EmployeeProfile employeeProfile;
}