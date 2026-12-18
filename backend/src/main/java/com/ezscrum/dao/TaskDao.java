package com.ezscrum.dao;

import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import com.ezscrum.dao.enums.IssueType;
import com.ezscrum.dao.enums.TaskStatus;
import com.ezscrum.dao.exception.DaoCheckException;
import com.ezscrum.dao.vo.TaskObject;
import com.ezscrum.persistence.entity.IssuePartnerRelationEntity;
import com.ezscrum.persistence.entity.TaskEntity;
import com.ezscrum.persistence.repository.IssuePartnerRelationJpaRepository;
import com.ezscrum.persistence.repository.TaskJpaRepository;

@Repository
public class TaskDao {

    private final TaskJpaRepository taskJpaRepository;
    private final IssuePartnerRelationJpaRepository partnerJpaRepository;
    private final SequenceDao sequenceDao;

    public TaskDao(TaskJpaRepository taskJpaRepository,
                   IssuePartnerRelationJpaRepository partnerJpaRepository,
                   SequenceDao sequenceDao) {
        this.taskJpaRepository = taskJpaRepository;
        this.partnerJpaRepository = partnerJpaRepository;
        this.sequenceDao = sequenceDao;
    }

    @Transactional(rollbackFor = DaoCheckException.class)
    public long create(TaskObject task) throws DaoCheckException {
        long currentTime = System.currentTimeMillis();
        long taskId = sequenceDao.increaseIssueId(task.getProjectId());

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

        return taskJpaRepository.saveAndFlush(entity).getId();
    }

    @Transactional(readOnly = true)
    public TaskObject get(long id) throws DaoCheckException {
        return taskJpaRepository.findById(id)
                .map(this::toDomain)
                .orElse(null);
    }

    @Transactional
    public boolean update(TaskObject task) {
        Optional<TaskEntity> opt = taskJpaRepository.findById(task.getId());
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
        taskJpaRepository.saveAndFlush(entity);
        return true;
    }

    @Transactional
    public boolean delete(long id) {
        if (!taskJpaRepository.existsById(id)) {
            return false;
        }
        taskJpaRepository.deleteById(id);
        taskJpaRepository.flush();
        return true;
    }

    @Transactional(readOnly = true)
    public List<TaskObject> getTasksByStoryId(long id) throws DaoCheckException {
        return taskJpaRepository.findByStoryIdOrderByIdAsc(id).stream()
                .map(this::toDomain)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<TaskObject> getTasksWithoutStory(long projectId) throws DaoCheckException {
        return taskJpaRepository.findByProjectIdAndStoryIdIsNullOrderByIdAsc(projectId).stream()
                .map(this::toDomain)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<Long> getPartnersIdOfTask(long id) throws DaoCheckException {
        return partnerJpaRepository.findByIssueIdAndIssueTypeOrderByIdAsc(id, IssueType.TASK.getIndex()).stream()
                .map(IssuePartnerRelationEntity::getAccountId)
                .toList();
    }

    @Transactional(rollbackFor = DaoCheckException.class)
    public long addPartner(long taskId, long partnerId, long projectId) throws DaoCheckException {
        if (partnerExists(taskId, partnerId, projectId)) {
            return -1L;
        }
        IssuePartnerRelationEntity entity = new IssuePartnerRelationEntity();
        entity.setIssueId(taskId);
        entity.setAccountId(partnerId);
        entity.setProjectId(projectId);
        entity.setIssueType(IssueType.TASK.getIndex());
        return partnerJpaRepository.saveAndFlush(entity).getId();
    }

    @Transactional
    public boolean removePartner(long taskId, long partnerId) {
        return partnerJpaRepository.deleteByIssueIdAndAccountIdAndIssueType(
                taskId, partnerId, IssueType.TASK.getIndex()) > 0;
    }

    @Transactional(readOnly = true)
    public boolean partnerExists(long taskId, long partnerId, long projectId) throws DaoCheckException {
        return partnerJpaRepository.existsByIssueTypeAndIssueIdAndAccountIdAndProjectId(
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
