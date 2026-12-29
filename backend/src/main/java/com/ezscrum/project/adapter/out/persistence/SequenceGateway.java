package com.ezscrum.project.adapter.out.persistence;

import java.util.Optional;
import java.util.function.Function;

import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import com.ezscrum.shared.domain.exception.GatewayCheckException;
import com.ezscrum.project.domain.model.SequenceObject;
import com.ezscrum.project.adapter.out.persistence.entity.SequenceEntity;
import com.ezscrum.project.adapter.out.persistence.repository.SequencePoRepository;

@Repository
public class SequenceGateway {

    private final SequencePoRepository sequencePoRepository;

    public SequenceGateway(SequencePoRepository sequencePoRepository) {
        this.sequencePoRepository = sequencePoRepository;
    }

    @Transactional(rollbackFor = GatewayCheckException.class)
    public long create(SequenceObject infoObject) throws GatewayCheckException {
        SequenceEntity entity = new SequenceEntity();
        entity.setProjectId(infoObject.getProjectId());
        entity.setReleaseIdx(infoObject.getReleaseIndex());
        entity.setSprintIdx(infoObject.getSprintIndex());
        entity.setIssueIdx(infoObject.getIssueIndex());
        entity.setTagIdx(infoObject.getTagIndex());
        entity.setIncrement(infoObject.getIncrement());
        return sequencePoRepository.saveAndFlush(entity).getProjectId();
    }

    @Transactional(readOnly = true)
    public SequenceObject get(long projectId) throws GatewayCheckException {
        return sequencePoRepository.findById(projectId)
                .map(this::toDomain)
                .orElse(null);
    }

    @Transactional(readOnly = true)
    public long getCurrentReleaseId(long projectId) throws GatewayCheckException {
        return getCurrentSequenceValue(projectId, SequenceEntity::getReleaseIdx);
    }

    @Transactional(rollbackFor = GatewayCheckException.class)
    public long increaseReleaseId(long projectId) throws GatewayCheckException {
        Optional<SequenceEntity> opt = sequencePoRepository.findByProjectIdForUpdate(projectId);
        if (opt.isEmpty()) {
            return 0L;
        }
        SequenceEntity entity = opt.get();
        long next = entity.getReleaseIdx() + entity.getIncrement();
        entity.setReleaseIdx(next);
        sequencePoRepository.saveAndFlush(entity);
        return next;
    }

    @Transactional(readOnly = true)
    public long getCurrentSprintId(long projectId) throws GatewayCheckException {
        return getCurrentSequenceValue(projectId, SequenceEntity::getSprintIdx);
    }

    @Transactional(rollbackFor = GatewayCheckException.class)
    public long increaseSprintId(long projectId) throws GatewayCheckException {
        Optional<SequenceEntity> opt = sequencePoRepository.findByProjectIdForUpdate(projectId);
        if (opt.isEmpty()) {
            return 0L;
        }
        SequenceEntity entity = opt.get();
        long next = entity.getSprintIdx() + entity.getIncrement();
        entity.setSprintIdx(next);
        sequencePoRepository.saveAndFlush(entity);
        return next;
    }

    @Transactional(readOnly = true)
    public long getCurrentIssueId(long projectId) throws GatewayCheckException {
        return getCurrentSequenceValue(projectId, SequenceEntity::getIssueIdx);
    }

    @Transactional(rollbackFor = GatewayCheckException.class)
    public long increaseIssueId(long projectId) throws GatewayCheckException {
        Optional<SequenceEntity> opt = sequencePoRepository.findByProjectIdForUpdate(projectId);
        if (opt.isEmpty()) {
            return 0L;
        }
        SequenceEntity entity = opt.get();
        long next = entity.getIssueIdx() + entity.getIncrement();
        entity.setIssueIdx(next);
        sequencePoRepository.saveAndFlush(entity);
        return next;
    }

    @Transactional(readOnly = true)
    public long getCurrentTagId(long projectId) throws GatewayCheckException {
        return getCurrentSequenceValue(projectId, SequenceEntity::getTagIdx);
    }

    @Transactional(rollbackFor = GatewayCheckException.class)
    public long increaseTagId(long projectId) throws GatewayCheckException {
        Optional<SequenceEntity> opt = sequencePoRepository.findByProjectIdForUpdate(projectId);
        if (opt.isEmpty()) {
            return 0L;
        }
        SequenceEntity entity = opt.get();
        long next = entity.getTagIdx() + entity.getIncrement();
        entity.setTagIdx(next);
        sequencePoRepository.saveAndFlush(entity);
        return next;
    }

    public boolean update(SequenceObject dataObject) throws GatewayCheckException {
        throw new GatewayCheckException("Function not support");
    }

    public boolean delete(long id) throws GatewayCheckException {
        throw new GatewayCheckException("Function not support");
    }

    private long getCurrentSequenceValue(long projectId, Function<SequenceEntity, Long> extractor) {
        return sequencePoRepository.findById(projectId)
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
