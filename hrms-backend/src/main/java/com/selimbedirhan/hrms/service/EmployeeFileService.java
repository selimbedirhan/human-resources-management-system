package com.selimbedirhan.hrms.service;

import com.selimbedirhan.hrms.dto.EmployeeFileResponse;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

public interface EmployeeFileService {
    EmployeeFileResponse uploadFile(Long employeeId, MultipartFile file);
    List<EmployeeFileResponse> getFilesByEmployeeId(Long employeeId);
    void deleteFile(Long fileId);
}
