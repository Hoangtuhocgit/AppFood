package com.ecommerce.afood.config;

import com.ecommerce.afood.model.Role;
import com.ecommerce.afood.repository.RoleRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
@RequiredArgsConstructor
public class DataSeeder  implements CommandLineRunner {
    private final RoleRepository roleRepository;

    @Override
    public void run(String... args) {
        if (roleRepository.count() == 0) {
            List<Role> roles = List.of(
                    Role.builder().name("ROLE_ADMIN").description("Quản trị").build(),
                    Role.builder().name("ROLE_CUSTOMER").description("Khách hàng").build(),
                    Role.builder().name("ROLE_SHIPPER").description("Shipper").build(),
                    Role.builder().name("ROLE_RESTAURANT").description("Nhà hàng").build()
            );
            roleRepository.saveAll(roles);
            System.out.println("✅ Seeded roles");
        }
    }
}
