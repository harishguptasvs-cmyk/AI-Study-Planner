package com.studyplanner.repository;

import com.studyplanner.entity.UserExam;
import com.studyplanner.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface UserExamRepository extends JpaRepository<UserExam, Long> {
    List<UserExam> findByUser(User user);
    List<UserExam> findByUserId(Long userId);
}
