package com.dormitory.dto;

import com.dormitory.entity.Student;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.util.List;

public class AssignmentRequestDTO {
    
    @NotBlank(message = "批次名称不能为空")
    private String batchName;
    
    @NotBlank(message = "班级名称不能为空")
    private String className;
    
    @NotNull(message = "性别不能为空")
    private Student.Gender gender;
    
    private List<String> availableDormitories; // 可选宿舍号列表，为空则使用所有可用宿舍
    
    private boolean useAiAnalysis = false; // 是否使用AI分析
    
    private String aiPrompt; // 自定义AI提示词
    
    // Getters and Setters
    public String getBatchName() { return batchName; }
    public void setBatchName(String batchName) { this.batchName = batchName; }
    
    public String getClassName() { return className; }
    public void setClassName(String className) { this.className = className; }
    
    public Student.Gender getGender() { return gender; }
    public void setGender(Student.Gender gender) { this.gender = gender; }
    
    public List<String> getAvailableDormitories() { return availableDormitories; }
    public void setAvailableDormitories(List<String> availableDormitories) { this.availableDormitories = availableDormitories; }
    
    public boolean isUseAiAnalysis() { return useAiAnalysis; }
    public void setUseAiAnalysis(boolean useAiAnalysis) { this.useAiAnalysis = useAiAnalysis; }
    
    public String getAiPrompt() { return aiPrompt; }
    public void setAiPrompt(String aiPrompt) { this.aiPrompt = aiPrompt; }
}
