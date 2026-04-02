package com.ecommerce.afood.service.impl;

import com.ecommerce.afood.dto.LocationTrackingDto;
import com.ecommerce.afood.model.LocationTracking;
import com.ecommerce.afood.model.Order;
import com.ecommerce.afood.model.Shipper;
import com.ecommerce.afood.repository.LocationTrackingRepository;
import com.ecommerce.afood.repository.OrderRepository;
import com.ecommerce.afood.repository.ShipperRepository;
import com.ecommerce.afood.service.LocationTrackingService;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class LocationTrackingServiceImpl implements LocationTrackingService {

    private final LocationTrackingRepository locationTrackingRepository;
    private final ShipperRepository shipperRepository;
    private final OrderRepository orderRepository;
    private final ModelMapper mapper;


    @Override
    public LocationTrackingDto saveLocation(LocationTrackingDto dto) {
        var shipper = shipperRepository.findById(dto.getShipperId())
                .orElseThrow(() -> new RuntimeException("Shipper not found"));

        var order = orderRepository.findById(dto.getOrderId())
                .orElseThrow(() -> new RuntimeException("Order not found"));

        var location = mapper.map(dto, LocationTracking.class);
        location.setShipper(shipper);
        location.setOrder(order);
        location.setUpdatedAt(Instant.now());

        location = locationTrackingRepository.save(location);
        return mapper.map(location, LocationTrackingDto.class);
    }

    @Override
    public LocationTrackingDto getLatestByShipper(UUID shipperId) {
        var latest = locationTrackingRepository.findTopByShipperIdOrderByUpdatedAtDesc(shipperId)
                .orElseThrow(() -> new RuntimeException("No location found"));
        return mapper.map(latest, LocationTrackingDto.class);
    }

    @Override
    public List<LocationTrackingDto> getByOrder(UUID orderId) {
        return locationTrackingRepository.findByOrderIdOrderByUpdatedAtDesc(orderId)
                .stream()
                .map(l -> mapper.map(l, LocationTrackingDto.class))
                .toList();
    }
}
