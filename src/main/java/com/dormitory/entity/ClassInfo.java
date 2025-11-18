package com.dormitory.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "class_info")
public class ClassInfo {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @NotBlank(message = "班级名称不能为空")
    @Size(max = 50, message = "班级名称长度不能超过50个字符")
    @Column(unique = true)
    private String className;
    
    @NotNull(message = "性别不能为空")
    @Enumerated(EnumType.STRING)
    private Student.Gender gender;
    
    @Min(value = 1, message = "班级人数必须大于0")
    private Integer totalStudents = 0;
    
    @Min(value = 0, message = "已分配人数不能为负数")
    private Integer assignedStudents = 0;
    
    @Column(length = 500)
    private String description;
    
    @OneToMany(mappedBy = "className", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<Student> students = new ArrayList<>();
    
    @Column(name = "created_at")
    private LocalDateTime createdAt;
    
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;
    
    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
    }
    
    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }
    
    // 更新班级统计信息
    public void updateStatistics() {
        totalStudents = students.size();
        assignedStudents = (int) students.stream()
                .filter(s -> s.getAssignmentStatus() == Student.AssignmentStatus.ASSIGNED)
                .count();
    }
    
    // 构造函数
    public ClassInfo() {}
    
    public ClassInfo(String className, Student.Gender gender, String description) {
        this.className = className;
        this.gender = gender;
        this.totalStudents = 0;
        this.assignedStudents = 0;
        this.description = description;
        this.students = new ArrayList<>();
        this.createdAt = LocalDateTime.now();
        this.updatedAt = LocalDateTime.now();
    }
    
    // Getters and Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    
    public String getClassName() { return className; }
    public void setClassName(String className) { this.className = className; }
    
    public Student.Gender getGender() { return gender; }
    public void setGender(Student.Gender gender) { this.gender = gender; }
    
    public Integer getTotalStudents() { return totalStudents; }
    public void setTotalStudents(Integer totalStudents) { this.totalStudents = totalStudents; }
    
    public Integer getAssignedStudents() { return assignedStudents; }
    public void setAssignedStudents(Integer assignedStudents) { this.assignedStudents = assignedStudents; }
    
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    
    public List<Student> getStudents() { return students; }
    public void setStudents(List<Student> students) { this.students = students; }
    
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
    
    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }
}
