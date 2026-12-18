package com.ezscrum.dao;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.ZoneId;
import java.util.Date;
import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import com.ezscrum.dao.exception.DaoCheckException;
import com.ezscrum.dao.vo.SprintObject;
import com.ezscrum.persistence.entity.SprintEntity;
import com.ezscrum.persistence.repository.SprintJpaRepository;
import com.ezscrum.util.DateUtil;

@Repository
public class SprintDao {

    private final SprintJpaRepository sprintJpaRepository;
    private final SequenceDao sequenceDao;

    public SprintDao(SprintJpaRepository sprintJpaRepository, SequenceDao sequenceDao) {
        this.sprintJpaRepository = sprintJpaRepository;
        this.sequenceDao = sequenceDao;
    }

    @Transactional(rollbackFor = DaoCheckException.class)
    public long create(SprintObject sprint) throws DaoCheckException {
        long currentTime = System.currentTimeMillis();
        long sprintId = sequenceDao.increaseSprintId(sprint.getProjectId());

        SprintEntity entity = new SprintEntity();
        entity.setSprintId(sprintId);
        entity.setGoal(sprint.getGoal());
        entity.setInterval(sprint.getInterval());
        entity.setMembers(sprint.getMembers());
        entity.setAvailableHours(sprint.getAvailableHours());
        entity.setFocusFactor(sprint.getFocusFactor());
        entity.setStartDate(toLocalDateTime(sprint.getStartDate()));
        entity.setEndDate(toLocalDateTime(sprint.getEndDate()));
        entity.setDemoDate(toLocalDateTime(sprint.getDemoDate()));
        entity.setDemoPlace(sprint.getDemoPlace());
        entity.setDailyInfo(sprint.getDailyInfo());
        entity.setProjectId(sprint.getProjectId());
        entity.setCreateTime(currentTime);
        entity.setUpdateTime(currentTime);

        return sprintJpaRepository.saveAndFlush(entity).getId();
    }

    @Transactional(readOnly = true)
    public SprintObject get(long id) throws DaoCheckException {
        return sprintJpaRepository.findById(id)
                .map(this::toDomain)
                .orElse(null);
    }

    @Transactional
    public boolean update(SprintObject sprint) {
        Optional<SprintEntity> opt = sprintJpaRepository.findById(sprint.getId());
        if (opt.isEmpty()) {
            return false;
        }
        SprintEntity entity = opt.get();
        entity.setGoal(sprint.getGoal());
        entity.setInterval(sprint.getInterval());
        entity.setMembers(sprint.getMembers());
        entity.setAvailableHours(sprint.getAvailableHours());
        entity.setFocusFactor(sprint.getFocusFactor());
        entity.setStartDate(toLocalDateTime(sprint.getStartDate()));
        entity.setEndDate(toLocalDateTime(sprint.getEndDate()));
        entity.setDemoDate(toLocalDateTime(sprint.getDemoDate()));
        entity.setDemoPlace(sprint.getDemoPlace());
        entity.setDailyInfo(sprint.getDailyInfo());
        entity.setUpdateTime(System.currentTimeMillis());
        sprintJpaRepository.saveAndFlush(entity);
        return true;
    }

    @Transactional
    public boolean updateSprintId(long sprintId, long newSprintId) {
        Optional<SprintEntity> opt = sprintJpaRepository.findById(sprintId);
        if (opt.isEmpty()) {
            return false;
        }
        SprintEntity entity = opt.get();
        entity.setSprintId(newSprintId);
        sprintJpaRepository.saveAndFlush(entity);
        return true;
    }

    @Transactional
    public boolean delete(long id) {
        if (!sprintJpaRepository.existsById(id)) {
            return false;
        }
        sprintJpaRepository.deleteById(id);
        sprintJpaRepository.flush();
        return true;
    }

    @Transactional(readOnly = true)
    public List<SprintObject> getSprintsByProjectId(long projectId) throws DaoCheckException {
        return sprintJpaRepository.findByProjectIdOrderByIdAsc(projectId).stream()
                .map(this::toDomain)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<SprintObject> getDurationSprints(long projectId, Date startDate, Date endDate) throws DaoCheckException {
        LocalDateTime start = toLocalDateTime(DateUtil.dayFilter(startDate));
        LocalDateTime end = toLocalDateTime(DateUtil.dayFilter(endDate));
        return sprintJpaRepository.findDurationSprints(projectId, start, end).stream()
                .map(this::toDomain)
                .toList();
    }

    @Transactional(readOnly = true)
    public SprintObject getLatestSprintByProjectId(long projectId) throws DaoCheckException {
        return sprintJpaRepository.findFirstByProjectIdOrderByStartDateDescIdDesc(projectId)
                .map(this::toDomain)
                .orElse(null);
    }

    @Transactional(readOnly = true)
    public SprintObject getCurrentSprintByProjectId(long projectId, Date currentDate) throws DaoCheckException {
        LocalDate localDate = currentDate.toInstant().atZone(ZoneId.systemDefault()).toLocalDate();
        LocalDateTime startOfDay = localDate.atStartOfDay();
        LocalDateTime endOfDay = localDate.atTime(LocalTime.of(23, 59, 59));
        return sprintJpaRepository.findCurrentSprints(projectId, startOfDay, endOfDay)
                .stream()
                .findFirst()
                .map(this::toDomain)
                .orElse(null);
    }

    private SprintObject toDomain(SprintEntity entity) {
        return new SprintObject()
                .setId(entity.getId())
                .setProjectId(entity.getProjectId())
                .setSprintId(entity.getSprintId())
                .setGoal(entity.getGoal())
                .setInterval(entity.getInterval())
                .setMembers(entity.getMembers())
                .setAvailableHours(entity.getAvailableHours())
                .setFocusFactor(entity.getFocusFactor())
                .setStartDate(toDate(entity.getStartDate()))
                .setEndDate(toDate(entity.getEndDate()))
                .setDemoDate(toDate(entity.getDemoDate()))
                .setDemoPlace(entity.getDemoPlace())
                .setDailyInfo(entity.getDailyInfo())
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
