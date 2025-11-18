package com.dormitory.service;

import com.dormitory.entity.AssignmentResult;
import com.dormitory.entity.Student;
import com.dormitory.repository.AssignmentResultRepository;
import com.dormitory.repository.StudentRepository;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;


import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.stereotype.Service;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.time.format.DateTimeFormatter;
import java.util.List;

@Service


public class ExportService {
    private static final Logger log = LoggerFactory.getLogger(ExportService.class);    
    private final StudentRepository studentRepository;
    private final AssignmentResultRepository assignmentResultRepository;
    private final ObjectMapper objectMapper;
    
    public ExportService(StudentRepository studentRepository, AssignmentResultRepository assignmentResultRepository, ObjectMapper objectMapper) {
        this.studentRepository = studentRepository;
        this.assignmentResultRepository = assignmentResultRepository;
        this.objectMapper = objectMapper;
    }    
    /**
     * 导出学生信息到Excel
     */
    public byte[] exportStudentsToExcel(String className, Student.Gender gender) {
        try (Workbook workbook = new XSSFWorkbook()) {
            Sheet sheet = workbook.createSheet("学生信息");
            
            // 创建标题行
            Row headerRow = sheet.createRow(0);
            String[] headers = {
                    "姓名", "学号", "性别", "班级", "手机号", "邮箱",
                    "睡觉时间", "游戏偏好", "洗澡频率", "篮球偏好", "摄影偏好",
                    "兴趣爱好", "其他信息", "分配状态", "宿舍号", "创建时间"
            };
            
            CellStyle headerStyle = workbook.createCellStyle();
            Font headerFont = workbook.createFont();
            headerFont.setBold(true);
            headerStyle.setFont(headerFont);
            headerStyle.setFillForegroundColor(IndexedColors.GREY_25_PERCENT.getIndex());
            headerStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);
            
            for (int i = 0; i < headers.length; i++) {
                Cell cell = headerRow.createCell(i);
                cell.setCellValue(headers[i]);
                cell.setCellStyle(headerStyle);
            }
            
            // 获取学生数据
            List<Student> students;
            if (className != null && gender != null) {
                students = studentRepository.findByClassNameAndGender(className, gender);
            } else if (className != null) {
                students = studentRepository.findByClassName(className);
            } else if (gender != null) {
                students = studentRepository.findByGender(gender);
            } else {
                students = studentRepository.findAll();
            }
            
            // 填充数据
            int rowNum = 1;
            for (Student student : students) {
                Row row = sheet.createRow(rowNum++);
                
                row.createCell(0).setCellValue(student.getName());
                row.createCell(1).setCellValue(student.getStudentNumber());
                row.createCell(2).setCellValue(student.getGender().name());
                row.createCell(3).setCellValue(student.getClassName());
                row.createCell(4).setCellValue(student.getPhone() != null ? student.getPhone() : "");
                row.createCell(5).setCellValue(student.getEmail() != null ? student.getEmail() : "");
                row.createCell(6).setCellValue(student.getSleepSchedule() != null ? student.getSleepSchedule().getDescription() : "");
                row.createCell(7).setCellValue(student.getGamingPreference() != null ? student.getGamingPreference().getDescription() : "");
                row.createCell(8).setCellValue(student.getBathingFrequency() != null ? student.getBathingFrequency().getDescription() : "");
                row.createCell(9).setCellValue(student.getsportPreference() != null ? student.getsportPreference().getDescription() : "");
                row.createCell(10).setCellValue(student.getPhotographyPreference() != null ? student.getPhotographyPreference().getDescription() : "");
                row.createCell(11).setCellValue(formatInterests(student.getInterests()));
                row.createCell(12).setCellValue(student.getAdditionalInfo() != null ? student.getAdditionalInfo() : "");
                row.createCell(13).setCellValue(student.getAssignmentStatus().getDescription());
                row.createCell(14).setCellValue(student.getRoomNumber() != null ? student.getRoomNumber() : "");
                row.createCell(15).setCellValue(student.getCreatedAt().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")));
            }
            
            // 自动调整列宽
            for (int i = 0; i < headers.length; i++) {
                sheet.autoSizeColumn(i);
            }
            
            // 转换为字节数组
            ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
            workbook.write(outputStream);
            return outputStream.toByteArray();
            
        } catch (IOException e) {
            log.error("导出学生信息失败", e);
            throw new RuntimeException("导出学生信息失败", e);
        }
    }
    
