package com.example.shop.controller;

import com.example.shop.config.AppConstants;
import com.example.shop.payloads.UserDTO;
import com.example.shop.payloads.reponse.UserResponse;
import com.example.shop.service.UserService;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api")
@SecurityRequirement(name = "E-commerce Application")
public class UserController {
    @Autowired
    private UserService userService;

    /**
     * GET /api/admin/users
     * Ghi chú: đặt defaultValue đúng
     */
    @GetMapping("admin/users")
    public ResponseEntity<UserResponse> getUsers(
            @RequestParam(name = "pageNumber", defaultValue = AppConstants.PAGE_NUMBER, required = false) Integer pageNumber,
            @RequestParam(name = "pageSize", defaultValue = AppConstants.PAGE_SIZE, required = false) Integer pageSize,
            // sortBy phải là tên trường/entity property (ví dụ "userName" hoặc "email")
            @RequestParam(name = "sortBy", defaultValue = AppConstants.SORT_USER_BY, required = false) String sortBy,
            // order/sort direction: asc | desc
            @RequestParam(name = "order", defaultValue = AppConstants.SORT_DIR, required = false) String order) {

        UserResponse userResponse = userService.getAllUser(pageNumber, pageSize, sortBy, order);
        return new ResponseEntity<>(userResponse, HttpStatus.OK);
    }

    @DeleteMapping("public/users/{userId}")
    public ResponseEntity<String> deleted(@PathVariable Long userId) {
        String status = userService.delete(userId);
        return new ResponseEntity<String>(status, HttpStatus.NOT_FOUND);
    }

    @PutMapping("public/users/{userId}")
    public ResponseEntity<UserDTO> update(@PathVariable Long userId, @RequestBody UserDTO userDTO) {
        UserDTO update = userService.uploadUser(userId, userDTO);
        return new ResponseEntity<>(update, HttpStatus.OK);
    }

}
