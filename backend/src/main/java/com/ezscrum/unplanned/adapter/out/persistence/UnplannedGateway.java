package com.ezscrum.unplanned.adapter.out.persistence;

import com.ezscrum.project.adapter.out.persistence.SequenceGateway;

import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import com.ezscrum.shared.domain.enums.IssueType;
import com.ezscrum.unplanned.domain.enums.UnplannedStatus;
import com.ezscrum.shared.domain.exception.GatewayCheckException;
import com.ezscrum.unplanned.domain.model.UnplannedObject;
import com.ezscrum.task.adapter.out.persistence.entity.IssuePartnerRelationEntity;
import com.ezscrum.unplanned.adapter.out.persistence.entity.UnplannedEntity;
import com.ezscrum.task.adapter.out.persistence.repository.IssuePartnerRelationPoRepository;
import com.ezscrum.unplanned.adapter.out.persistence.repository.UnplannedPoRepository;

@Repository
public class UnplannedGateway {

    private final UnplannedPoRepository unplannedPoRepository;
    private final IssuePartnerRelationPoRepository partnerPoRepository;
    private final SequenceGateway sequenceGateway;

    public UnplannedGateway(UnplannedPoRepository unplannedPoRepository,
                        IssuePartnerRelationPoRepository partnerPoRepository,
                        SequenceGateway sequenceGateway) {
        this.unplannedPoRepository = unplannedPoRepository;
        this.partnerPoRepository = partnerPoRepository;
        this.sequenceGateway = sequenceGateway;
    }

    @Transactional(rollbackFor = GatewayCheckException.class)
    public long create(UnplannedObject unplanned) throws GatewayCheckException {
        long currentTime = System.currentTimeMillis();
        long unplannedId = sequenceGateway.increaseIssueId(unplanned.getProjectObjectId());

        UnplannedEntity entity = new UnplannedEntity();
        entity.setUnplannedId(unplannedId);
        entity.setName(unplanned.getName());
        entity.setHandlerId(Math.max(0L, unplanned.getHandlerId()));
        entity.setEstimation(unplanned.getEstimation());
        entity.setActual(unplanned.getActual());
        entity.setNotes(unplanned.getNotes() != null ? unplanned.getNotes() : "");
        UnplannedStatus status = unplanned.getStatus() != null ? unplanned.getStatus() : UnplannedStatus.NEW;
        entity.setStatus(status.getName());
        entity.setProjectId(unplanned.getProjectObjectId());
        entity.setSprintId(Math.max(0L, unplanned.getSprintObjectId()));
        entity.setCreateTime(currentTime);
        entity.setUpdateTime(currentTime);

        return unplannedPoRepository.saveAndFlush(entity).getId();
    }

    @Transactional(readOnly = true)
    public UnplannedObject get(long id) throws GatewayCheckException {
        return unplannedPoRepository.findById(id)
                .map(this::toDomain)
                .orElse(null);
    }

    @Transactional
    public boolean update(UnplannedObject unplanned) {
        Optional<UnplannedEntity> opt = unplannedPoRepository.findById(unplanned.getObjectId());
        if (opt.isEmpty()) {
            return false;
        }
        UnplannedEntity entity = opt.get();
        entity.setName(unplanned.getName());
        entity.setHandlerId(Math.max(0L, unplanned.getHandlerId()));
        entity.setEstimation(unplanned.getEstimation());
        entity.setActual(unplanned.getActual());
        entity.setNotes(unplanned.getNotes() != null ? unplanned.getNotes() : "");
        UnplannedStatus status = unplanned.getStatus() != null ? unplanned.getStatus() : UnplannedStatus.NEW;
        entity.setStatus(status.getName());
        entity.setSprintId(Math.max(0L, unplanned.getSprintObjectId()));
        entity.setUpdateTime(System.currentTimeMillis());
        unplannedPoRepository.saveAndFlush(entity);
        return true;
    }

    @Transactional
    public boolean delete(long id) {
        if (!unplannedPoRepository.existsById(id)) {
            return false;
        }
        unplannedPoRepository.deleteById(id);
        unplannedPoRepository.flush();
        return true;
    }

    @Transactional(readOnly = true)
    public List<UnplannedObject> getUnplannedBySprintId(long sprintUniqueId) throws GatewayCheckException {
        return unplannedPoRepository.findBySprintIdOrderByIdAsc(sprintUniqueId).stream()
                .map(this::toDomain)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<UnplannedObject> getUnplannedsInProject(long projectId) throws GatewayCheckException {
        return unplannedPoRepository.findByProjectIdOrderByIdAsc(projectId).stream()
                .map(this::toDomain)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<Long> getPartnersIdOfUnplanned(long id) throws GatewayCheckException {
        return partnerPoRepository.findByIssueIdAndIssueTypeOrderByIdAsc(id, IssueType.UNPLANNED.getIndex()).stream()
                .map(IssuePartnerRelationEntity::getAccountId)
                .toList();
    }

    @Transactional(rollbackFor = GatewayCheckException.class)
    public long addPartner(long unplannedId, long partnerId, long projectId) throws GatewayCheckException {
        if (partnerExists(unplannedId, partnerId, projectId)) {
            return -1L;
        }
        IssuePartnerRelationEntity entity = new IssuePartnerRelationEntity();
        entity.setIssueId(unplannedId);
        entity.setAccountId(partnerId);
        entity.setProjectId(projectId);
        entity.setIssueType(IssueType.UNPLANNED.getIndex());
        return partnerPoRepository.saveAndFlush(entity).getId();
    }

    @Transactional
    public boolean removePartner(long unplannedId, long partnerId) {
        return partnerPoRepository.deleteByIssueIdAndAccountIdAndIssueType(
                unplannedId, partnerId, IssueType.UNPLANNED.getIndex()) > 0;
    }

    @Transactional(readOnly = true)
    public boolean partnerExists(long unplannedId, long partnerId, long projectId) throws GatewayCheckException {
        return partnerPoRepository.existsByIssueTypeAndIssueIdAndAccountIdAndProjectId(
                IssueType.UNPLANNED.getIndex(), unplannedId, partnerId, projectId);
    }

    private UnplannedObject toDomain(UnplannedEntity entity) {
        return new UnplannedObject()
                .setObjectId(entity.getId())
                .setViewId(entity.getUnplannedId())
                .setProjectObjectId(entity.getProjectId())
                .setName(entity.getName())
                .setHandlerId(entity.getHandlerId())
                .setEstimation(entity.getEstimation())
                .setActual(entity.getActual())
                .setStatus(UnplannedStatus.parse(entity.getStatus()))
                .setNotes(entity.getNotes())
                .setSprintObjectId(entity.getSprintId())
                .setCreateTime(entity.getCreateTime())
                .setUpdateTime(entity.getUpdateTime());
    }
}
