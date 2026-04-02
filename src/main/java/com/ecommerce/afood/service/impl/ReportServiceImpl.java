package com.ecommerce.afood.service.impl;

import com.ecommerce.afood.dto.RevenueReportDto;
import com.ecommerce.afood.repository.OrderRepository;
import com.ecommerce.afood.repository.UserRepository;
import com.ecommerce.afood.service.ReportService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.DayOfWeek;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.temporal.IsoFields;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class ReportServiceImpl implements ReportService {

    private final OrderRepository orderRepository;
    private final UserRepository userRepository;

    private UUID getRestaurantId(String email) {
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"))
                .getId();
    }

    private Instant startOfDay(LocalDate date) {
        return date.atStartOfDay(ZoneId.of("UTC+7")).toInstant();
    }

    private Instant endOfDay(LocalDate date) {
        return date.atTime(23, 59, 59).atZone(ZoneId.of("UTC+7")).toInstant();
    }

    private RevenueReportDto build(UUID restaurantId, Instant start, Instant end) {
        BigDecimal revenue = orderRepository.getRevenueBetween(restaurantId, start, end);
        Long count = orderRepository.getOrderCountBetween(restaurantId, start, end);

        return new RevenueReportDto(
                revenue == null ? BigDecimal.ZERO : revenue,
                count == null ? 0 : count,
                start + " → " + end
        );
    }

    @Override
    public RevenueReportDto reportByDay(String email, LocalDate date) {
        UUID id = getRestaurantId(email);
        return build(id, startOfDay(date), endOfDay(date));
    }

    @Override
    public RevenueReportDto reportByWeek(String email, int year, int week) {

        LocalDate start = LocalDate.ofYearDay(year, 1)
                .with(IsoFields.WEEK_OF_WEEK_BASED_YEAR, week)
                .with(DayOfWeek.MONDAY);

        LocalDate end = start.plusDays(6);

        UUID id = getRestaurantId(email);
        return build(id, startOfDay(start), endOfDay(end));
    }

    @Override
    public RevenueReportDto reportByMonth(String email, int year, int month) {

        LocalDate start = LocalDate.of(year, month, 1);
        LocalDate end = start.withDayOfMonth(start.lengthOfMonth());

        UUID id = getRestaurantId(email);
        return build(id, startOfDay(start), endOfDay(end));
    }
}
