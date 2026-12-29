package com.ezscrum.sprint.adapter.out.persistence;

import com.ezscrum.project.adapter.out.persistence.SequenceGateway;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.ZoneId;
import java.util.Date;
import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import com.ezscrum.shared.domain.exception.GatewayCheckException;
import com.ezscrum.sprint.domain.model.SprintObject;
import com.ezscrum.sprint.adapter.out.persistence.entity.SprintEntity;
import com.ezscrum.sprint.adapter.out.persistence.repository.SprintPoRepository;
import com.ezscrum.infrastructure.util.DateUtil;

@Repository
public class SprintGateway {

    private final SprintPoRepository sprintPoRepository;
    private final SequenceGateway sequenceGateway;

    public SprintGateway(SprintPoRepository sprintPoRepository, SequenceGateway sequenceGateway) {
        this.sprintPoRepository = sprintPoRepository;
        this.sequenceGateway = sequenceGateway;
    }

    @Transactional(rollbackFor = GatewayCheckException.class)
    public long create(SprintObject sprint) throws GatewayCheckException {
        long currentTime = System.currentTimeMillis();
        long sprintId = sequenceGateway.increaseSprintId(sprint.getProjectId());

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

        return sprintPoRepository.saveAndFlush(entity).getId();
    }

    @Transactional(readOnly = true)
    public SprintObject get(long id) throws GatewayCheckException {
        return sprintPoRepository.findById(id)
                .map(this::toDomain)
                .orElse(null);
    }

    @Transactional
    public boolean update(SprintObject sprint) {
        Optional<SprintEntity> opt = sprintPoRepository.findById(sprint.getId());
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
        sprintPoRepository.saveAndFlush(entity);
        return true;
    }

    @Transactional
    public boolean updateSprintId(long sprintId, long newSprintId) {
        Optional<SprintEntity> opt = sprintPoRepository.findById(sprintId);
        if (opt.isEmpty()) {
            return false;
        }
        SprintEntity entity = opt.get();
        entity.setSprintId(newSprintId);
        sprintPoRepository.saveAndFlush(entity);
        return true;
    }

    @Transactional
    public boolean delete(long id) {
        if (!sprintPoRepository.existsById(id)) {
            return false;
        }
        sprintPoRepository.deleteById(id);
        sprintPoRepository.flush();
        return true;
    }

    @Transactional(readOnly = true)
    public List<SprintObject> getSprintsByProjectId(long projectId) throws GatewayCheckException {
        return sprintPoRepository.findByProjectIdOrderByIdAsc(projectId).stream()
                .map(this::toDomain)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<SprintObject> getDurationSprints(long projectId, Date startDate, Date endDate) throws GatewayCheckException {
        LocalDateTime start = toLocalDateTime(DateUtil.dayFilter(startDate));
        LocalDateTime end = toLocalDateTime(DateUtil.dayFilter(endDate));
        return sprintPoRepository.findDurationSprints(projectId, start, end).stream()
                .map(this::toDomain)
                .toList();
    }

    @Transactional(readOnly = true)
    public SprintObject getLatestSprintByProjectId(long projectId) throws GatewayCheckException {
        return sprintPoRepository.findFirstByProjectIdOrderByStartDateDescIdDesc(projectId)
                .map(this::toDomain)
                .orElse(null);
    }

    @Transactional(readOnly = true)
    public SprintObject getCurrentSprintByProjectId(long projectId, Date currentDate) throws GatewayCheckException {
        LocalDate localDate = currentDate.toInstant().atZone(ZoneId.systemDefault()).toLocalDate();
        LocalDateTime startOfDay = localDate.atStartOfDay();
        LocalDateTime endOfDay = localDate.atTime(LocalTime.of(23, 59, 59));
        return sprintPoRepository.findCurrentSprints(projectId, startOfDay, endOfDay)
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
