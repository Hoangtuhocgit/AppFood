package com.ecommerce.afood.controller;

import com.ecommerce.afood.dto.RevenueReportDto;
import com.ecommerce.afood.service.ReportService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;

@RestController
@RequestMapping("/api/v1/restaurants/report")
@RequiredArgsConstructor
@CrossOrigin("*")
public class ReportController {

    private final ReportService reportService;

    @GetMapping("/day")
    @PreAuthorize("hasRole('RESTAURANT')")
    public ResponseEntity<RevenueReportDto> reportDay(
            @RequestParam String date,
            Authentication auth
    ) {
        return ResponseEntity.ok(
                reportService.reportByDay(auth.getName(), LocalDate.parse(date))
        );
    }

    @GetMapping("/week")
    @PreAuthorize("hasRole('RESTAURANT')")
    public ResponseEntity<RevenueReportDto> reportWeek(
            @RequestParam int year,
            @RequestParam int week,
            Authentication auth
    ) {
        return ResponseEntity.ok(
                reportService.reportByWeek(auth.getName(), year, week)
        );
    }

    @GetMapping("/month")
    @PreAuthorize("hasRole('RESTAURANT')")
    public ResponseEntity<RevenueReportDto> reportMonth(
            @RequestParam int year,
            @RequestParam int month,
            Authentication auth
    ) {
        return ResponseEntity.ok(
                reportService.reportByMonth(auth.getName(), year, month)
        );
    }
}
