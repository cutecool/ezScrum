package com.ezscrum.dao;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.Date;
import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import com.ezscrum.dao.exception.DaoCheckException;
import com.ezscrum.dao.vo.ReleaseObject;
import com.ezscrum.persistence.entity.ReleaseEntity;
import com.ezscrum.persistence.repository.ReleaseJpaRepository;
import com.ezscrum.util.DateUtil;

@Repository
public class ReleaseDao {

    private final ReleaseJpaRepository releaseJpaRepository;
    private final SequenceDao sequenceDao;

    public ReleaseDao(ReleaseJpaRepository releaseJpaRepository, SequenceDao sequenceDao) {
        this.releaseJpaRepository = releaseJpaRepository;
        this.sequenceDao = sequenceDao;
    }

    @Transactional(rollbackFor = DaoCheckException.class)
    public long create(ReleaseObject release) throws DaoCheckException {
        long currentTime = System.currentTimeMillis();
        long releaseId = sequenceDao.increaseReleaseId(release.getProjectId());

        ReleaseEntity entity = new ReleaseEntity();
        entity.setReleaseId(releaseId);
        entity.setName(release.getName());
        entity.setDescription(release.getDescription());
        entity.setStartDate(toLocalDateTime(DateUtil.dayFilter(release.getStartDateString())));
        entity.setEndDate(toLocalDateTime(DateUtil.dayFilter(release.getEndDateString())));
        entity.setProjectId(release.getProjectId());
        entity.setCreateTime(currentTime);
        entity.setUpdateTime(currentTime);

        return releaseJpaRepository.saveAndFlush(entity).getId();
    }

    @Transactional(readOnly = true)
    public ReleaseObject get(long id) throws DaoCheckException {
        return releaseJpaRepository.findById(id)
                .map(this::toDomain)
                .orElse(null);
    }

    @Transactional
    public boolean update(ReleaseObject release) {
        Optional<ReleaseEntity> opt = releaseJpaRepository.findById(release.getId());
        if (opt.isEmpty()) {
            return false;
        }
        ReleaseEntity entity = opt.get();
        entity.setName(release.getName());
        entity.setDescription(release.getDescription());
        entity.setStartDate(toLocalDateTime(DateUtil.dayFilter(release.getStartDateString())));
        entity.setEndDate(toLocalDateTime(DateUtil.dayFilter(release.getEndDateString())));
        entity.setUpdateTime(System.currentTimeMillis());
        releaseJpaRepository.saveAndFlush(entity);
        return true;
    }

    @Transactional
    public boolean delete(long id) {
        if (!releaseJpaRepository.existsById(id)) {
            return false;
        }
        releaseJpaRepository.deleteById(id);
        releaseJpaRepository.flush();
        return true;
    }

    @Transactional(readOnly = true)
    public List<ReleaseObject> getReleasesByProjectId(long projectId) throws DaoCheckException {
        return releaseJpaRepository.findByProjectIdOrderByIdAsc(projectId).stream()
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
