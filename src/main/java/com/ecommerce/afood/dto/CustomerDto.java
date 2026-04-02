package com.ecommerce.afood.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;
import java.util.UUID;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class CustomerDto {
    private UUID id;              // id của user
    private String fullName;
    private String email;
    private String avatar;

    // Không bao giờ trả password ra FE
    @JsonProperty(access = JsonProperty.Access.WRITE_ONLY)
    private String password;

    private String address;
    private String phone;
    private Integer points;
    private String favoriteRestaurants;   // <--- có field này
}
