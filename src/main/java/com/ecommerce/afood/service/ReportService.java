package com.ecommerce.afood.service;

import com.ecommerce.afood.dto.RevenueReportDto;

import java.time.LocalDate;

public interface ReportService {
    /**
     * Báo cáo doanh thu theo ngày
     *
     * @param email email tài khoản nhà hàng (xác định restaurantId)
     * @param day ngày cần thống kê
     * @return RevenueReportDto
     */
    RevenueReportDto reportByDay(String email, LocalDate day);

    /**
     * Báo cáo doanh thu theo tuần
     *
     * @param email email nhà hàng
     * @param year năm (ví dụ 2025)
     * @param week số tuần ISO (1–52)
     * @return RevenueReportDto
     */
    RevenueReportDto reportByWeek(String email, int year, int week);

    /**
     * Báo cáo doanh thu theo tháng
     *
     * @param email email nhà hàng
     * @param year năm
     * @param month tháng (1–12)
     * @return RevenueReportDto
     */
    RevenueReportDto reportByMonth(String email, int year, int month);
}