    /**
     * 根据批次ID导出分配结果到Excel
     */
    public byte[] exportAssignmentResultsByBatchId(String batchId) {
        try (Workbook workbook = new XSSFWorkbook()) {
            List<AssignmentResult> assignmentResults = assignmentResultRepository.findByBatchName(batchId);
            
            if (assignmentResults.isEmpty()) {
                throw new IllegalArgumentException("未找到批次为 " + batchId + " 的分配结果");
            }
            
            // 创建分配结果概览表
            Sheet overviewSheet = workbook.createSheet("分配概览");
            createBatchOverviewSheet(overviewSheet, assignmentResults, workbook);
            
            // 创建详细分配表
            Sheet detailSheet = workbook.createSheet("详细分配");
            createBatchDetailSheet(detailSheet, assignmentResults, workbook);
            
            // 写入字节数组
            try (ByteArrayOutputStream outputStream = new ByteArrayOutputStream()) {
                workbook.write(outputStream);
                return outputStream.toByteArray();
            }
            
        } catch (IOException e) {
            log.error("导出分配结果失败", e);
            throw new RuntimeException("导出分配结果失败", e);
        }
    }
    
    /**
     * 导出分配结果到Excel
     */
    public byte[] exportAssignmentResultsToExcel(Long assignmentResultId) {
        try (Workbook workbook = new XSSFWorkbook()) {
            AssignmentResult assignmentResult = assignmentResultRepository.findById(assignmentResultId)
                    .orElseThrow(() -> new IllegalArgumentException("分配结果不存在: " + assignmentResultId));
            
            // 创建分配结果概览表
            Sheet overviewSheet = workbook.createSheet("分配概览");
            createOverviewSheet(overviewSheet, assignmentResult, workbook);
            
            // 创建详细分配表
            Sheet detailSheet = workbook.createSheet("详细分配");
            createDetailSheet(detailSheet, assignmentResult, workbook);
            
            // 转换为字节数组
            ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
            workbook.write(outputStream);
            return outputStream.toByteArray();
            
        } catch (IOException e) {
            log.error("导出分配结果失败", e);
            throw new RuntimeException("导出分配结果失败", e);
        }
    }
    
