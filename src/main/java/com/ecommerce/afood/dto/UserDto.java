package com.ecommerce.afood.dto;

import com.ecommerce.afood.enums.UserRole;
import com.ecommerce.afood.enums.UserStatus;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class UserDto {
    private UUID id;
    private String fullName;
    private String email;

    @JsonProperty(access = JsonProperty.Access.WRITE_ONLY)
    private String password;   // chỉ nhận vào, không trả ra

    private String phone;
    private String address;
    private String avatar;
    private String  role;
    private String status;
}
