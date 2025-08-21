package com.selimbedirhan.hrms.mapper;

import com.selimbedirhan.hrms.dto.LeaveRequest;
import com.selimbedirhan.hrms.dto.LeaveResponse;
import com.selimbedirhan.hrms.dto.LeaveSummaryResponse;
import com.selimbedirhan.hrms.entity.Employee;
import com.selimbedirhan.hrms.entity.Leave;
import org.springframework.stereotype.Component;

import java.time.temporal.ChronoUnit;

@Component
public class LeaveMapper {

    // DTO → Entity
    public Leave toEntity(LeaveRequest request, Employee employee) {
        int totalDays = (int) ChronoUnit.DAYS.between(request.getStartDate(), request.getEndDate()) + 1;

        return Leave.builder()
                .startDate(request.getStartDate())
                .endDate(request.getEndDate())
                .totalDays(totalDays)
                .employee(employee)
                .build();
    }

    // Entity → DTO
    public LeaveResponse toResponse(Leave leave) {
        String fullName = leave.getEmployee().getFirstName() + " " + leave.getEmployee().getLastName();

        return LeaveResponse.builder()
                .id(leave.getId())
                .startDate(leave.getStartDate())
                .endDate(leave.getEndDate())
                .totalDays(leave.getTotalDays())
                .employeeFullName(fullName)
                .status(leave.getStatus())
                .build();
    }

    // LeaveSummaryResponse mapping
    public LeaveSummaryResponse toSummaryResponse(String employeeFullName, java.time.LocalDate startDate, java.time.LocalDate endDate, int totalDays, int remainingLeaveDays) {
        return LeaveSummaryResponse.builder()
                .employeeFullName(employeeFullName)
                .startDate(startDate)
                .endDate(endDate)
                .totalDays(totalDays)
                .remainingLeaveDays(remainingLeaveDays)
                .build();
    }
}
