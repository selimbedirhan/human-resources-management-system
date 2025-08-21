package com.selimbedirhan.hrms.dto;

import com.selimbedirhan.hrms.entity.Status;
import lombok.*;

import java.time.LocalDate;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class EmployeeResponse {

    private Long id;
    private String firstName;
    private String lastName;
    private String email;
    private String phone;
    private String position;
    private Status status;
    private LocalDate startDate;
    private LocalDate endDate;
    private String departmentName;
    private Integer remainingLeaveDays;
    private Long departmentId;
}
