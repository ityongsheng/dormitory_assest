package com.dormitory.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "students")
public class Student {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @NotBlank(message = "姓名不能为空")
    @Size(max = 50, message = "姓名长度不能超过50个字符")
    private String name;
    
    @NotBlank(message = "学号不能为空")
    @Size(max = 20, message = "学号长度不能超过20个字符")
    @Column(unique = true)
    private String studentNumber;
    
    @Size(max = 100, message = "密码长度不能超过100个字符")
    private String password; // 身份证号作为密码
    
    @NotNull(message = "性别不能为空")
    @Enumerated(EnumType.STRING)
    private Gender gender;
    
    @NotBlank(message = "班级不能为空")
    @Size(max = 50, message = "班级长度不能超过50个字符")
    private String className;
    
    @Pattern(regexp = "^1[3-9]\\d{9}$", message = "手机号格式不正确")
    private String phone;
    
    @Email(message = "邮箱格式不正确")
    private String email;
    
    // 兴趣爱好相关字段
    @Column(length = 1000)
    private String interests; // 兴趣爱好，JSON格式存储
    
    @Enumerated(EnumType.STRING)
    private SleepSchedule sleepSchedule; // 睡觉时间偏好
    
    @Enumerated(EnumType.STRING)
    private GamingPreference gamingPreference; // 游戏偏好
    
    @Enumerated(EnumType.STRING)
    private BathingFrequency bathingFrequency; // 洗澡频率
    
    @Enumerated(EnumType.STRING)
    private sportPreference sportPreference; // 运动偏好
    
    @Enumerated(EnumType.STRING)
    private PhotographyPreference photographyPreference; // 摄影偏好
    
    @Column(length = 1000)
    private String additionalInfo; // 其他信息
    
