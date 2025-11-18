package com.dormitory.config;

import com.dormitory.entity.Dormitory;
import com.dormitory.entity.Student;
import com.dormitory.entity.User;
import com.dormitory.repository.DormitoryRepository;
import com.dormitory.repository.StudentRepository;
import com.dormitory.repository.UserRepository;
//import org.springframework.security.crypto.password.PasswordEncoder;


import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import java.util.Arrays;
import java.util.List;

@Component


public class DataInitializer implements CommandLineRunner {
    private static final Logger log = LoggerFactory.getLogger(DataInitializer.class);    
    private final StudentRepository studentRepository;
    private final DormitoryRepository dormitoryRepository;
    private final UserRepository userRepository;
    //private final PasswordEncoder passwordEncoder;
    
    public DataInitializer(StudentRepository studentRepository, DormitoryRepository dormitoryRepository, 
                          UserRepository userRepository) {
        this.studentRepository = studentRepository;
        this.dormitoryRepository = dormitoryRepository;
        this.userRepository = userRepository;
        //this.passwordEncoder = passwordEncoder;
    }
    
    @Override
    public void run(String... args) throws Exception {
        log.info("开始初始化数据...");
        
        // 只创建默认root用户，不创建测试数据
        createDefaultRootUser();
        
        log.info("数据初始化完成");
    }
    
    private void createDefaultRootUser() {
        // 检查是否已存在root用户
        if (userRepository.findByUsername("root").isPresent()) {
            log.info("root用户已存在，跳过创建");
            return;
        }
        
        log.info("创建默认root用户...");
        User rootUser = new User();
        rootUser.setUsername("root");
        rootUser.setPassword("123456"); // 简单密码，不加密
        rootUser.setRealName("超级管理员");
        rootUser.setRole(User.Role.ROOT);
        rootUser.setEnabled(true);
        
        userRepository.save(rootUser);
        log.info("默认root用户创建成功，用户名: root, 密码: 123456");
    }
    
}
