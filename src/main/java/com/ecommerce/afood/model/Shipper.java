package com.ecommerce.afood.model;

import com.ecommerce.afood.enums.ShipperStatus;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "shipper")
@Data
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(callSuper = true)
public class Shipper extends User {

    private String licensePlate;

    // mô tả chữ: "Trước cổng chung cư X"
    private String currentLocation;

    // toạ độ thật để vẽ lên bản đồ
    private Double currentLatitude;
    private Double currentLongitude;

    @Enumerated(EnumType.STRING)
    private ShipperStatus shipperStatus = ShipperStatus.PENDING;

    private Double rating;
    private Integer ratingCount;
}