    /**
     * 创建概览表
     */
    private void createOverviewSheet(Sheet sheet, AssignmentResult assignmentResult, Workbook workbook) {
        CellStyle headerStyle = createHeaderStyle(workbook);
        
        // 基本信息
        int rowNum = 0;
        Row row = sheet.createRow(rowNum++);
        Cell cell = row.createCell(0);
        cell.setCellValue("分配批次");
        cell.setCellStyle(headerStyle);
        row.createCell(1).setCellValue(assignmentResult.getBatchName());
        
        row = sheet.createRow(rowNum++);
        cell = row.createCell(0);
        cell.setCellValue("班级");
        cell.setCellStyle(headerStyle);
        row.createCell(1).setCellValue(assignmentResult.getClassName());
        
        row = sheet.createRow(rowNum++);
        cell = row.createCell(0);
        cell.setCellValue("性别");
        cell.setCellStyle(headerStyle);
        row.createCell(1).setCellValue(assignmentResult.getGender().name());
        
        row = sheet.createRow(rowNum++);
        cell = row.createCell(0);
        cell.setCellValue("分配时间");
        cell.setCellStyle(headerStyle);
        row.createCell(1).setCellValue(assignmentResult.getCreatedAt().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")));
        
        row = sheet.createRow(rowNum++);
        cell = row.createCell(0);
        cell.setCellValue("状态");
        cell.setCellStyle(headerStyle);
        row.createCell(1).setCellValue(assignmentResult.getStatus().getDescription());
        
        // 解析分配详情
        if (assignmentResult.getAssignmentDetails() != null) {
            try {
                JsonNode details = objectMapper.readTree(assignmentResult.getAssignmentDetails());
                
                row = sheet.createRow(rowNum++);
                cell = row.createCell(0);
                cell.setCellValue("分配宿舍数");
                cell.setCellStyle(headerStyle);
                row.createCell(1).setCellValue(details.get("totalDormitories").asInt());
                
                row = sheet.createRow(rowNum++);
                cell = row.createCell(0);
                cell.setCellValue("分配学生数");
                cell.setCellStyle(headerStyle);
                row.createCell(1).setCellValue(details.get("totalStudents").asInt());
                
            } catch (JsonProcessingException e) {
                log.warn("解析分配详情失败", e);
            }
        }
        
        // AI分析结果
        if (assignmentResult.getAiAnalysis() != null && !assignmentResult.getAiAnalysis().trim().isEmpty()) {
            rowNum += 2;
            row = sheet.createRow(rowNum++);
            cell = row.createCell(0);
            cell.setCellValue("AI分析结果");
            cell.setCellStyle(headerStyle);
            
            row = sheet.createRow(rowNum++);
            Cell analysisCell = row.createCell(0);
            analysisCell.setCellValue(assignmentResult.getAiAnalysis());
            
            // 设置AI分析单元格样式
            CellStyle analysisStyle = workbook.createCellStyle();
            analysisStyle.setWrapText(true);
            analysisStyle.setVerticalAlignment(VerticalAlignment.TOP);
            analysisCell.setCellStyle(analysisStyle);
        }
        
        // 自动调整列宽
        sheet.autoSizeColumn(0);
        sheet.autoSizeColumn(1);
    }
    
    /**
     * 创建详细分配表
     */
    private void createDetailSheet(Sheet sheet, AssignmentResult assignmentResult, Workbook workbook) {
        CellStyle headerStyle = createHeaderStyle(workbook);
        
        // 创建标题行
        Row headerRow = sheet.createRow(0);
        String[] headers = {
                "宿舍楼", "宿舍号", "学生姓名", "学号", "睡觉时间", "游戏偏好", 
                "洗澡频率", "篮球偏好", "摄影偏好", "兴趣爱好"
        };
        
        for (int i = 0; i < headers.length; i++) {
            Cell cell = headerRow.createCell(i);
            cell.setCellValue(headers[i]);
            cell.setCellStyle(headerStyle);
        }
        
        // 解析分配详情并填充数据
        if (assignmentResult.getAssignmentDetails() != null) {
            try {
                JsonNode details = objectMapper.readTree(assignmentResult.getAssignmentDetails());
                JsonNode dormitories = details.get("dormitories");
                
                int rowNum = 1;
                for (JsonNode dormitory : dormitories) {
                    String building = dormitory.get("building").asText();
                    String roomNumber = dormitory.get("roomNumber").asText();
                    JsonNode students = dormitory.get("students");
                    
                    for (JsonNode student : students) {
                        Row row = sheet.createRow(rowNum++);
                        
                        row.createCell(0).setCellValue(building);
                        row.createCell(1).setCellValue(roomNumber);
                        row.createCell(2).setCellValue(student.get("name").asText());
                        row.createCell(3).setCellValue(student.get("studentNumber").asText());
                        
                        // 获取学生详细信息
                        Student studentEntity = studentRepository.findByStudentNumber(student.get("studentNumber").asText()).orElse(null);
                        if (studentEntity != null) {
                            row.createCell(4).setCellValue(studentEntity.getSleepSchedule() != null ? studentEntity.getSleepSchedule().getDescription() : "");
                            row.createCell(5).setCellValue(studentEntity.getGamingPreference() != null ? studentEntity.getGamingPreference().getDescription() : "");
                            row.createCell(6).setCellValue(studentEntity.getBathingFrequency() != null ? studentEntity.getBathingFrequency().getDescription() : "");
                            row.createCell(7).setCellValue(studentEntity.getsportPreference() != null ? studentEntity.getsportPreference().getDescription() : "");
                            row.createCell(8).setCellValue(studentEntity.getPhotographyPreference() != null ? studentEntity.getPhotographyPreference().getDescription() : "");
                            row.createCell(9).setCellValue(formatInterests(studentEntity.getInterests()));
                        }
                    }
                }
                
            } catch (JsonProcessingException e) {
                log.warn("解析分配详情失败", e);
            }
        }
        
        // 自动调整列宽
        for (int i = 0; i < headers.length; i++) {
            sheet.autoSizeColumn(i);
        }
    }
    
    /**
     * 创建标题样式
     */
    private CellStyle createHeaderStyle(Workbook workbook) {
        CellStyle headerStyle = workbook.createCellStyle();
        Font headerFont = workbook.createFont();
        headerFont.setBold(true);
        headerStyle.setFont(headerFont);
        headerStyle.setFillForegroundColor(IndexedColors.GREY_25_PERCENT.getIndex());
        headerStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);
        return headerStyle;
    }
    
