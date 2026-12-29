package com.ezscrum.release.adapter.out.persistence;

import com.ezscrum.project.adapter.out.persistence.SequenceGateway;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.Date;
import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import com.ezscrum.shared.domain.exception.GatewayCheckException;
import com.ezscrum.release.domain.model.ReleaseObject;
import com.ezscrum.release.adapter.out.persistence.entity.ReleaseEntity;
import com.ezscrum.release.adapter.out.persistence.repository.ReleasePoRepository;
import com.ezscrum.infrastructure.util.DateUtil;

@Repository
public class ReleaseGateway {

    private final ReleasePoRepository releasePoRepository;
    private final SequenceGateway sequenceGateway;

    public ReleaseGateway(ReleasePoRepository releasePoRepository, SequenceGateway sequenceGateway) {
        this.releasePoRepository = releasePoRepository;
        this.sequenceGateway = sequenceGateway;
    }

    @Transactional(rollbackFor = GatewayCheckException.class)
    public long create(ReleaseObject release) throws GatewayCheckException {
        long currentTime = System.currentTimeMillis();
        long releaseId = sequenceGateway.increaseReleaseId(release.getProjectId());

        ReleaseEntity entity = new ReleaseEntity();
        entity.setReleaseId(releaseId);
        entity.setName(release.getName());
        entity.setDescription(release.getDescription());
        entity.setStartDate(toLocalDateTime(DateUtil.dayFilter(release.getStartDateString())));
        entity.setEndDate(toLocalDateTime(DateUtil.dayFilter(release.getEndDateString())));
        entity.setProjectId(release.getProjectId());
        entity.setCreateTime(currentTime);
        entity.setUpdateTime(currentTime);

        return releasePoRepository.saveAndFlush(entity).getId();
    }

    @Transactional(readOnly = true)
    public ReleaseObject get(long id) throws GatewayCheckException {
        return releasePoRepository.findById(id)
                .map(this::toDomain)
                .orElse(null);
    }

    @Transactional
    public boolean update(ReleaseObject release) {
        Optional<ReleaseEntity> opt = releasePoRepository.findById(release.getId());
        if (opt.isEmpty()) {
            return false;
        }
        ReleaseEntity entity = opt.get();
        entity.setName(release.getName());
        entity.setDescription(release.getDescription());
        entity.setStartDate(toLocalDateTime(DateUtil.dayFilter(release.getStartDateString())));
        entity.setEndDate(toLocalDateTime(DateUtil.dayFilter(release.getEndDateString())));
        entity.setUpdateTime(System.currentTimeMillis());
        releasePoRepository.saveAndFlush(entity);
        return true;
    }

    @Transactional
    public boolean delete(long id) {
        if (!releasePoRepository.existsById(id)) {
            return false;
        }
        releasePoRepository.deleteById(id);
        releasePoRepository.flush();
        return true;
    }

    @Transactional(readOnly = true)
    public List<ReleaseObject> getReleasesByProjectId(long projectId) throws GatewayCheckException {
        return releasePoRepository.findByProjectIdOrderByIdAsc(projectId).stream()
                .map(this::toDomain)
                .toList();
    }

    private ReleaseObject toDomain(ReleaseEntity entity) {
        return new ReleaseObject()
                .setId(entity.getId())
                .setReleaseId(entity.getReleaseId())
                .setProjectId(entity.getProjectId())
                .setName(entity.getName())
                .setDescription(entity.getDescription())
                .setStartDate(DateUtil.dateToString(toDate(entity.getStartDate())))
                .setDueDate(DateUtil.dateToString(toDate(entity.getEndDate())))
                .setCreateTime(entity.getCreateTime())
                .setUpdateTime(entity.getUpdateTime());
    }

    private static LocalDateTime toLocalDateTime(Date date) {
        return date == null ? null : LocalDateTime.ofInstant(date.toInstant(), ZoneId.systemDefault());
    }

    private static Date toDate(LocalDateTime ldt) {
        return ldt == null ? null : Date.from(ldt.atZone(ZoneId.systemDefault()).toInstant());
    }
}
