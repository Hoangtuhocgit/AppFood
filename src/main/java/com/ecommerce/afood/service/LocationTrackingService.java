package com.ecommerce.afood.service;

import com.ecommerce.afood.dto.LocationTrackingDto;

import java.util.List;
import java.util.UUID;

public interface LocationTrackingService {
    LocationTrackingDto saveLocation(LocationTrackingDto dto); // shipper gửi lên
    LocationTrackingDto getLatestByShipper(UUID shipperId);    // theo dõi vị trí gần nhất
    List<LocationTrackingDto> getByOrder(UUID orderId);        // vị trí lịch sử theo đơn
}
