package com.ezscrum.retrospective.adapter.out.persistence;

import com.ezscrum.project.adapter.out.persistence.SequenceGateway;

import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import com.ezscrum.shared.domain.exception.GatewayCheckException;
import com.ezscrum.retrospective.domain.model.RetrospectiveObject;
import com.ezscrum.retrospective.adapter.out.persistence.entity.RetrospectiveEntity;
import com.ezscrum.retrospective.adapter.out.persistence.repository.RetrospectivePoRepository;

@Repository
public class RetrospectiveGateway {

    private final RetrospectivePoRepository retrospectivePoRepository;
    private final SequenceGateway sequenceGateway;

    public RetrospectiveGateway(RetrospectivePoRepository retrospectivePoRepository, SequenceGateway sequenceGateway) {
        this.retrospectivePoRepository = retrospectivePoRepository;
        this.sequenceGateway = sequenceGateway;
    }

    @Transactional(rollbackFor = GatewayCheckException.class)
    public long create(RetrospectiveObject retrospective) throws GatewayCheckException {
        long currentTime = System.currentTimeMillis();
        long viewId = sequenceGateway.increaseIssueId(retrospective.getProjectId());

        RetrospectiveEntity entity = new RetrospectiveEntity();
        entity.setRetrospectiveId(viewId);
        entity.setName(retrospective.getName());
        entity.setDescription(retrospective.getDescription());
        entity.setType(retrospective.getType());
        entity.setStatus(retrospective.getStatus());
        entity.setSprintId(retrospective.getSprintId());
        entity.setProjectId(retrospective.getProjectId());
        entity.setCreateTime(currentTime);
        entity.setUpdateTime(currentTime);

        return retrospectivePoRepository.saveAndFlush(entity).getId();
    }

    @Transactional(readOnly = true)
    public RetrospectiveObject get(long id) throws GatewayCheckException {
        return retrospectivePoRepository.findById(id)
                .map(this::toDomain)
                .orElse(null);
    }

    @Transactional
    public boolean update(RetrospectiveObject retrospective) {
        Optional<RetrospectiveEntity> opt = retrospectivePoRepository.findById(retrospective.getId());
        if (opt.isEmpty()) {
            return false;
        }
        RetrospectiveEntity entity = opt.get();
        entity.setName(retrospective.getName());
        entity.setDescription(retrospective.getDescription());
        entity.setType(retrospective.getType());
        entity.setSprintId(retrospective.getSprintId());
        entity.setStatus(retrospective.getStatus());
        entity.setUpdateTime(System.currentTimeMillis());
        retrospectivePoRepository.saveAndFlush(entity);
        return true;
    }

    @Transactional
    public boolean delete(long id) {
        if (!retrospectivePoRepository.existsById(id)) {
            return false;
        }
        retrospectivePoRepository.deleteById(id);
        retrospectivePoRepository.flush();
        return true;
    }

    @Transactional(readOnly = true)
    public List<RetrospectiveObject> getRetrospectivesBySprintId(long sprintId) throws GatewayCheckException {
        return retrospectivePoRepository.findBySprintIdOrderByIdAsc(sprintId).stream()
                .map(this::toDomain)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<RetrospectiveObject> getRetrospectivesByProjectId(long projectId) throws GatewayCheckException {
        return retrospectivePoRepository.findByProjectIdOrderBySprintIdDesc(projectId).stream()
                .map(this::toDomain)
                .toList();
    }

    private RetrospectiveObject toDomain(RetrospectiveEntity entity) {
        return new RetrospectiveObject()
                .setId(entity.getId())
                .setRetrospectiveId(entity.getRetrospectiveId())
                .setProjectId(entity.getProjectId())
                .setName(entity.getName())
                .setDescription(entity.getDescription())
                .setType(entity.getType())
                .setStatus(entity.getStatus())
                .setSprintId(entity.getSprintId())
                .setCreateTime(entity.getCreateTime())
                .setUpdateTime(entity.getUpdateTime());
    }
}
