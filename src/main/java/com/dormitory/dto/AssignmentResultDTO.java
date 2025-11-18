package com.dormitory.dto;

import com.dormitory.entity.Student;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

public class AssignmentResultDTO {
    
    private Long id;
    private String batchName;
    private String className;
    private Student.Gender gender;
    private String assignmentDetails; // JSON格式的分配详情
    private String aiAnalysis;
    private AssignmentResultStatus status;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    
    // 扩展字段，用于前端显示
    private List<DormitoryAssignmentDTO> dormitoryAssignments;
    private Map<String, Object> statistics;
    
    public enum AssignmentResultStatus {
        PENDING, PROCESSING, COMPLETED, FAILED
    }
    
    public static class DormitoryAssignmentDTO {
        private String dormitoryId;
        private String roomNumber;
        private String building;
        private List<StudentInfoDTO> students;
        private String compatibilityScore; // 兼容性评分
        private String aiAnalysis; // 该宿舍的AI分析
        
        // Getters and Setters
        public String getDormitoryId() { return dormitoryId; }
        public void setDormitoryId(String dormitoryId) { this.dormitoryId = dormitoryId; }
        
        public String getRoomNumber() { return roomNumber; }
        public void setRoomNumber(String roomNumber) { this.roomNumber = roomNumber; }
        
        public String getBuilding() { return building; }
        public void setBuilding(String building) { this.building = building; }
        
        public List<StudentInfoDTO> getStudents() { return students; }
        public void setStudents(List<StudentInfoDTO> students) { this.students = students; }
        
        public String getCompatibilityScore() { return compatibilityScore; }
        public void setCompatibilityScore(String compatibilityScore) { this.compatibilityScore = compatibilityScore; }
        
        public String getAiAnalysis() { return aiAnalysis; }
        public void setAiAnalysis(String aiAnalysis) { this.aiAnalysis = aiAnalysis; }
    }
    
    public static class StudentInfoDTO {
        private Long id;
        private String name;
        private String studentNumber;
        private String interests;
        private Student.SleepSchedule sleepSchedule;
        private Student.GamingPreference gamingPreference;
        private Student.BathingFrequency bathingFrequency;
        private Student.sportPreference sportPreference;
        private Student.PhotographyPreference photographyPreference;
        
        // Getters and Setters
        public Long getId() { return id; }
        public void setId(Long id) { this.id = id; }
        
        public String getName() { return name; }
        public void setName(String name) { this.name = name; }
        
        public String getStudentNumber() { return studentNumber; }
        public void setStudentNumber(String studentNumber) { this.studentNumber = studentNumber; }
        
        public String getInterests() { return interests; }
        public void setInterests(String interests) { this.interests = interests; }
        
        public Student.SleepSchedule getSleepSchedule() { return sleepSchedule; }
        public void setSleepSchedule(Student.SleepSchedule sleepSchedule) { this.sleepSchedule = sleepSchedule; }
        
        public Student.GamingPreference getGamingPreference() { return gamingPreference; }
        public void setGamingPreference(Student.GamingPreference gamingPreference) { this.gamingPreference = gamingPreference; }
        
        public Student.BathingFrequency getBathingFrequency() { return bathingFrequency; }
        public void setBathingFrequency(Student.BathingFrequency bathingFrequency) { this.bathingFrequency = bathingFrequency; }
        
        public Student.sportPreference getSportPreference() { return sportPreference; }
        public void setSportPreference(Student.sportPreference sportPreference) { this.sportPreference = sportPreference; }
        
        public Student.PhotographyPreference getPhotographyPreference() { return photographyPreference; }
        public void setPhotographyPreference(Student.PhotographyPreference photographyPreference) { this.photographyPreference = photographyPreference; }
    }
    
    // Getters and Setters for AssignmentResultDTO
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    
    public String getBatchName() { return batchName; }
    public void setBatchName(String batchName) { this.batchName = batchName; }
    
    public String getClassName() { return className; }
    public void setClassName(String className) { this.className = className; }
    
    public Student.Gender getGender() { return gender; }
    public void setGender(Student.Gender gender) { this.gender = gender; }
    
    public String getAssignmentDetails() { return assignmentDetails; }
    public void setAssignmentDetails(String assignmentDetails) { this.assignmentDetails = assignmentDetails; }
    
    public String getAiAnalysis() { return aiAnalysis; }
    public void setAiAnalysis(String aiAnalysis) { this.aiAnalysis = aiAnalysis; }
    
    public AssignmentResultStatus getStatus() { return status; }
    public void setStatus(AssignmentResultStatus status) { this.status = status; }
    
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
    
    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }
    
    public List<DormitoryAssignmentDTO> getDormitoryAssignments() { return dormitoryAssignments; }
    public void setDormitoryAssignments(List<DormitoryAssignmentDTO> dormitoryAssignments) { this.dormitoryAssignments = dormitoryAssignments; }
    
    public Map<String, Object> getStatistics() { return statistics; }
    public void setStatistics(Map<String, Object> statistics) { this.statistics = statistics; }
}
