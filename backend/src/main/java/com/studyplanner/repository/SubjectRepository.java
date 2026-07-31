package com.studyplanner.repository;

import com.studyplanner.entity.Subject;
import com.studyplanner.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface SubjectRepository extends JpaRepository<Subject, Long> {
    List<Subject> findByUser(User user);
    List<Subject> findByUserId(Long userId);
}