    // 分配相关字段
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "dormitory_id")
    private Dormitory assignedDormitory;
    
    @Column(name = "room_number")
    private String roomNumber;
    
    @Enumerated(EnumType.STRING)
    private AssignmentStatus assignmentStatus = AssignmentStatus.PENDING;
    
    @Column(name = "created_at")
    private LocalDateTime createdAt;
    
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;
    
    // 关联用户信息
    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id")
    private User user;
    
    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
    }
    
    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }
    
    // 构造函数
    public Student() {}
    
    public Student(String name, String studentNumber, Gender gender, String className, 
                   String phone, String email, String interests, SleepSchedule sleepSchedule,
                   GamingPreference gamingPreference, BathingFrequency bathingFrequency,
                   sportPreference sportPreference, PhotographyPreference photographyPreference,
                   String additionalInfo) {
        this.name = name;
        this.studentNumber = studentNumber;
        this.gender = gender;
        this.className = className;
        this.phone = phone;
        this.email = email;
        this.interests = interests;
        this.sleepSchedule = sleepSchedule;
        this.gamingPreference = gamingPreference;
        this.bathingFrequency = bathingFrequency;
        this.sportPreference = sportPreference;
        this.photographyPreference = photographyPreference;
        this.additionalInfo = additionalInfo;
        this.assignmentStatus = AssignmentStatus.PENDING;
        this.createdAt = LocalDateTime.now();
        this.updatedAt = LocalDateTime.now();
    }
    
    // Getters and Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    
    public String getStudentNumber() { return studentNumber; }
    public void setStudentNumber(String studentNumber) { this.studentNumber = studentNumber; }
    
    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }
    
    public Gender getGender() { return gender; }
    public void setGender(Gender gender) { this.gender = gender; }
    
    public String getClassName() { return className; }
    public void setClassName(String className) { this.className = className; }
    
    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }
    
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    
    public String getInterests() { return interests; }
    public void setInterests(String interests) { this.interests = interests; }
    
    public SleepSchedule getSleepSchedule() { return sleepSchedule; }
    public void setSleepSchedule(SleepSchedule sleepSchedule) { this.sleepSchedule = sleepSchedule; }
    
    public GamingPreference getGamingPreference() { return gamingPreference; }
    public void setGamingPreference(GamingPreference gamingPreference) { this.gamingPreference = gamingPreference; }
    
    public BathingFrequency getBathingFrequency() { return bathingFrequency; }
    public void setBathingFrequency(BathingFrequency bathingFrequency) { this.bathingFrequency = bathingFrequency; }
    
    public sportPreference getsportPreference() { return sportPreference; }
    public void setsportPreference(sportPreference sportPreference) { this.sportPreference = sportPreference; }
    
    // BasketballPreference 已移除，使用 sportPreference 替代
    
    public PhotographyPreference getPhotographyPreference() { return photographyPreference; }
    public void setPhotographyPreference(PhotographyPreference photographyPreference) { this.photographyPreference = photographyPreference; }
    
    public String getAdditionalInfo() { return additionalInfo; }
    public void setAdditionalInfo(String additionalInfo) { this.additionalInfo = additionalInfo; }
    
    public Dormitory getAssignedDormitory() { return assignedDormitory; }
    public void setAssignedDormitory(Dormitory assignedDormitory) { this.assignedDormitory = assignedDormitory; }
    
    public String getRoomNumber() { return roomNumber; }
    public void setRoomNumber(String roomNumber) { this.roomNumber = roomNumber; }
    
    public AssignmentStatus getAssignmentStatus() { return assignmentStatus; }
    public void setAssignmentStatus(AssignmentStatus assignmentStatus) { this.assignmentStatus = assignmentStatus; }
    
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
    
    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }
    
    public User getUser() { return user; }
    public void setUser(User user) { this.user = user; }
    
    // 枚举定义
    public enum Gender {
        MALE, FEMALE
    }
    
    public enum SleepSchedule {
        EARLY_BIRD("早睡早起"),
        NIGHT_OWL("晚睡晚起"),
        FLEXIBLE("灵活调整");
        
        private final String description;
        
        SleepSchedule(String description) {
            this.description = description;
        }
        
        public String getDescription() {
            return description;
        }
    }
    
    public enum GamingPreference {
        HEAVY_GAMER("重度游戏玩家"),
        CASUAL_GAMER("休闲游戏玩家"),
        NON_GAMER("不玩游戏");
        
        private final String description;
        
        GamingPreference(String description) {
            this.description = description;
        }
        
        public String getDescription() {
            return description;
        }
    }
    
    public enum BathingFrequency {
        DAILY("每天洗澡"),
        EVERY_OTHER_DAY("隔天洗澡"),
        WEEKLY("每周洗澡"),
        IRREGULAR("不规律");
        
        private final String description;
        
        BathingFrequency(String description) {
            this.description = description;
        }
        
        public String getDescription() {
            return description;
        }
    }
    
    public enum sportPreference {
        LOVE("热爱运动"),
        LIKE("喜欢运动"),
        NEUTRAL("一般"),
        DISLIKE("不喜欢");
        
        private final String description;
        
        sportPreference(String description) {
            this.description = description;
        }
        
        public String getDescription() {
            return description;
        }
    }
    
    // BasketballPreference 枚举已移除，使用 sportPreference 替代
    
    public enum PhotographyPreference {
        PROFESSIONAL("专业摄影"),
        HOBBY("摄影爱好"),
        CASUAL("偶尔拍照"),
        NO_INTEREST("不感兴趣");
        
        private final String description;
        
        PhotographyPreference(String description) {
            this.description = description;
        }
        
        public String getDescription() {
            return description;
        }
    }
    
    public enum AssignmentStatus {
        PENDING("待分配"),
        ASSIGNED("已分配"),
        CONFIRMED("已确认");
        
        private final String description;
        
        AssignmentStatus(String description) {
            this.description = description;
        }
        
        public String getDescription() {
            return description;
        }
    }
}
