package com.dormitory.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public class BatchUserImportDTO {
    
    @NotBlank(message = "班级不能为空")
    private String className;
    
    @NotNull(message = "性别不能为空")
    private String gender;
    
    @NotBlank(message = "学号前缀不能为空")
    private String studentNumberPrefix;
    
    @NotNull(message = "开始学号不能为空")
    private Integer startStudentNumber;
    
    @NotNull(message = "结束学号不能为空")
    private Integer endStudentNumber;
    
    @NotBlank(message = "身份证号不能为空")
    private String idCardNumber;
    
    public BatchUserImportDTO() {}
    
    public BatchUserImportDTO(String className, String gender, String studentNumberPrefix, 
                             Integer startStudentNumber, Integer endStudentNumber, String idCardNumber) {
        this.className = className;
        this.gender = gender;
        this.studentNumberPrefix = studentNumberPrefix;
        this.startStudentNumber = startStudentNumber;
        this.endStudentNumber = endStudentNumber;
        this.idCardNumber = idCardNumber;
    }
    
    public String getClassName() {
        return className;
    }
    
    public void setClassName(String className) {
        this.className = className;
    }
    
    public String getGender() {
        return gender;
    }
    
    public void setGender(String gender) {
        this.gender = gender;
    }
    
    public String getStudentNumberPrefix() {
        return studentNumberPrefix;
    }
    
    public void setStudentNumberPrefix(String studentNumberPrefix) {
        this.studentNumberPrefix = studentNumberPrefix;
    }
    
    public Integer getStartStudentNumber() {
        return startStudentNumber;
    }
    
    public void setStartStudentNumber(Integer startStudentNumber) {
        this.startStudentNumber = startStudentNumber;
    }
    
    public Integer getEndStudentNumber() {
        return endStudentNumber;
    }
    
    public void setEndStudentNumber(Integer endStudentNumber) {
        this.endStudentNumber = endStudentNumber;
    }
    
    public String getIdCardNumber() {
        return idCardNumber;
    }
    
    public void setIdCardNumber(String idCardNumber) {
        this.idCardNumber = idCardNumber;
    }
}
