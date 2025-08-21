package com.selimbedirhan.hrms.dto;

import lombok.*;

import java.time.LocalDate;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class LeaveSummaryResponse {
    private String employeeFullName;
    private LocalDate startDate;
    private LocalDate endDate;
    private int totalDays;
    private int remainingLeaveDays;
}
