package com.ecommerce.afood.model;

import com.fasterxml.jackson.annotation.JsonInclude;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "location_tracking")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class LocationTracking {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne
    @JoinColumn(name = "shipper_id", nullable = false)
    private Shipper shipper;

    @ManyToOne
    @JoinColumn(name = "order_id")
    private Order order;

    private Double latitude;
    private Double longitude;

    @JsonInclude(JsonInclude.Include.NON_NULL)
    private Instant updatedAt; // server sẽ fill khi lưu
}
