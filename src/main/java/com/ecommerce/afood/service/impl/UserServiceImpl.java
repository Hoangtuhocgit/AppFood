package com.ecommerce.afood.service.impl;

import com.ecommerce.afood.dto.UserDto;
import com.ecommerce.afood.dto.UserProfileUpdateRequest;
import com.ecommerce.afood.enums.UserRole;
import com.ecommerce.afood.enums.UserStatus;
import com.ecommerce.afood.model.User;
import com.ecommerce.afood.repository.UserRepository;
import com.ecommerce.afood.service.UserService;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;
    private final ModelMapper mapper;
    private final PasswordEncoder passwordEncoder;

    // ===================== CREATE (ADMIN) =====================
    @Override
    public UserDto create(UserDto dto) {
        // check trùng email
        if (userRepository.findByEmail(dto.getEmail()).isPresent()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Email already in use");
        }

        User user = mapper.map(dto, User.class);

        // set mặc định
        user.setId(null); // để JPA tự generate
        user.setCreatedAt(Instant.now());
        user.setUpdatedAt(Instant.now());

        // nếu không gửi status thì ACTIVE
        user.setStatus(dto.getStatus() != null
                ? UserStatus.valueOf(dto.getStatus())
                : UserStatus.ACTIVE);

        // nếu không gửi role thì CUSTOMER
        user.setRole(dto.getRole() != null
                ? UserRole.valueOf(dto.getRole())
                : UserRole.CUSTOMER);

        user = userRepository.save(user);
        return mapper.map(user, UserDto.class);
    }

    // ===================== GET ALL (ADMIN) =====================
    @Override
    public List<UserDto> getAll() {
        return userRepository.findAll().stream()
                .map(u -> mapper.map(u, UserDto.class))
                .toList();
    }

    // ===================== GET BY ID =====================
    @Override
    public UserDto getById(UUID id) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found"));
        return mapper.map(user, UserDto.class);
    }

    // ===================== GET BY EMAIL =====================
    @Override
    public UserDto getByEmail(String email) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found"));
        return mapper.map(user, UserDto.class);
    }

    // ===================== UPDATE SELF =====================
    @Override
    public UserDto updateMyProfile(String email, UserProfileUpdateRequest req) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));

        user.setFullName(req.getFullName());
        user.setPhone(req.getPhone());
        user.setAddress(req.getAddress());
        user.setAvatar(req.getAvatar());

        user = userRepository.save(user);
        return mapper.map(user, UserDto.class);
    }

    // ===================== UPDATE (ADMIN) =====================
    @Override
    public UserDto adminUpdate(UUID id, UserDto dto) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("User not found"));

        // chỉ cho phép admin sửa các field sau
        user.setFullName(dto.getFullName());
        user.setPhone(dto.getPhone());
        user.setAddress(dto.getAddress());
        user.setAvatar(dto.getAvatar());

        // role trong DTO là String → convert sang enum
        if (dto.getRole() != null) {
            user.setRole(UserRole.valueOf(dto.getRole()));
        }

        // status trong DTO là String → convert sang enum
        if (dto.getStatus() != null) {
            user.setStatus(UserStatus.valueOf(dto.getStatus()));
        }

        user = userRepository.save(user);

        return mapper.map(user, UserDto.class);
    }

    // ===================== DELETE (ADMIN) =====================
    @Override
    public void delete(UUID id) {
        if (!userRepository.existsById(id)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found");
        }
        userRepository.deleteById(id);
    }

    // ===================== ADMIN RESET PASSWORD =====================
    @Override
    public void adminResetPassword(UUID userId, String newPassword) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));

        user.setPassword(passwordEncoder.encode(newPassword));
        userRepository.save(user);
    }
}
