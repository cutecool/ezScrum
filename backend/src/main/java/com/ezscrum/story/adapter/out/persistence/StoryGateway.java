package com.ezscrum.story.adapter.out.persistence;

import com.ezscrum.project.adapter.out.persistence.SequenceGateway;

import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import com.ezscrum.shared.domain.exception.GatewayCheckException;
import com.ezscrum.story.domain.model.StoryObject;
import com.ezscrum.story.adapter.out.persistence.entity.StoryEntity;
import com.ezscrum.story.adapter.out.persistence.repository.StoryPoRepository;

@Repository
public class StoryGateway {

    private final StoryPoRepository storyPoRepository;
    private final SequenceGateway sequenceGateway;

    public StoryGateway(StoryPoRepository storyPoRepository, SequenceGateway sequenceGateway) {
        this.storyPoRepository = storyPoRepository;
        this.sequenceGateway = sequenceGateway;
    }

    @Transactional(rollbackFor = GatewayCheckException.class)
    public long create(StoryObject story) throws GatewayCheckException {
        long currentTime = System.currentTimeMillis();
        long storyId = sequenceGateway.increaseIssueId(story.getProjectId());

        StoryEntity entity = new StoryEntity();
        entity.setStoryId(storyId);
        entity.setName(story.getName());
        entity.setStatus(String.valueOf(story.getStatus()));
        entity.setEstimation(story.getEstimate());
        entity.setImportance(story.getImportance());
        entity.setValue(story.getValue());
        entity.setNotes(story.getNotes());
        entity.setHowToDemo(story.getHowToDemo());
        entity.setProjectId(story.getProjectId());
        entity.setSprintId(normalizeSprintId(story.getSprintId()));
        entity.setCreateTime(currentTime);
        entity.setUpdateTime(currentTime);

        return storyPoRepository.saveAndFlush(entity).getId();
    }

    @Transactional(readOnly = true)
    public StoryObject get(long id) throws GatewayCheckException {
        return storyPoRepository.findById(id)
                .map(this::toDomain)
                .orElse(null);
    }

    @Transactional
    public boolean update(StoryObject story) {
        Optional<StoryEntity> opt = storyPoRepository.findById(story.getId());
        if (opt.isEmpty()) {
            return false;
        }
        StoryEntity entity = opt.get();
        entity.setName(story.getName());
        entity.setStatus(String.valueOf(story.getStatus()));
        entity.setEstimation(story.getEstimate());
        entity.setImportance(story.getImportance());
        entity.setValue(story.getValue());
        entity.setNotes(story.getNotes());
        entity.setHowToDemo(story.getHowToDemo());
        entity.setSprintId(normalizeSprintId(story.getSprintId()));
        entity.setUpdateTime(System.currentTimeMillis());
        storyPoRepository.saveAndFlush(entity);
        return true;
    }

    @Transactional
    public boolean delete(long id) {
        if (!storyPoRepository.existsById(id)) {
            return false;
        }
        storyPoRepository.deleteById(id);
        storyPoRepository.flush();
        return true;
    }

    @Transactional(readOnly = true)
    public List<StoryObject> getStoriesBySprintId(long sprintId) throws GatewayCheckException {
        return storyPoRepository.findBySprintIdOrderByIdAsc(sprintId).stream()
                .map(this::toDomain)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<StoryObject> getStoriesWithoutSprint(long projectId) throws GatewayCheckException {
        return storyPoRepository.findByProjectIdAndSprintIdIsNullOrderByIdAsc(projectId).stream()
                .map(this::toDomain)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<StoryObject> getStoriesByProjectId(long projectId) throws GatewayCheckException {
        return storyPoRepository.findByProjectIdOrderByIdAsc(projectId).stream()
                .map(this::toDomain)
                .toList();
    }

    private static Long normalizeSprintId(Long sprintId) {
        return (sprintId != null && sprintId > 0) ? sprintId : null;
    }

    private StoryObject toDomain(StoryEntity entity) {
        return new StoryObject()
                .setId(entity.getId())
                .setStoryId(entity.getStoryId())
                .setProjectId(entity.getProjectId())
                .setName(entity.getName())
                .setStatus(parseStoryStatus(entity.getStatus()))
                .setEstimate(entity.getEstimation())
                .setImportance(entity.getImportance())
                .setValue(entity.getValue())
                .setNotes(entity.getNotes())
                .setHowToDemo(entity.getHowToDemo())
                .setSprintId(entity.getSprintId())
                .setCreateTime(entity.getCreateTime())
                .setUpdateTime(entity.getUpdateTime());
    }

    public static int parseStoryStatus(String rawStatus) {
        if (rawStatus == null) {
            return StoryObject.STATUS_UNCHECK;
        }
        String trimmed = rawStatus.trim();
        if (trimmed.isEmpty()) {
            return StoryObject.STATUS_UNCHECK;
        }
        return switch (trimmed.toLowerCase()) {
            case "1", "80", "90", "closed", "done", "resolved" -> StoryObject.STATUS_DONE;
            case "0", "10", "50", "new", "assigned" -> StoryObject.STATUS_UNCHECK;
            default -> {
                try {
                    yield Integer.parseInt(trimmed) == StoryObject.STATUS_DONE
                            ? StoryObject.STATUS_DONE
                            : StoryObject.STATUS_UNCHECK;
                } catch (NumberFormatException ex) {
                    yield StoryObject.STATUS_UNCHECK;
                }
            }
        };
    }
}
