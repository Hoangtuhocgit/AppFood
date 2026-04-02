package com.ecommerce.afood.service;

import com.ecommerce.afood.dto.CustomerDto;

import java.util.List;
import java.util.UUID;

public interface CustomerService {
    CustomerDto getMyProfile(String email);

    CustomerDto updateMyProfile(String email, CustomerDto dto);

    List<CustomerDto> getAllCustomers();
}
