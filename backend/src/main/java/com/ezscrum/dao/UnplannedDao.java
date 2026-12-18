package com.ezscrum.dao;

import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import com.ezscrum.dao.enums.IssueType;
import com.ezscrum.dao.enums.UnplannedStatus;
import com.ezscrum.dao.exception.DaoCheckException;
import com.ezscrum.dao.vo.UnplannedObject;
import com.ezscrum.persistence.entity.IssuePartnerRelationEntity;
import com.ezscrum.persistence.entity.UnplannedEntity;
import com.ezscrum.persistence.repository.IssuePartnerRelationJpaRepository;
import com.ezscrum.persistence.repository.UnplannedJpaRepository;

@Repository
public class UnplannedDao {

    private final UnplannedJpaRepository unplannedJpaRepository;
    private final IssuePartnerRelationJpaRepository partnerJpaRepository;
    private final SequenceDao sequenceDao;

    public UnplannedDao(UnplannedJpaRepository unplannedJpaRepository,
                        IssuePartnerRelationJpaRepository partnerJpaRepository,
                        SequenceDao sequenceDao) {
        this.unplannedJpaRepository = unplannedJpaRepository;
        this.partnerJpaRepository = partnerJpaRepository;
        this.sequenceDao = sequenceDao;
    }

    @Transactional(rollbackFor = DaoCheckException.class)
    public long create(UnplannedObject unplanned) throws DaoCheckException {
        long currentTime = System.currentTimeMillis();
        long unplannedId = sequenceDao.increaseIssueId(unplanned.getProjectObjectId());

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

        return unplannedJpaRepository.saveAndFlush(entity).getId();
    }

    @Transactional(readOnly = true)
    public UnplannedObject get(long id) throws DaoCheckException {
        return unplannedJpaRepository.findById(id)
                .map(this::toDomain)
                .orElse(null);
    }

    @Transactional
    public boolean update(UnplannedObject unplanned) {
        Optional<UnplannedEntity> opt = unplannedJpaRepository.findById(unplanned.getObjectId());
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
        unplannedJpaRepository.saveAndFlush(entity);
        return true;
    }

    @Transactional
    public boolean delete(long id) {
        if (!unplannedJpaRepository.existsById(id)) {
            return false;
        }
        unplannedJpaRepository.deleteById(id);
        unplannedJpaRepository.flush();
        return true;
    }

    @Transactional(readOnly = true)
    public List<UnplannedObject> getUnplannedBySprintId(long sprintUniqueId) throws DaoCheckException {
        return unplannedJpaRepository.findBySprintIdOrderByIdAsc(sprintUniqueId).stream()
                .map(this::toDomain)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<UnplannedObject> getUnplannedsInProject(long projectId) throws DaoCheckException {
        return unplannedJpaRepository.findByProjectIdOrderByIdAsc(projectId).stream()
                .map(this::toDomain)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<Long> getPartnersIdOfUnplanned(long id) throws DaoCheckException {
        return partnerJpaRepository.findByIssueIdAndIssueTypeOrderByIdAsc(id, IssueType.UNPLANNED.getIndex()).stream()
                .map(IssuePartnerRelationEntity::getAccountId)
                .toList();
    }

    @Transactional(rollbackFor = DaoCheckException.class)
    public long addPartner(long unplannedId, long partnerId, long projectId) throws DaoCheckException {
        if (partnerExists(unplannedId, partnerId, projectId)) {
            return -1L;
        }
        IssuePartnerRelationEntity entity = new IssuePartnerRelationEntity();
        entity.setIssueId(unplannedId);
        entity.setAccountId(partnerId);
        entity.setProjectId(projectId);
        entity.setIssueType(IssueType.UNPLANNED.getIndex());
        return partnerJpaRepository.saveAndFlush(entity).getId();
    }

    @Transactional
    public boolean removePartner(long unplannedId, long partnerId) {
        return partnerJpaRepository.deleteByIssueIdAndAccountIdAndIssueType(
                unplannedId, partnerId, IssueType.UNPLANNED.getIndex()) > 0;
    }

    @Transactional(readOnly = true)
    public boolean partnerExists(long unplannedId, long partnerId, long projectId) throws DaoCheckException {
        return partnerJpaRepository.existsByIssueTypeAndIssueIdAndAccountIdAndProjectId(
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
