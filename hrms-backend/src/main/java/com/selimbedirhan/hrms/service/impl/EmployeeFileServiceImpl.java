package com.selimbedirhan.hrms.service.impl;

import com.selimbedirhan.hrms.dto.EmployeeFileResponse;
import com.selimbedirhan.hrms.entity.Employee;
import com.selimbedirhan.hrms.entity.EmployeeFile;
import com.selimbedirhan.hrms.exception.ResourceNotFoundException;
import com.selimbedirhan.hrms.mapper.EmployeeFileMapper;
import com.selimbedirhan.hrms.repository.EmployeeFileRepository;
import com.selimbedirhan.hrms.repository.EmployeeRepository;
import com.selimbedirhan.hrms.service.EmployeeFileService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.nio.file.*;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class EmployeeFileServiceImpl implements EmployeeFileService {

    private final EmployeeRepository employeeRepository;
    private final EmployeeFileRepository employeeFileRepository;
    private final EmployeeFileMapper fileMapper;

    @Value("${file.upload-dir}")
    private String uploadDir;

    @Override
    public EmployeeFileResponse uploadFile(Long employeeId, MultipartFile file) {
        Employee employee = employeeRepository.findById(employeeId)
                .orElseThrow(() -> new ResourceNotFoundException("Employee not found. ID: " + employeeId));

        String fileName = UUID.randomUUID() + "_" + file.getOriginalFilename();
        Path filePath = Paths.get(uploadDir + File.separator + fileName);

        try {
            Files.createDirectories(filePath.getParent());
            file.transferTo(filePath.toFile());
        } catch (IOException e) {
            throw new RuntimeException("Dosya yüklenemedi: " + e.getMessage());
        }

        EmployeeFile savedFile = employeeFileRepository.save(EmployeeFile.builder()
                .fileName(file.getOriginalFilename())
                .fileType(file.getContentType())
                .fileUrl("/files/" + fileName)
                .employee(employee)
                .build());

        return fileMapper.toResponse(savedFile);
    }

    @Override
    public List<EmployeeFileResponse> getFilesByEmployeeId(Long employeeId) {
        return employeeFileRepository.findAllByEmployeeId(employeeId)
                .stream()
                .map(fileMapper::toResponse)
                .toList();
    }

    @Override
    public void deleteFile(Long fileId) {
        EmployeeFile file = employeeFileRepository.findById(fileId)
                .orElseThrow(() -> new ResourceNotFoundException("File not found. ID: " + fileId));

        try {
            Files.deleteIfExists(Paths.get(uploadDir + File.separator + new File(file.getFileUrl()).getName()));
        } catch (IOException e) {
            throw new RuntimeException("Dosya silinemedi: " + e.getMessage());
        }

        employeeFileRepository.deleteById(fileId);
    }
}
