package com.selimbedirhan.hrms.dto;

import com.selimbedirhan.hrms.entity.LeaveStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class LeaveResponse {
    private Long id;
    private LocalDate startDate;
    private LocalDate endDate;
    private int totalDays;
    private String employeeFullName;
    private LeaveStatus status;
}
