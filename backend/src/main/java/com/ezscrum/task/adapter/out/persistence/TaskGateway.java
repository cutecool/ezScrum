package com.ezscrum.task.adapter.out.persistence;

import com.ezscrum.project.adapter.out.persistence.SequenceGateway;

import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import com.ezscrum.shared.domain.enums.IssueType;
import com.ezscrum.task.domain.enums.TaskStatus;
import com.ezscrum.shared.domain.exception.GatewayCheckException;
import com.ezscrum.task.domain.model.TaskObject;
import com.ezscrum.task.adapter.out.persistence.entity.IssuePartnerRelationEntity;
import com.ezscrum.task.adapter.out.persistence.entity.TaskEntity;
import com.ezscrum.task.adapter.out.persistence.repository.IssuePartnerRelationPoRepository;
import com.ezscrum.task.adapter.out.persistence.repository.TaskPoRepository;

@Repository
public class TaskGateway {

    private final TaskPoRepository taskPoRepository;
    private final IssuePartnerRelationPoRepository partnerPoRepository;
    private final SequenceGateway sequenceGateway;

    public TaskGateway(TaskPoRepository taskPoRepository,
                   IssuePartnerRelationPoRepository partnerPoRepository,
                   SequenceGateway sequenceGateway) {
        this.taskPoRepository = taskPoRepository;
        this.partnerPoRepository = partnerPoRepository;
        this.sequenceGateway = sequenceGateway;
    }

    @Transactional(rollbackFor = GatewayCheckException.class)
    public long create(TaskObject task) throws GatewayCheckException {
        long currentTime = System.currentTimeMillis();
        long taskId = sequenceGateway.increaseIssueId(task.getProjectId());

        TaskEntity entity = new TaskEntity();
        entity.setTaskId(taskId);
        entity.setName(task.getName());
        entity.setHandler(task.getHandlerId() > 0 ? task.getHandlerId() : null);
        entity.setEstimation(task.getEstimate());
        entity.setRemain(task.getRemains());
        entity.setActual(task.getActual());
        entity.setNotes(task.getNotes());
        TaskStatus status = task.getStatus() != null ? task.getStatus() : TaskStatus.UNCHECK;
        entity.setStatus(status.getName());
        entity.setProjectId(task.getProjectId());
        entity.setStoryId(normalizeStoryId(task.getStoryId()));
        entity.setCreateTime(currentTime);
        entity.setUpdateTime(currentTime);

        return taskPoRepository.saveAndFlush(entity).getId();
    }

    @Transactional(readOnly = true)
    public TaskObject get(long id) throws GatewayCheckException {
        return taskPoRepository.findById(id)
                .map(this::toDomain)
                .orElse(null);
    }

    @Transactional
    public boolean update(TaskObject task) {
        Optional<TaskEntity> opt = taskPoRepository.findById(task.getId());
        if (opt.isEmpty()) {
            return false;
        }
        TaskEntity entity = opt.get();
        entity.setName(task.getName());
        entity.setHandler(task.getHandlerId() > 0 ? task.getHandlerId() : null);
        entity.setEstimation(task.getEstimate());
        entity.setRemain(task.getRemains());
        entity.setActual(task.getActual());
        entity.setNotes(task.getNotes());
        TaskStatus status = task.getStatus() != null ? task.getStatus() : TaskStatus.UNCHECK;
        entity.setStatus(status.getName());
        entity.setStoryId(normalizeStoryId(task.getStoryId()));
        entity.setUpdateTime(System.currentTimeMillis());
        taskPoRepository.saveAndFlush(entity);
        return true;
    }

    @Transactional
    public boolean delete(long id) {
        if (!taskPoRepository.existsById(id)) {
            return false;
        }
        taskPoRepository.deleteById(id);
        taskPoRepository.flush();
        return true;
    }

    @Transactional(readOnly = true)
    public List<TaskObject> getTasksByStoryId(long id) throws GatewayCheckException {
        return taskPoRepository.findByStoryIdOrderByIdAsc(id).stream()
                .map(this::toDomain)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<TaskObject> getTasksWithoutStory(long projectId) throws GatewayCheckException {
        return taskPoRepository.findByProjectIdAndStoryIdIsNullOrderByIdAsc(projectId).stream()
                .map(this::toDomain)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<Long> getPartnersIdOfTask(long id) throws GatewayCheckException {
        return partnerPoRepository.findByIssueIdAndIssueTypeOrderByIdAsc(id, IssueType.TASK.getIndex()).stream()
                .map(IssuePartnerRelationEntity::getAccountId)
                .toList();
    }

    @Transactional(rollbackFor = GatewayCheckException.class)
    public long addPartner(long taskId, long partnerId, long projectId) throws GatewayCheckException {
        if (partnerExists(taskId, partnerId, projectId)) {
            return -1L;
        }
        IssuePartnerRelationEntity entity = new IssuePartnerRelationEntity();
        entity.setIssueId(taskId);
        entity.setAccountId(partnerId);
        entity.setProjectId(projectId);
        entity.setIssueType(IssueType.TASK.getIndex());
        return partnerPoRepository.saveAndFlush(entity).getId();
    }

    @Transactional
    public boolean removePartner(long taskId, long partnerId) {
        return partnerPoRepository.deleteByIssueIdAndAccountIdAndIssueType(
                taskId, partnerId, IssueType.TASK.getIndex()) > 0;
    }

    @Transactional(readOnly = true)
    public boolean partnerExists(long taskId, long partnerId, long projectId) throws GatewayCheckException {
        return partnerPoRepository.existsByIssueTypeAndIssueIdAndAccountIdAndProjectId(
                IssueType.TASK.getIndex(), taskId, partnerId, projectId);
    }

    private static Long normalizeStoryId(Long storyId) {
        return (storyId != null && storyId > 0) ? storyId : null;
    }

    private TaskObject toDomain(TaskEntity entity) {
        return new TaskObject()
                .setId(entity.getId())
                .setTaskId(entity.getTaskId())
                .setProjectId(entity.getProjectId())
                .setName(entity.getName())
                .setHandlerId(entity.getHandler() != null ? entity.getHandler() : 0L)
                .setEstimate(entity.getEstimation())
                .setRemains(entity.getRemain())
                .setActual(entity.getActual())
                .setStatus(TaskStatus.parse(entity.getStatus()))
                .setNotes(entity.getNotes())
                .setStoryId(entity.getStoryId())
                .setCreateTime(entity.getCreateTime())
                .setUpdateTime(entity.getUpdateTime());
    }
}
