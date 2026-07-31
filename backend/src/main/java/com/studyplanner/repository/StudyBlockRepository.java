package com.studyplanner.repository;

import com.studyplanner.entity.StudyBlock;
import com.studyplanner.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import java.time.LocalDateTime;
import java.util.List;

public interface StudyBlockRepository extends JpaRepository<StudyBlock, Long> {
    List<StudyBlock> findByUser(User user);
    List<StudyBlock> findByUserId(Long userId);
    List<StudyBlock> findByUserIdAndStartTimeBetween(Long userId, LocalDateTime start, LocalDateTime end);
}
