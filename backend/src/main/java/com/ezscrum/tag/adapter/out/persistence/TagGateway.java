package com.ezscrum.tag.adapter.out.persistence;

import com.ezscrum.project.adapter.out.persistence.SequenceGateway;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import com.ezscrum.shared.domain.exception.GatewayCheckException;
import com.ezscrum.tag.domain.model.TagObject;
import com.ezscrum.story.adapter.out.persistence.entity.StoryTagRelationEntity;
import com.ezscrum.tag.adapter.out.persistence.entity.TagEntity;
import com.ezscrum.story.adapter.out.persistence.repository.StoryTagRelationPoRepository;
import com.ezscrum.tag.adapter.out.persistence.repository.TagPoRepository;

@Repository
public class TagGateway {

    private final TagPoRepository tagPoRepository;
    private final StoryTagRelationPoRepository storyTagRelationPoRepository;
    private final SequenceGateway sequenceGateway;

    public TagGateway(TagPoRepository tagPoRepository,
                  StoryTagRelationPoRepository storyTagRelationPoRepository,
                  SequenceGateway sequenceGateway) {
        this.tagPoRepository = tagPoRepository;
        this.storyTagRelationPoRepository = storyTagRelationPoRepository;
        this.sequenceGateway = sequenceGateway;
    }

    @Transactional(rollbackFor = GatewayCheckException.class)
    public long create(TagObject tag) throws GatewayCheckException {
        long currentTime = System.currentTimeMillis();
        long tagId = sequenceGateway.increaseTagId(tag.getProjectId());

        TagEntity entity = new TagEntity();
        entity.setViewId(tagId);
        entity.setName(tag.getName());
        entity.setProjectId(tag.getProjectId());
        entity.setCreateTime(currentTime);
        entity.setUpdateTime(currentTime);

        return tagPoRepository.saveAndFlush(entity).getObjectId();
    }

    @Transactional(readOnly = true)
    public TagObject get(long id) throws GatewayCheckException {
        return tagPoRepository.findById(id)
                .map(this::toDomain)
                .orElse(null);
    }

    @Transactional
    public boolean update(TagObject tag) {
        Optional<TagEntity> opt = tagPoRepository.findById(tag.getObjectId());
        if (opt.isEmpty()) {
            return false;
        }
        TagEntity entity = opt.get();
        entity.setName(tag.getName());
        entity.setUpdateTime(System.currentTimeMillis());
        tagPoRepository.saveAndFlush(entity);
        return true;
    }

    @Transactional
    public boolean delete(long id) {
        if (!tagPoRepository.existsById(id)) {
            return false;
        }
        tagPoRepository.deleteById(id);
        tagPoRepository.flush();
        return true;
    }

    @Transactional(readOnly = true)
    public TagObject getTagByNameInSpecificProject(long projectId, String name) throws GatewayCheckException {
        return tagPoRepository.findByProjectIdAndName(projectId, name)
                .map(this::toDomain)
                .orElse(null);
    }

    @Transactional(readOnly = true)
    public List<TagObject> getTagsOfProject(long projectId) throws GatewayCheckException {
        return tagPoRepository.findByProjectIdOrderByObjectIdAsc(projectId).stream()
                .map(this::toDomain)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<TagObject> getTagsOfStory(long storyUniqueId) throws GatewayCheckException {
        return tagPoRepository.findTagsByStoryObjectId(storyUniqueId).stream()
                .map(this::toDomain)
                .toList();
    }

    @Transactional(readOnly = true)
    public Map<Long, List<TagObject>> getTagsGroupedByStoryId(long projectId) throws GatewayCheckException {
        Map<Long, List<TagObject>> tagsByStoryId = new HashMap<>();
        for (Object[] row : tagPoRepository.findTagsGroupedByStoryId(projectId)) {
            Long storyObjectId = (Long) row[0];
            TagEntity tagEntity = (TagEntity) row[1];
            tagsByStoryId.computeIfAbsent(storyObjectId, k -> new ArrayList<>()).add(toDomain(tagEntity));
        }
        return tagsByStoryId;
    }

    @Transactional
    public void addTagToStory(long storyObjectId, long tagObjectId, long projectObjectId) {
        StoryTagRelationEntity relation = new StoryTagRelationEntity();
        relation.setStoryObjectId(storyObjectId);
        relation.setTagObjectId(tagObjectId);
        relation.setProjectObjectId(projectObjectId);
        storyTagRelationPoRepository.saveAndFlush(relation);
    }

    @Transactional
    public boolean removeTagFromStory(long storyObjectId, long tagObjectId) {
        return storyTagRelationPoRepository.deleteByStoryObjectIdAndTagObjectId(storyObjectId, tagObjectId) > 0;
    }

    private TagObject toDomain(TagEntity entity) {
        return new TagObject()
                .setObjectId(entity.getObjectId())
                .setViewId(entity.getViewId())
                .setProjectId(entity.getProjectId())
                .setName(entity.getName())
                .setCreateTime(entity.getCreateTime())
                .setUpdateTime(entity.getUpdateTime());
    }
}
