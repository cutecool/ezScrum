package com.ezscrum.dao;

import java.util.Optional;
import java.util.function.Function;

import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import com.ezscrum.dao.exception.DaoCheckException;
import com.ezscrum.dao.vo.SequenceObject;
import com.ezscrum.persistence.entity.SequenceEntity;
import com.ezscrum.persistence.repository.SequenceJpaRepository;

@Repository
public class SequenceDao {

    private final SequenceJpaRepository sequenceJpaRepository;

    public SequenceDao(SequenceJpaRepository sequenceJpaRepository) {
        this.sequenceJpaRepository = sequenceJpaRepository;
    }

    @Transactional(rollbackFor = DaoCheckException.class)
    public long create(SequenceObject infoObject) throws DaoCheckException {
        SequenceEntity entity = new SequenceEntity();
        entity.setProjectId(infoObject.getProjectId());
        entity.setReleaseIdx(infoObject.getReleaseIndex());
        entity.setSprintIdx(infoObject.getSprintIndex());
        entity.setIssueIdx(infoObject.getIssueIndex());
        entity.setTagIdx(infoObject.getTagIndex());
        entity.setIncrement(infoObject.getIncrement());
        return sequenceJpaRepository.saveAndFlush(entity).getProjectId();
    }

    @Transactional(readOnly = true)
    public SequenceObject get(long projectId) throws DaoCheckException {
        return sequenceJpaRepository.findById(projectId)
                .map(this::toDomain)
                .orElse(null);
    }

    @Transactional(readOnly = true)
    public long getCurrentReleaseId(long projectId) throws DaoCheckException {
        return getCurrentSequenceValue(projectId, SequenceEntity::getReleaseIdx);
    }

    @Transactional(rollbackFor = DaoCheckException.class)
    public long increaseReleaseId(long projectId) throws DaoCheckException {
        Optional<SequenceEntity> opt = sequenceJpaRepository.findByProjectIdForUpdate(projectId);
        if (opt.isEmpty()) {
            return 0L;
        }
        SequenceEntity entity = opt.get();
        long next = entity.getReleaseIdx() + entity.getIncrement();
        entity.setReleaseIdx(next);
        sequenceJpaRepository.saveAndFlush(entity);
        return next;
    }

    @Transactional(readOnly = true)
    public long getCurrentSprintId(long projectId) throws DaoCheckException {
        return getCurrentSequenceValue(projectId, SequenceEntity::getSprintIdx);
    }

    @Transactional(rollbackFor = DaoCheckException.class)
    public long increaseSprintId(long projectId) throws DaoCheckException {
        Optional<SequenceEntity> opt = sequenceJpaRepository.findByProjectIdForUpdate(projectId);
        if (opt.isEmpty()) {
            return 0L;
        }
        SequenceEntity entity = opt.get();
        long next = entity.getSprintIdx() + entity.getIncrement();
        entity.setSprintIdx(next);
        sequenceJpaRepository.saveAndFlush(entity);
        return next;
    }

    @Transactional(readOnly = true)
    public long getCurrentIssueId(long projectId) throws DaoCheckException {
        return getCurrentSequenceValue(projectId, SequenceEntity::getIssueIdx);
    }

    @Transactional(rollbackFor = DaoCheckException.class)
    public long increaseIssueId(long projectId) throws DaoCheckException {
        Optional<SequenceEntity> opt = sequenceJpaRepository.findByProjectIdForUpdate(projectId);
        if (opt.isEmpty()) {
            return 0L;
        }
        SequenceEntity entity = opt.get();
        long next = entity.getIssueIdx() + entity.getIncrement();
        entity.setIssueIdx(next);
        sequenceJpaRepository.saveAndFlush(entity);
        return next;
    }

    @Transactional(readOnly = true)
    public long getCurrentTagId(long projectId) throws DaoCheckException {
        return getCurrentSequenceValue(projectId, SequenceEntity::getTagIdx);
    }

    @Transactional(rollbackFor = DaoCheckException.class)
    public long increaseTagId(long projectId) throws DaoCheckException {
        Optional<SequenceEntity> opt = sequenceJpaRepository.findByProjectIdForUpdate(projectId);
        if (opt.isEmpty()) {
            return 0L;
        }
        SequenceEntity entity = opt.get();
        long next = entity.getTagIdx() + entity.getIncrement();
        entity.setTagIdx(next);
        sequenceJpaRepository.saveAndFlush(entity);
        return next;
    }

    public boolean update(SequenceObject dataObject) throws DaoCheckException {
        throw new DaoCheckException("Function not support");
    }

    public boolean delete(long id) throws DaoCheckException {
        throw new DaoCheckException("Function not support");
    }

    private long getCurrentSequenceValue(long projectId, Function<SequenceEntity, Long> extractor) {
        return sequenceJpaRepository.findById(projectId)
                .map(extractor)
                .orElse(0L);
    }

    private SequenceObject toDomain(SequenceEntity entity) {
        SequenceObject sequence = new SequenceObject();
        sequence.setProjectId(entity.getProjectId());
        sequence.setReleaseIndex(entity.getReleaseIdx());
        sequence.setSprintIndex(entity.getSprintIdx());
        sequence.setIssueIndex(entity.getIssueIdx());
        sequence.setTagIndex(entity.getTagIdx());
        sequence.setIncrement(entity.getIncrement());
        return sequence;
    }
}
