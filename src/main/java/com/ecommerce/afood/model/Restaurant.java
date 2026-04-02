package com.ecommerce.afood.model;

import com.ecommerce.afood.enums.RestaurantStatus;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "restaurant")
@Data
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(callSuper = true)
public class Restaurant extends User {

    private String restaurantName;
    private String openTime;
    private String closeTime;

    private Double rating;
    private Integer ratingCount;

    // ✅ Mặc định là chờ duyệt
    @Enumerated(EnumType.STRING)
    private RestaurantStatus restaurantStatus = RestaurantStatus.PENDING;
}
