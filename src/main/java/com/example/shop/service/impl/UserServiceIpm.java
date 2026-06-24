package com.example.shop.service.impl;

import com.example.shop.config.AppConstants;
import com.example.shop.entity.Address;
import com.example.shop.entity.Position;
import com.example.shop.entity.Role;
import com.example.shop.entity.User;
import com.example.shop.exception.APIException;
import com.example.shop.exception.ResourceNotFoundException;
import com.example.shop.payloads.AddressDTO;
import com.example.shop.payloads.UserDTO;
import com.example.shop.payloads.reponse.UserResponse;
import com.example.shop.repository.AddressRepo;
import com.example.shop.repository.PositionRepo;
import com.example.shop.repository.RoleRepo;
import com.example.shop.repository.UserRepo;
import com.example.shop.repository.UserRepository;
import com.example.shop.security.JWTUtil;
import com.example.shop.service.UserService;
import com.example.shop.utils.TextNormalizer;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;

@Service
public class UserServiceIpm implements UserService {
    @Autowired
    private UserRepo userRepo;
    @Autowired
    private ModelMapper modelMapper;
    @Autowired
    private RoleRepo roleRepo;
    @Autowired
    private AddressRepo addressRepo;
    @Autowired
    private PositionRepo positionRepo;
    @Autowired
    private PasswordEncoder passwordEncoder;
    @Autowired
    private JWTUtil jwtUtil;
    @Autowired
    private UserRepository userRepository;

    @Override
    public UserDTO register(UserDTO userDTO) {
        try {
            userDTO.setUserName(TextNormalizer.normalizeName(userDTO.getUserName()));
            User user = modelMapper.map(userDTO, User.class);
            user.setPassword(passwordEncoder.encode(userDTO.getPassword()));
            Role role = roleRepo.findById(AppConstants.USER_ID).orElseThrow(() -> new APIException("Not found role"));
            user.getRoles().add(role);
            User register = userRepo.save(user);
            return modelMapper.map(register, UserDTO.class);
        } catch (DataIntegrityViolationException e) {
            throw new APIException("User already have an account" + userDTO.getEmail());
        }
    }

    @Override
    @Transactional(readOnly = true)
    public UserResponse getAllUser(Integer pageNumber, Integer pageSize,
            String sortBy, String sorOrder) {
        Sort sortByAndSortOrder = sorOrder.equalsIgnoreCase("asc") ? Sort.by(sortBy).ascending()
                : Sort.by(sortBy).descending();

        Pageable pageDetails = PageRequest.of(pageNumber, pageSize, sortByAndSortOrder);

        Page<User> pageUsers = userRepo.findAll(pageDetails);
        List<User> users = pageUsers.getContent();
        if (users.isEmpty()) {
            throw new APIException("User not exits");
        }
        List<UserDTO> userDTOS = users.stream().map(u -> {
            UserDTO dto = modelMapper.map(u, UserDTO.class);
            if (!u.getAddresses().isEmpty()) {
                dto.setAddress(modelMapper.map(u.getAddresses().stream().findFirst().get(), AddressDTO.class));
            }
            return dto;
        }).toList();
        UserResponse userResponse = new UserResponse();
        userResponse.setContent(userDTOS);
        userResponse.setPageNumber(pageUsers.getNumber());
        userResponse.setPageSize(pageUsers.getSize());
        userResponse.setTotalElements(pageUsers.getTotalElements());
        userResponse.setTotalPage(pageUsers.getTotalPages());
        userResponse.setLastPage(pageUsers.isLast());
        return userResponse;
    }

    @Override
    @Transactional(readOnly = true)
    public UserResponse getStaffUsers(int page, int size) {

        Pageable pageable = PageRequest.of(
                page,
                size,
                Sort.by("id").descending() // 🔒 sort CỨNG → không còn lỗi asc
        );

        Page<User> pageUsers = userRepository.findByRoles_RoleName("STAFF", pageable);

        List<UserDTO> userDTOS = pageUsers.getContent().stream().map(u -> {
            UserDTO dto = modelMapper.map(u, UserDTO.class);
            if (!u.getAddresses().isEmpty()) {
                dto.setAddress(
                        modelMapper.map(
                                u.getAddresses().iterator().next(),
                                AddressDTO.class));
            }
            return dto;
        }).toList();

        UserResponse response = new UserResponse();
        response.setContent(userDTOS);
        response.setPageNumber(pageUsers.getNumber());
        response.setPageSize(pageUsers.getSize());
        response.setTotalElements(pageUsers.getTotalElements());
        response.setTotalPage(pageUsers.getTotalPages());
        response.setLastPage(pageUsers.isLast());

        return response;
    }

    @Override
    public UserDTO registerEmployee(UserDTO userDTO) {
        userDTO.setUserName(TextNormalizer.normalizeName(userDTO.getUserName()));
        userDTO.setPassword(passwordEncoder.encode(userDTO.getPassword()));
        User user = modelMapper.map(userDTO, User.class);
        Role role = roleRepo.findById(AppConstants.EMPLOYEE).orElseThrow(() -> new APIException("Not found role"));

        Position position = positionRepo.findByName(userDTO.getPosition())
                .stream()
                .findFirst().orElseThrow(() -> new APIException("Not found position"));

        if (userDTO.getAddress() != null) {
            String city = userDTO.getAddress().getCity();
            String stress = userDTO.getAddress().getStreet();
            String country = userDTO.getAddress().getCountry();
            String district = userDTO.getAddress().getDistrict();
            String ward = userDTO.getAddress().getWard();
            String note = TextNormalizer.normalizeDescriptionAndNotification(userDTO.getAddress().getNote());
            Address address = addressRepo.findByCityAndCountryAndStreetAndDistrictAndNoteAndWard(
                    city, stress, country, district, ward, note);
            if (address == null) {
                address = new Address(stress, ward, district, city, country, note);
                address = addressRepo.save(address);
            }
            user.setAddresses(new HashSet<>(List.of(address)));
        }
        user.getRoles().add(role);
        user.getPositions().add(position);
        user = userRepo.save(user);
        return modelMapper.map(user, UserDTO.class);
    }

    @Override
    public String delete(Long userId) {
        User user = userRepo.findById(userId).orElseThrow(() -> new ResourceNotFoundException("User", "user", userId));
        userRepo.delete(user);
        return "User name" + user.getUserName() + " delete success!!";
    }

    @Override
    public UserDTO uploadUser(Long userId, UserDTO userDTO) {
        User userFromDB = userRepo.findById(userId)
                .orElseThrow(() -> new APIException("User not found"));
        if (userDTO.getPassword() != null && !userDTO.getPassword().isEmpty()) {
            userFromDB.setPassword(passwordEncoder.encode(userDTO.getPassword()));
        }
        if (userDTO.getUserName() != null && !userDTO.getUserName().isEmpty()) {
            userFromDB.setUserName(TextNormalizer.normalizeName(userDTO.getUserName()));
        }
        if (userDTO.getPhone() != null) {
            userFromDB.setPhone(userDTO.getPhone());
        }

        userFromDB = userRepo.save(userFromDB);
        return modelMapper.map(userFromDB, UserDTO.class);
    }

}
