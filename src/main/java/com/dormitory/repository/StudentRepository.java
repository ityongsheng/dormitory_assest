package com.dormitory.repository;

import com.dormitory.entity.Student;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface StudentRepository extends JpaRepository<Student, Long> {
    
    // 根据学号查找学生
    Optional<Student> findByStudentNumber(String studentNumber);
    
    // 根据班级查找学生
    List<Student> findByClassName(String className);
    
    // 根据性别查找学生
    List<Student> findByGender(Student.Gender gender);
    
    // 根据班级和性别查找学生
    List<Student> findByClassNameAndGender(String className, Student.Gender gender);
    
    // 根据分配状态查找学生
    List<Student> findByAssignmentStatus(Student.AssignmentStatus status);
    
    // 根据班级、性别和分配状态查找学生
    List<Student> findByClassNameAndGenderAndAssignmentStatus(
            String className, 
            Student.Gender gender, 
            Student.AssignmentStatus status
    );
    
    // 查找未分配的学生
    @Query("SELECT s FROM Student s WHERE s.assignmentStatus = 'PENDING'")
    List<Student> findUnassignedStudents();
    
    // 根据班级查找未分配的学生
    @Query("SELECT s FROM Student s WHERE s.className = :className AND s.assignmentStatus = 'PENDING'")
    List<Student> findUnassignedStudentsByClass(@Param("className") String className);
    
    // 根据班级和性别查找未分配的学生
    @Query("SELECT s FROM Student s WHERE s.className = :className AND s.gender = :gender AND s.assignmentStatus = 'PENDING'")
    List<Student> findUnassignedStudentsByClassAndGender(
            @Param("className") String className, 
            @Param("gender") Student.Gender gender
    );
    
    // 统计班级学生数量
    @Query("SELECT COUNT(s) FROM Student s WHERE s.className = :className")
    Long countByClassName(@Param("className") String className);
    
    // 统计班级已分配学生数量
    @Query("SELECT COUNT(s) FROM Student s WHERE s.className = :className AND s.assignmentStatus = 'ASSIGNED'")
    Long countAssignedStudentsByClassName(@Param("className") String className);
    
    // 根据兴趣爱好查找相似学生
    @Query("SELECT s FROM Student s WHERE s.interests LIKE %:interest% AND s.gender = :gender AND s.assignmentStatus = 'PENDING'")
    List<Student> findSimilarStudentsByInterest(@Param("interest") String interest, @Param("gender") Student.Gender gender);
}
