package com.example.shop.payloads;

import com.example.shop.entity.Role;
import com.example.shop.payloads.AddressDTO;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.HashSet;
import java.util.Set;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class UserDTO {
    @NotBlank(message = "Tên không được để trống")
    @Size(max = 255, message = "Tên không được vượt quá 255 ký tự")
    // chỉ cho phép chữ cái (unicode) và khoảng trắng
    @Pattern(regexp = "^[\\p{L} ]+$", message = "Tên không chứa số hoặc ký tự đặc biệt")
    // yêu cầu ít nhất hai từ (một khoảng trắng giữa các từ)
    @Pattern(regexp = ".*\\s+.*", message = "Tên phải có ít nhất hai từ")
    private String userName;

    @NotBlank(message = "Số điện thoại không được để trống")
    // VN 10 chữ số bắt đầu bằng 03,05,07,08,09
    @Pattern(regexp = "^(03|05|07|08|09)\\d{8}$", message = "Số điện thoại không đúng định dạng (ví dụ: 0912345678)")
    private String phone;

    @NotBlank(message = "Email không được để trống")
    @Email(message = "Email không đúng định dạng")
    @Pattern(regexp = "^[\\w.+\\-]+@gmail\\.com$", message = "Chỉ chấp nhận email có đuôi @gmail.com")
    private String email;

    @NotBlank(message = "Mật khẩu không được để trống")
    @Size(min = 8, message = "Mật khẩu phải có ít nhất 8 ký tự")
    // ít nhất 1 chữ thường, 1 chữ số, 1 ký tự đặc biệt
    @Pattern(regexp = "^(?=.*[a-z])(?=.*\\d)(?=.*[^A-Za-z0-9]).+$", message = "Mật khẩu phải chứa chữ thường, số và ký tự đặc biệt")
    private String password;

    private Set<Role> roles = new HashSet<>();
    private String position;

    @Valid
    private AddressDTO address;
}
