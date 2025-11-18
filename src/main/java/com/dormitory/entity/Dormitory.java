package com.dormitory.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "dormitories")
public class Dormitory {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @NotBlank(message = "宿舍楼不能为空")
    @Size(max = 10, message = "宿舍楼长度不能超过10个字符")
    private String building; // A、B、C楼
    
    @NotBlank(message = "宿舍号不能为空")
    @Size(max = 20, message = "宿舍号长度不能超过20个字符")
    @Column(unique = true)
    private String roomNumber; // 1、2、3、4、5号房间
    
    @NotBlank(message = "完整宿舍号不能为空")
    @Size(max = 20, message = "完整宿舍号长度不能超过20个字符")
    private String fullRoomNumber; // A1、A2、B1、B2等完整编号
    
    @NotNull(message = "性别不能为空")
    @Enumerated(EnumType.STRING)
    private Student.Gender gender;
    
    @Min(value = 1, message = "容量必须大于0")
    @Max(value = 10, message = "容量不能超过10人")
    private Integer capacity = 7; // 默认7人寝室
    
    @Min(value = 0, message = "已分配人数不能为负数")
    private Integer assignedCount = 0;
    
    @Enumerated(EnumType.STRING)
    private DormitoryStatus status = DormitoryStatus.AVAILABLE;
    
    @Column(length = 500)
    private String description;
    
    @OneToMany(mappedBy = "assignedDormitory", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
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
    
    // 检查宿舍是否已满
    public boolean isFull() {
        return assignedCount >= capacity;
    }
    
    // 检查宿舍是否可用
    public boolean isAvailable() {
        return status == DormitoryStatus.AVAILABLE && !isFull();
    }
    
    // 添加学生到宿舍
    public void addStudent(Student student) {
        if (isFull()) {
            throw new IllegalStateException("宿舍已满，无法添加更多学生");
        }
        if (student.getGender() != this.gender) {
            throw new IllegalStateException("学生性别与宿舍性别要求不匹配");
        }
        
        students.add(student);
        student.setAssignedDormitory(this);
        student.setRoomNumber(this.roomNumber);
        assignedCount++;
        
        if (isFull()) {
            status = DormitoryStatus.FULL;
        }
    }
    
    // 移除学生
    public void removeStudent(Student student) {
        if (students.remove(student)) {
            student.setAssignedDormitory(null);
            student.setRoomNumber(null);
            assignedCount--;
            
            if (status == DormitoryStatus.FULL) {
                status = DormitoryStatus.AVAILABLE;
            }
        }
    }
    
    // 枚举定义
    public enum DormitoryStatus {
        AVAILABLE("可用"),
        FULL("已满"),
        MAINTENANCE("维护中"),
        CLOSED("已关闭");
        
        private final String description;
        
        DormitoryStatus(String description) {
            this.description = description;
        }
        
        public String getDescription() {
            return description;
        }
    }
    
    // 构造函数
    public Dormitory() {}
    
    public Dormitory(String building, String roomNumber, Student.Gender gender, 
                     Integer capacity, String description) {
        this.building = building;
        this.roomNumber = roomNumber;
        this.gender = gender;
        this.capacity = capacity;
        this.assignedCount = 0;
        this.status = DormitoryStatus.AVAILABLE;
        this.description = description;
        this.students = new ArrayList<>();
        this.createdAt = LocalDateTime.now();
        this.updatedAt = LocalDateTime.now();
    }
    
    // Getters and Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    
    public String getBuilding() { return building; }
    public void setBuilding(String building) { this.building = building; }
    
    public String getRoomNumber() { return roomNumber; }
    public void setRoomNumber(String roomNumber) { this.roomNumber = roomNumber; }
    
    public String getFullRoomNumber() { return fullRoomNumber; }
    public void setFullRoomNumber(String fullRoomNumber) { this.fullRoomNumber = fullRoomNumber; }
    
    public Student.Gender getGender() { return gender; }
    public void setGender(Student.Gender gender) { this.gender = gender; }
    
    public Integer getCapacity() { return capacity; }
    public void setCapacity(Integer capacity) { this.capacity = capacity; }
    
    public Integer getAssignedCount() { return assignedCount; }
    public void setAssignedCount(Integer assignedCount) { this.assignedCount = assignedCount; }
    
    public DormitoryStatus getStatus() { return status; }
    public void setStatus(DormitoryStatus status) { this.status = status; }
    
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    
    public List<Student> getStudents() { return students; }
    public void setStudents(List<Student> students) { this.students = students; }
    
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
    
    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }
}
