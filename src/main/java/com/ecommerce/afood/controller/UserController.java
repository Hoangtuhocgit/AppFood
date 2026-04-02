package com.ecommerce.afood.controller;

import com.ecommerce.afood.dto.UserDto;
import com.ecommerce.afood.dto.UserProfileUpdateRequest;
import com.ecommerce.afood.dto.auth.ResetPasswordReq;
import com.ecommerce.afood.service.UserService;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/users")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;

    // ai login cũng lấy được info chung
    @GetMapping("/me")
    public ResponseEntity<UserDto> getMe(Authentication authentication) {
        String email = authentication.getName();
        return ResponseEntity.ok(userService.getByEmail(email));
    }

    // ====== ADMIN ZONE ======
    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<List<UserDto>> getAll() {
        return ResponseEntity.ok(userService.getAll());
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<UserDto> getOne(@PathVariable UUID id) {
        return ResponseEntity.ok(userService.getById(id));
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<UserDto> create(@RequestBody UserDto dto) {
        return ResponseEntity.ok(userService.create(dto));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<UserDto> adminUpdate(@PathVariable UUID id, @RequestBody UserDto dto) {
        return ResponseEntity.ok(userService.adminUpdate(id, dto));
    }

    // user tự cập nhật profile của mình
    @PutMapping("/me")
    public ResponseEntity<UserDto> updateMe(@RequestBody UserProfileUpdateRequest req,
                                            Authentication authentication) {
        String email = authentication.getName();
        return ResponseEntity.ok(userService.updateMyProfile(email, req));
    }



    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> delete(@PathVariable UUID id) {
        userService.delete(id);
        return ResponseEntity.noContent().build();
    }

    @PutMapping("/{id}/reset-password")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> adminResetPassword(
            @PathVariable UUID id,
            @RequestBody ResetPasswordReq req
    ) {
        userService.adminResetPassword(id, req.getNewPassword());
        return ResponseEntity.ok().build();
    }
}
