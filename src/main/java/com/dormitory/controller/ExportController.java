package com.dormitory.controller;

import com.dormitory.entity.Student;
import com.dormitory.service.ExportService;


import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

@RestController
@RequestMapping("/api/export")


@CrossOrigin(origins = "*")
public class ExportController {
    private static final Logger log = LoggerFactory.getLogger(ExportController.class);    
    private final ExportService exportService;
    
    public ExportController(ExportService exportService) {
        this.exportService = exportService;
    }
    
    /**
     * 导出学生信息到Excel
     */
    @GetMapping("/students/excel")
    @PreAuthorize("hasRole('ADMIN') or hasRole('ROOT')")
    public ResponseEntity<byte[]> exportStudentsToExcel(
            @RequestParam(required = false) String className,
            @RequestParam(required = false) Student.Gender gender) {
        try {
            byte[] excelData = exportService.exportStudentsToExcel(className, gender);
            
            String filename = generateFilename("学生信息", className, gender);
            
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_OCTET_STREAM);
            headers.setContentDispositionFormData("attachment", filename);
            headers.setContentLength(excelData.length);
            
            log.info("导出学生信息成功: {}", filename);
            return ResponseEntity.ok()
                    .headers(headers)
                    .body(excelData);
                    
        } catch (Exception e) {
            log.error("导出学生信息失败", e);
            return ResponseEntity.internalServerError().build();
        }
    }
    
    /**
     * 根据批次ID导出分配结果到Excel
     */
    @GetMapping("/assignment/{batchId}")
    public ResponseEntity<byte[]> exportAssignmentByBatchId(@PathVariable String batchId) {
        try {
            byte[] excelData = exportService.exportAssignmentResultsByBatchId(batchId);
            
            String filename = "宿舍分配结果_" + batchId + "_" + 
                    LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss")) + ".xlsx";
            
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_OCTET_STREAM);
            headers.setContentDispositionFormData("attachment", filename);
            headers.setContentLength(excelData.length);
            
            log.info("导出分配结果成功: {}", filename);
            return ResponseEntity.ok()
                    .headers(headers)
                    .body(excelData);
                    
        } catch (IllegalArgumentException e) {
            log.warn("导出分配结果失败: {}", e.getMessage());
            return ResponseEntity.notFound().build();
        } catch (Exception e) {
            log.error("导出分配结果失败", e);
            return ResponseEntity.internalServerError().build();
        }
    }
    
    /**
     * 导出分配结果到Excel
     */
    @GetMapping("/assignment-results/{id}/excel")
    public ResponseEntity<byte[]> exportAssignmentResultToExcel(@PathVariable Long id) {
        try {
            byte[] excelData = exportService.exportAssignmentResultsToExcel(id);
            
            String filename = "分配结果_" + id + "_" + 
                    LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss")) + ".xlsx";
            
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_OCTET_STREAM);
            headers.setContentDispositionFormData("attachment", filename);
            headers.setContentLength(excelData.length);
            
            log.info("导出分配结果成功: {}", filename);
            return ResponseEntity.ok()
                    .headers(headers)
                    .body(excelData);
                    
        } catch (IllegalArgumentException e) {
            log.warn("导出分配结果失败: {}", e.getMessage());
            return ResponseEntity.notFound().build();
        } catch (Exception e) {
            log.error("导出分配结果失败", e);
            return ResponseEntity.internalServerError().build();
        }
    }
    
    /**
     * 导出所有分配结果到Excel
     */
    @GetMapping("/all-assignment-results/excel")
    public ResponseEntity<byte[]> exportAllAssignmentResultsToExcel() {
        try {
            byte[] excelData = exportService.exportAllAssignmentResultsToExcel();
            
            String filename = "所有分配结果_" + 
                    LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss")) + ".xlsx";
            
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_OCTET_STREAM);
            headers.setContentDispositionFormData("attachment", filename);
            headers.setContentLength(excelData.length);
            
            log.info("导出所有分配结果成功: {}", filename);
            return ResponseEntity.ok()
                    .headers(headers)
                    .body(excelData);
                    
        } catch (Exception e) {
            log.error("导出所有分配结果失败", e);
            return ResponseEntity.internalServerError().build();
        }
    }
    
    /**
     * 生成文件名
     */
    private String generateFilename(String prefix, String className, Student.Gender gender) {
        StringBuilder filename = new StringBuilder(prefix);
        
        if (className != null && !className.trim().isEmpty()) {
            filename.append("_").append(className);
        }
        
        if (gender != null) {
            filename.append("_").append(gender.name());
        }
        
        filename.append("_").append(LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss")))
                .append(".xlsx");
        
        return filename.toString();
    }
}
