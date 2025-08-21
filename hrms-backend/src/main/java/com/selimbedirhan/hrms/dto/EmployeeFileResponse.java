package com.selimbedirhan.hrms.dto;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class EmployeeFileResponse {
    private Long id;
    private String fileName;
    private String fileType;
    private String fileUrl;
}
