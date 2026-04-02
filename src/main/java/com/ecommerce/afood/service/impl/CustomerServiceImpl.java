package com.ecommerce.afood.service.impl;

import com.ecommerce.afood.dto.CustomerDto;
import com.ecommerce.afood.model.Customer;
import com.ecommerce.afood.model.User;
import com.ecommerce.afood.repository.CustomerRepository;
import com.ecommerce.afood.repository.UserRepository;
import com.ecommerce.afood.service.CustomerService;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class CustomerServiceImpl implements CustomerService {

        private final UserRepository userRepository;
        private final CustomerRepository customerRepository;
        private final ModelMapper mapper;

        @Override
        public CustomerDto getMyProfile(String email) {
                User user = userRepository.findByEmail(email)
                                .orElseThrow(() -> new RuntimeException("User not found"));
                Customer customer = customerRepository.findById(user.getId())
                                .orElseThrow(() -> new RuntimeException("Customer not found"));
                return mapper.map(customer, CustomerDto.class);
        }

        @Override
        public CustomerDto updateMyProfile(String email, CustomerDto dto) {
                User user = userRepository.findByEmail(email)
                                .orElseThrow(() -> new RuntimeException("User not found"));
                Customer customer = customerRepository.findById(user.getId())
                                .orElseThrow(() -> new RuntimeException("Customer not found"));

                customer.setFullName(dto.getFullName());
                customer.setPhone(dto.getPhone());
                customer.setAddress(dto.getAddress());
                customer.setAvatar(dto.getAvatar());

                customer = customerRepository.save(customer);
                return mapper.map(customer, CustomerDto.class);
        }

        @Override
        public List<CustomerDto> getAllCustomers() {
                return customerRepository.findAll()
                                .stream()
                                .map(customer -> mapper.map(customer, CustomerDto.class))
                                .toList();
        }
}
