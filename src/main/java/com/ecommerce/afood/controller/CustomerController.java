package com.ecommerce.afood.controller;

import com.ecommerce.afood.dto.CustomerDto;
import com.ecommerce.afood.service.CustomerService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/customers")
@RequiredArgsConstructor
@CrossOrigin("*")
public class CustomerController {

    private final CustomerService customerService;

    // Ai cũng lấy được danh sách tất cả customers
    @GetMapping
    public ResponseEntity<List<CustomerDto>> getAllCustomers() {
        return ResponseEntity.ok(customerService.getAllCustomers());
    }

    // CUSTOMER: lấy thông tin của chính mình
    @GetMapping("/me")
    @PreAuthorize("hasRole('CUSTOMER')")
    public ResponseEntity<CustomerDto> getMyProfile(Authentication auth) {
        String email = auth.getName();
        return ResponseEntity.ok(customerService.getMyProfile(email));
    }

    // CUSTOMER: cập nhật thông tin cá nhân
    @PutMapping("/me")
    @PreAuthorize("hasRole('CUSTOMER')")
    public ResponseEntity<CustomerDto> updateMyProfile(Authentication auth,
            @RequestBody CustomerDto dto) {
        String email = auth.getName();
        return ResponseEntity.ok(customerService.updateMyProfile(email, dto));
    }
}
