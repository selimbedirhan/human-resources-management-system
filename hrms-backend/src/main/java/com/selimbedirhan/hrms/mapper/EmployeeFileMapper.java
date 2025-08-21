package com.selimbedirhan.hrms.mapper;

import com.selimbedirhan.hrms.dto.EmployeeFileResponse;
import com.selimbedirhan.hrms.entity.EmployeeFile;
import org.springframework.stereotype.Component;

@Component
public class EmployeeFileMapper {
    public EmployeeFileResponse toResponse(EmployeeFile file) {
        if (file == null) return null;
        return EmployeeFileResponse.builder()
                .id(file.getId())
                .fileName(file.getFileName())
                .fileType(file.getFileType())
                .fileUrl(file.getFileUrl())
                .build();
    }
}
