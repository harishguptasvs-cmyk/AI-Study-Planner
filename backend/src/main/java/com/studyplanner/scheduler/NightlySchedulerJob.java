package com.studyplanner.scheduler;

import com.studyplanner.entity.StudyBlock;
import com.studyplanner.entity.Topic;
import com.studyplanner.repository.StudyBlockRepository;
import com.studyplanner.repository.TopicRepository;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Component
public class NightlySchedulerJob {

    private final StudyBlockRepository studyBlockRepository;
    private final TopicRepository topicRepository;

    public NightlySchedulerJob(StudyBlockRepository studyBlockRepository, TopicRepository topicRepository) {
        this.studyBlockRepository = studyBlockRepository;
        this.topicRepository = topicRepository;
    }

    // Cron expression for nightly task: every day at midnight (00:00:00)
    @Scheduled(cron = "0 0 0 * * ?")
    @Transactional
    public void recalculateWeightsAndConfidence() {
        List<StudyBlock> blocks = studyBlockRepository.findAll();
        List<Topic> topics = topicRepository.findAll();

        // Group study blocks by topic
        Map<Long, List<StudyBlock>> ratedBlocksByTopic = blocks.stream()
                .filter(b -> b.getConfidenceRating() != null)
                .collect(Collectors.groupingBy(b -> b.getTopic().getId()));

        for (Topic topic : topics) {
            List<StudyBlock> topicBlocks = ratedBlocksByTopic.get(topic.getId());
            if (topicBlocks != null && !topicBlocks.isEmpty()) {
                double avgRating = topicBlocks.stream()
                        .mapToInt(StudyBlock::getConfidenceRating)
                        .average()
                        .orElse(0.0);

                // Dynamically update topic difficulty weights based on average rating feedback
                double newWeight = 1.0;
                if (avgRating >= 4.5) {
                    newWeight = 0.5;
                } else if (avgRating >= 3.5) {
                    newWeight = 0.8;
                } else if (avgRating >= 2.5) {
                    newWeight = 1.1;
                } else if (avgRating >= 1.5) {
                    newWeight = 1.4;
                } else {
                    newWeight = 1.8;
                }

                topic.setDifficultyWeight(newWeight);

                // Auto-set confidence if average feedback is high (>= 4.0 stars)
                if (avgRating >= 4.0) {
                    topic.setConfident(true);
                } else {
                    topic.setConfident(false);
                }

                topicRepository.save(topic);
            }
        }
    }
}
