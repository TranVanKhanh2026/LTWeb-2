package com.example.shop.payloads;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class AddressDTO {
    @NotBlank(message = "Địa chỉ không được để trống")
    @Size(max = 255, message = "Địa chỉ không được vượt quá 255 ký tự")
    // không toàn số
    @Pattern(regexp = "^(?![0-9]+$).*$", message = "Địa chỉ không được toàn số")
    // không có hai khoảng trắng liên tiếp
    @Pattern(regexp = "^(?!.* {2}).*$", message = "Địa chỉ không được có 2 khoảng trắng liên tiếp")
    private String street;

    private String ward;
    private String district;
    private String city;
    private String country;

    // optional note
    @Size(max = 255, message = "Ghi chú không quá 255 ký tự")
    private String note;
}
