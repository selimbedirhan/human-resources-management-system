package com.selimbedirhan.hrms.mapper;

import com.selimbedirhan.hrms.dto.EmployeeResponse;
import com.selimbedirhan.hrms.entity.Employee;
import com.selimbedirhan.hrms.repository.LeaveRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class EmployeeMapper {
    private final LeaveRepository leaveRepository;

    public EmployeeResponse toResponse(Employee e) {

        int usedLeaveDays = leaveRepository.getTotalLeaveDaysByEmployee(e);
        return EmployeeResponse.builder()
                .id(e.getId())
                .firstName(e.getFirstName())
                .lastName(e.getLastName())
                .email(e.getEmail())
                .phone(e.getPhone())
                .position(e.getPosition())
                .status(e.getStatus())
                .startDate(e.getStartDate())
                .endDate(e.getEndDate())
                .departmentId(e.getDepartment().getId())
                .remainingLeaveDays(20 - usedLeaveDays)
                .departmentName(e.getDepartment() != null ? e.getDepartment().getName() : null)
                .build();
    }
}


