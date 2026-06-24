package com.example.shop.controller;

import com.example.shop.entity.User;
import com.example.shop.payloads.UserDTO;
import com.example.shop.payloads.reponse.LoginCredentials;
import com.example.shop.security.JWTUtil;
import com.example.shop.service.impl.UserDetailsServiceImpl;
import com.example.shop.service.UserService;
import com.example.shop.repository.UserRepo;
import com.example.shop.exception.ErrorResponse;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.*;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.validation.BindingResult;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.annotation.*;
import java.util.*;
import java.util.stream.Collectors;
import org.springframework.security.core.Authentication;

@RestController
@RequestMapping("/api")
public class AuthController {

    @Autowired
    private JWTUtil jwtUtil;

    @Autowired
    private AuthenticationManager authenticationManager;

    @Autowired
    private UserDetailsServiceImpl userDetailsService;

    @Autowired
    private UserRepo userRepo;

    @Autowired
    private UserService userService;

    @PostMapping("/public/login")
    public ResponseEntity<?> loginHandle(@Valid @RequestBody LoginCredentials credentials) {

        // Kiểm tra domain Gmail nếu dự án yêu cầu chỉ Gmail
        if (credentials.getEmail() != null && !credentials.getEmail().toLowerCase().endsWith("@gmail.com")) {
            ErrorResponse err = new ErrorResponse(false, "Chỉ chấp nhận email có đuôi @gmail.com", null);
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(err);
        }

        // Kiểm tra email có tồn tại trong DB để có thể thông báo rõ ràng: "Email không
        // tồn tại"
        Optional<User> userOpt = userRepo.findByEmail(credentials.getEmail());
        if (userOpt.isEmpty()) {
            ErrorResponse err = new ErrorResponse(false, "Email không tồn tại", null);
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(err);
        }

        try {
            UsernamePasswordAuthenticationToken authRequest = new UsernamePasswordAuthenticationToken(
                    credentials.getEmail(),
                    credentials.getPassword());

            authenticationManager.authenticate(authRequest);

            // Load UserDetails để tạo token
            UserDetails userDetails = userDetailsService.loadUserByUsername(credentials.getEmail());
            String token = jwtUtil.generateToken(userDetails);

            Map<String, Object> response = new HashMap<>();
            response.put("status", true);
            response.put("message", "Login success");
            response.put("jwt-token", token);
            return ResponseEntity.ok(response);

        } catch (BadCredentialsException ex) {
            // Sai mật khẩu (tài khoản tồn tại nhưng password không khớp)
            ErrorResponse err = new ErrorResponse(false, "Sai mật khẩu", null);
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(err);
        } catch (DisabledException ex) {
            ErrorResponse err = new ErrorResponse(false, "Tài khoản bị khóa", null);
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(err);
        } catch (Exception e) {
            ErrorResponse err = new ErrorResponse(false, "Lỗi khi xác thực", null);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(err);
        }
    }

    // ==== REGISTER - mới ====
    @PostMapping("/public/register")
    public ResponseEntity<?> registerHandle(@Valid @RequestBody UserDTO userDTO, BindingResult bindingResult) {
        // server-side domain check already in UserDTO (pattern), but double-check
        // null-safe:
        if (userDTO.getEmail() != null && !userDTO.getEmail().toLowerCase().endsWith("@gmail.com")) {
            bindingResult.rejectValue("email", "email.domain", "Chỉ chấp nhận email có đuôi @gmail.com");
        }

        // Check unique email
        if (userDTO.getEmail() != null && userRepo.findByEmail(userDTO.getEmail()).isPresent()) {
            bindingResult.rejectValue("email", "email.exists", "Email đã tồn tại");
        }

        // Check unique phone
        if (userDTO.getPhone() != null && userRepo.findByPhone(userDTO.getPhone()).isPresent()) {
            bindingResult.rejectValue("phone", "phone.exists", "Số điện thoại đã tồn tại");
        }

        if (bindingResult.hasErrors()) {
            Map<String, String> errors = new LinkedHashMap<>();
            for (FieldError fe : bindingResult.getFieldErrors()) {
                // nếu field đã tồn tại, fe.getDefaultMessage() có thể null nếu rejectValue dùng
                // message key
                String msg = fe.getDefaultMessage();
                if (msg == null || msg.isEmpty()) {
                    msg = fe.toString();
                }
                errors.put(fe.getField(), msg);
            }
            return ResponseEntity.badRequest().body(errors);
        }

        try {
            UserDTO created = userService.register(userDTO);

            // tạo token như login: load user details và generate
            UserDetails userDetails = userDetailsService.loadUserByUsername(created.getEmail());
            String token = jwtUtil.generateToken(userDetails);

            Map<String, Object> resp = new HashMap<>();
            resp.put("status", true);
            resp.put("message", "Register success");
            resp.put("jwt-token", token);
            return ResponseEntity.status(HttpStatus.CREATED).body(resp);
        } catch (DataIntegrityViolationException ex) {
            ErrorResponse err = new ErrorResponse(false, "Dữ liệu trùng (email/phone).", null);
            return ResponseEntity.status(HttpStatus.CONFLICT).body(err);
        } catch (Exception e) {
            ErrorResponse err = new ErrorResponse(false, "Lỗi server khi đăng ký", null);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(err);
        }
    }

    @GetMapping("/auth/current-user")
    public ResponseEntity<?> getCurrentUser(Authentication authentication) {
        if (authentication == null || !authentication.isAuthenticated()) {
            return ResponseEntity.ok(Map.of()); // frontend đang xử lý rỗng OK
        }

        String email = authentication.getName();
        User user = userRepo.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));

        List<String> roles = user.getRoles().stream()
                .map(r -> r.getRoleName())
                .collect(Collectors.toList());

        List<String> positions = user.getPositions().stream()
                .map(p -> p.getName())
                .collect(Collectors.toList());

        Map<String, Object> body = Map.of(
                "id", user.getId(),
                "name", user.getUserName(),
                "email", user.getEmail(),
                "roles", roles,
                "positions", positions,
                "branch", "Chi nhánh chính" // nếu bạn có branch lưu DB, map lại ở đây
        );

        return ResponseEntity.ok(body);
    }
}