    /**
     * 格式化兴趣爱好
     */
    private String formatInterests(String interests) {
        if (interests == null || interests.isEmpty()) {
            return "";
        }
        
        try {
            @SuppressWarnings("unchecked")
            List<String> interestList = objectMapper.readValue(interests, List.class);
            return String.join("、", interestList);
        } catch (JsonProcessingException e) {
            return interests;
        }
    }
    
    /**
     * 导出所有分配结果到Excel
     */
    public byte[] exportAllAssignmentResultsToExcel() {
        try (Workbook workbook = new XSSFWorkbook()) {
            List<AssignmentResult> results = assignmentResultRepository.findAllOrderByCreatedAtDesc();
            
            Sheet sheet = workbook.createSheet("所有分配结果");
            
            // 创建标题行
            Row headerRow = sheet.createRow(0);
            String[] headers = {
                    "批次名称", "班级", "性别", "分配时间", "状态", "宿舍数", "学生数", "AI分析"
            };
            
            CellStyle headerStyle = createHeaderStyle(workbook);
            for (int i = 0; i < headers.length; i++) {
                Cell cell = headerRow.createCell(i);
                cell.setCellValue(headers[i]);
                cell.setCellStyle(headerStyle);
            }
            
            // 填充数据
            int rowNum = 1;
            for (AssignmentResult result : results) {
                Row row = sheet.createRow(rowNum++);
                
                row.createCell(0).setCellValue(result.getBatchName());
                row.createCell(1).setCellValue(result.getClassName());
                row.createCell(2).setCellValue(result.getGender().name());
                row.createCell(3).setCellValue(result.getCreatedAt().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")));
                row.createCell(4).setCellValue(result.getStatus().getDescription());
                
                // 解析分配详情
                if (result.getAssignmentDetails() != null) {
                    try {
                        JsonNode details = objectMapper.readTree(result.getAssignmentDetails());
                        row.createCell(5).setCellValue(details.get("totalDormitories").asInt());
                        row.createCell(6).setCellValue(details.get("totalStudents").asInt());
                    } catch (JsonProcessingException e) {
                        row.createCell(5).setCellValue(0);
                        row.createCell(6).setCellValue(0);
                    }
                } else {
                    row.createCell(5).setCellValue(0);
                    row.createCell(6).setCellValue(0);
                }
                
                row.createCell(7).setCellValue(result.getAiAnalysis() != null && !result.getAiAnalysis().trim().isEmpty() ? "是" : "否");
            }
            
            // 自动调整列宽
            for (int i = 0; i < headers.length; i++) {
                sheet.autoSizeColumn(i);
            }
            
            // 转换为字节数组
            ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
            workbook.write(outputStream);
            return outputStream.toByteArray();
            
        } catch (IOException e) {
            log.error("导出所有分配结果失败", e);
            throw new RuntimeException("导出所有分配结果失败", e);
        }
    }
    
    /**
     * 创建批次概览表
     */
    private void createBatchOverviewSheet(Sheet sheet, List<AssignmentResult> results, Workbook workbook) {
        // 创建标题行
        Row headerRow = sheet.createRow(0);
        String[] headers = {"批次名称", "班级", "性别", "创建时间", "状态", "宿舍数量", "学生数量", "使用AI分析"};
        
        CellStyle headerStyle = workbook.createCellStyle();
        Font headerFont = workbook.createFont();
        headerFont.setBold(true);
        headerStyle.setFont(headerFont);
        
        for (int i = 0; i < headers.length; i++) {
            Cell cell = headerRow.createCell(i);
            cell.setCellValue(headers[i]);
            cell.setCellStyle(headerStyle);
        }
        
        // 填充数据
        int rowNum = 1;
        for (AssignmentResult result : results) {
            Row row = sheet.createRow(rowNum++);
            row.createCell(0).setCellValue(result.getBatchName());
            row.createCell(1).setCellValue(result.getClassName());
            row.createCell(2).setCellValue(result.getGender() == Student.Gender.MALE ? "男" : "女");
            row.createCell(3).setCellValue(result.getCreatedAt().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")));
            row.createCell(4).setCellValue(result.getStatus().getDescription());
            
            // 解析分配详情
            if (result.getAssignmentDetails() != null) {
                try {
                    JsonNode details = objectMapper.readTree(result.getAssignmentDetails());
                    row.createCell(5).setCellValue(details.get("totalDormitories").asInt());
                    row.createCell(6).setCellValue(details.get("totalStudents").asInt());
                } catch (JsonProcessingException e) {
                    row.createCell(5).setCellValue(0);
                    row.createCell(6).setCellValue(0);
                }
            } else {
                row.createCell(5).setCellValue(0);
                row.createCell(6).setCellValue(0);
            }
            
            row.createCell(7).setCellValue(result.getAiAnalysis() != null && !result.getAiAnalysis().trim().isEmpty() ? "是" : "否");
        }
        
        // 自动调整列宽
        for (int i = 0; i < headers.length; i++) {
            sheet.autoSizeColumn(i);
        }
    }
    
    /**
     * 创建批次详细分配表
     */
    private void createBatchDetailSheet(Sheet sheet, List<AssignmentResult> results, Workbook workbook) {
        // 创建标题行
        Row headerRow = sheet.createRow(0);
        String[] headers = {"批次名称", "班级", "姓名", "学号", "性别", "宿舍楼", "宿舍号", "完整编号", "分配时间"};
        
        CellStyle headerStyle = workbook.createCellStyle();
        Font headerFont = workbook.createFont();
        headerFont.setBold(true);
        headerStyle.setFont(headerFont);
        
        for (int i = 0; i < headers.length; i++) {
            Cell cell = headerRow.createCell(i);
            cell.setCellValue(headers[i]);
            cell.setCellStyle(headerStyle);
        }
        
        // 填充数据
        int rowNum = 1;
        for (AssignmentResult result : results) {
            if (result.getAssignmentDetails() != null) {
                try {
                    JsonNode details = objectMapper.readTree(result.getAssignmentDetails());
                    JsonNode assignments = details.get("assignments");
                    
                    if (assignments != null && assignments.isArray()) {
                        for (JsonNode assignment : assignments) {
                            JsonNode students = assignment.get("students");
                            String dormitoryInfo = assignment.get("dormitory").asText();
                            
                            if (students != null && students.isArray()) {
                                for (JsonNode student : students) {
                                    Row row = sheet.createRow(rowNum++);
                                    row.createCell(0).setCellValue(result.getBatchName());
                                    row.createCell(1).setCellValue(result.getClassName());
                                    row.createCell(2).setCellValue(student.get("name").asText());
                                    row.createCell(3).setCellValue(student.get("studentNumber").asText());
                                    row.createCell(4).setCellValue(student.get("gender").asText());
                                    row.createCell(5).setCellValue(dormitoryInfo.split(" ")[0]); // 宿舍楼
                                    row.createCell(6).setCellValue(dormitoryInfo.split(" ")[1]); // 宿舍号
                                    row.createCell(7).setCellValue(dormitoryInfo); // 完整编号
                                    row.createCell(8).setCellValue(result.getCreatedAt().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")));
                                }
                            }
                        }
                    }
                } catch (JsonProcessingException e) {
                    log.warn("解析分配详情失败: {}", e.getMessage());
                }
            }
        }
        
        // 自动调整列宽
        for (int i = 0; i < headers.length; i++) {
            sheet.autoSizeColumn(i);
        }
    }
}
