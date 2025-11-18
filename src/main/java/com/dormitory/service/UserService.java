package com.dormitory.service;

import com.dormitory.dto.BatchUserImportDTO;
import com.dormitory.dto.LoginRequestDTO;
import com.dormitory.dto.LoginResponseDTO;
import com.dormitory.dto.UserCreateDTO;
import com.dormitory.entity.Student;
import com.dormitory.entity.User;
import com.dormitory.repository.StudentRepository;
import com.dormitory.repository.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class UserService {
    
    private static final Logger log = LoggerFactory.getLogger(UserService.class);
    
    @Autowired
    private UserRepository userRepository;
    
    @Autowired
    private StudentRepository studentRepository;
    
    @Autowired
    private PasswordEncoder passwordEncoder;
    
    /**
     * 用户登录
     */
    public LoginResponseDTO login(LoginRequestDTO loginRequest) {
        try {
            Optional<User> userOpt = userRepository.findByUsername(loginRequest.getUsername());
            if (userOpt.isEmpty()) {
                return LoginResponseDTO.failure("用户名或密码错误");
            }
            
            User user = userOpt.get();
            if (!user.isEnabled()) {
                return LoginResponseDTO.failure("账户已被禁用");
            }
            
            if (!passwordEncoder.matches(loginRequest.getPassword(), user.getPassword())) {
                return LoginResponseDTO.failure("用户名或密码错误");
            }
            
            // 更新最后登录时间
            user.setLastLogin(LocalDateTime.now());
            userRepository.save(user);
            
            // 生成简单的token（实际项目中应该使用JWT）
            String token = generateToken(user);
            
            log.info("用户登录成功: {}", user.getUsername());
            return LoginResponseDTO.success(token, user);
            
        } catch (Exception e) {
            log.error("用户登录异常", e);
            return LoginResponseDTO.failure("登录失败，请稍后重试");
        }
    }
    
    /**
     * 创建用户
     */
    public User createUser(UserCreateDTO userCreateDTO) {
        if (userRepository.existsByUsername(userCreateDTO.getUsername())) {
            throw new IllegalArgumentException("用户名已存在");
        }
        
        User user = new User();
        user.setUsername(userCreateDTO.getUsername());
        user.setPassword(passwordEncoder.encode(userCreateDTO.getPassword()));
        user.setRealName(userCreateDTO.getRealName());
        user.setRole(userCreateDTO.getRole());
        user.setEnabled(true);
        
        User savedUser = userRepository.save(user);
        log.info("创建用户成功: {}", savedUser.getUsername());
        return savedUser;
    }
    
    /**
     * 批量导入学生用户
     */
    public List<User> batchImportStudents(BatchUserImportDTO importDTO) {
        List<User> createdUsers = new ArrayList<>();
        
        try {
            for (int i = importDTO.getStartStudentNumber(); i <= importDTO.getEndStudentNumber(); i++) {
                String studentNumber = importDTO.getStudentNumberPrefix() + String.format("%03d", i);
                String password = extractPasswordFromIdCard(importDTO.getIdCardNumber());
                
                // 检查用户是否已存在
                if (userRepository.existsByUsername(studentNumber)) {
                    log.warn("用户已存在，跳过: {}", studentNumber);
                    continue;
                }
                
                // 创建用户
                User user = new User();
                user.setUsername(studentNumber);
                user.setPassword(passwordEncoder.encode(password));
                user.setRealName("学生" + i); // 临时姓名，学生登录后可以修改
                user.setRole(User.Role.STUDENT);
                user.setEnabled(true);
                
                User savedUser = userRepository.save(user);
                
                // 创建对应的学生信息
                Student student = new Student();
                student.setName("学生" + i);
                student.setStudentNumber(studentNumber);
                student.setGender(Student.Gender.valueOf(importDTO.getGender()));
                student.setClassName(importDTO.getClassName());
                student.setUser(savedUser);
                
                studentRepository.save(student);
                
                // 关联用户和学生
                savedUser.setStudent(student);
                userRepository.save(savedUser);
                
                createdUsers.add(savedUser);
            }
            
            log.info("批量导入学生用户成功，共导入 {} 个用户", createdUsers.size());
            return createdUsers;
            
        } catch (Exception e) {
            log.error("批量导入学生用户异常", e);
            throw new RuntimeException("批量导入失败: " + e.getMessage());
        }
    }
    
    /**
     * 根据用户名获取用户
     */
    public Optional<User> getUserByUsername(String username) {
        return userRepository.findByUsername(username);
    }
    
    /**
     * 获取所有用户
     */
    public List<User> getAllUsers() {
        return userRepository.findAll();
    }
    
    /**
     * 根据角色获取用户
     */
    public List<User> getUsersByRole(User.Role role) {
        return userRepository.findByRole(role);
    }
    
    /**
     * 更新用户信息
     */
    public User updateUser(Long userId, UserCreateDTO userCreateDTO) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("用户不存在"));
        
        // 检查用户名是否被其他用户使用
        if (!user.getUsername().equals(userCreateDTO.getUsername()) && 
            userRepository.existsByUsername(userCreateDTO.getUsername())) {
            throw new IllegalArgumentException("用户名已存在");
        }
        
        user.setUsername(userCreateDTO.getUsername());
        if (userCreateDTO.getPassword() != null && !userCreateDTO.getPassword().isEmpty()) {
            user.setPassword(passwordEncoder.encode(userCreateDTO.getPassword()));
        }
        user.setRealName(userCreateDTO.getRealName());
        user.setRole(userCreateDTO.getRole());
        
        User savedUser = userRepository.save(user);
        log.info("更新用户成功: {}", savedUser.getUsername());
        return savedUser;
    }
    
    /**
     * 删除用户
     */
    public void deleteUser(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("用户不存在"));
        
        // 不能删除root用户
        if (user.getRole() == User.Role.ROOT) {
            throw new IllegalArgumentException("不能删除超级管理员账户");
        }
        
        userRepository.delete(user);
        log.info("删除用户成功: {}", user.getUsername());
    }
    
    /**
     * 启用/禁用用户
     */
    public User toggleUserStatus(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("用户不存在"));
        
        // 不能禁用root用户
        if (user.getRole() == User.Role.ROOT) {
            throw new IllegalArgumentException("不能禁用超级管理员账户");
        }
        
        user.setEnabled(!user.isEnabled());
        User savedUser = userRepository.save(user);
        log.info("切换用户状态成功: {} -> {}", savedUser.getUsername(), savedUser.isEnabled() ? "启用" : "禁用");
        return savedUser;
    }
    
    /**
     * 从身份证号提取密码（后6位）
     */
    private String extractPasswordFromIdCard(String idCardNumber) {
        if (idCardNumber == null || idCardNumber.length() < 6) {
            return "123456"; // 默认密码
        }
        return idCardNumber.substring(idCardNumber.length() - 6);
    }
    
    /**
     * 生成简单的token（实际项目中应该使用JWT）
     */
    private String generateToken(User user) {
        return "token_" + user.getId() + "_" + System.currentTimeMillis();
    }
    
    /**
     * 验证token
     */
    public Optional<User> validateToken(String token) {
        try {
            if (token == null || !token.startsWith("token_")) {
                return Optional.empty();
            }
            
            String[] parts = token.split("_");
            if (parts.length != 3) {
                return Optional.empty();
            }
            
            Long userId = Long.parseLong(parts[1]);
            return userRepository.findById(userId);
            
        } catch (Exception e) {
            log.error("验证token异常", e);
            return Optional.empty();
        }
    }
}
