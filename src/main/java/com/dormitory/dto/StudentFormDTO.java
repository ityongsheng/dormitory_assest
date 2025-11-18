package com.dormitory.dto;

import com.dormitory.entity.Student;
import jakarta.validation.constraints.*;

import java.util.List;

public class StudentFormDTO {
    
    @NotBlank(message = "姓名不能为空")
    @Size(max = 50, message = "姓名长度不能超过50个字符")
    private String name;
    
    @NotBlank(message = "学号不能为空")
    @Size(max = 20, message = "学号长度不能超过20个字符")
    private String studentNumber;
    
    @NotNull(message = "性别不能为空")
    private Student.Gender gender;
    
    @NotBlank(message = "班级不能为空")
    @Size(max = 50, message = "班级长度不能超过50个字符")
    private String className;
    
    @Pattern(regexp = "^1[3-9]\\d{9}$", message = "手机号格式不正确")
    private String phone;
    
    @Email(message = "邮箱格式不正确")
    private String email;
    
    // 兴趣爱好
    private List<String> interests;
    
    // 睡觉时间偏好
    private Student.SleepSchedule sleepSchedule;
    
    // 游戏偏好
    private Student.GamingPreference gamingPreference;
    
    // 洗澡频率
    private Student.BathingFrequency bathingFrequency;
    
    // 运动偏好（替代篮球偏好）
    private Student.sportPreference sportPreference;
    
    // 摄影偏好
    private Student.PhotographyPreference photographyPreference;
    
    // 其他信息
    private String additionalInfo;
    
    // Getters and Setters
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    
    public String getStudentNumber() { return studentNumber; }
    public void setStudentNumber(String studentNumber) { this.studentNumber = studentNumber; }
    
    public Student.Gender getGender() { return gender; }
    public void setGender(Student.Gender gender) { this.gender = gender; }
    
    public String getClassName() { return className; }
    public void setClassName(String className) { this.className = className; }
    
    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }
    
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    
    public List<String> getInterests() { return interests; }
    public void setInterests(List<String> interests) { this.interests = interests; }
    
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
    
    public String getAdditionalInfo() { return additionalInfo; }
    public void setAdditionalInfo(String additionalInfo) { this.additionalInfo = additionalInfo; }
}
