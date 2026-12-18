package com.ezscrum.dao;

import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import com.ezscrum.dao.enums.RoleEnum;
import com.ezscrum.dao.exception.DaoCheckException;
import com.ezscrum.dao.vo.ProjectObject;
import com.ezscrum.dao.vo.ScrumRole;
import com.ezscrum.persistence.entity.ProjectEntity;
import com.ezscrum.persistence.entity.ScrumRoleEntity;
import com.ezscrum.persistence.entity.SequenceEntity;
import com.ezscrum.persistence.repository.ProjectJpaRepository;
import com.ezscrum.persistence.repository.ProjectRoleJpaRepository;
import com.ezscrum.persistence.repository.ScrumRoleJpaRepository;
import com.ezscrum.persistence.repository.SequenceJpaRepository;

@Repository
public class ProjectDao {

    private final ProjectJpaRepository projectJpaRepository;
    private final ScrumRoleJpaRepository scrumRoleJpaRepository;
    private final ProjectRoleJpaRepository projectRoleJpaRepository;
    private final SequenceJpaRepository sequenceJpaRepository;

    public ProjectDao(ProjectJpaRepository projectJpaRepository,
                      ScrumRoleJpaRepository scrumRoleJpaRepository,
                      ProjectRoleJpaRepository projectRoleJpaRepository,
                      SequenceJpaRepository sequenceJpaRepository) {
        this.projectJpaRepository = projectJpaRepository;
        this.scrumRoleJpaRepository = scrumRoleJpaRepository;
        this.projectRoleJpaRepository = projectRoleJpaRepository;
        this.sequenceJpaRepository = sequenceJpaRepository;
    }

    @Transactional(rollbackFor = DaoCheckException.class)
    public long create(ProjectObject project) throws DaoCheckException {
        long createTime = System.currentTimeMillis();

        ProjectEntity entity = new ProjectEntity();
        entity.setName(project.getName());
        entity.setComment(project.getComment());
        entity.setProductOwner(project.getManager() != null ? project.getManager() : "");
        entity.setAttachMaxSize(project.getAttachFileSize());
        entity.setCreateTime(createTime);
        entity.setUpdateTime(createTime);

        Long pid = projectJpaRepository.saveAndFlush(entity).getId();
        if (pid == null || pid <= 0) {
            throw new DaoCheckException("Failed to create project record for name=" + project.getName());
        }

        for (RoleEnum role : RoleEnum.values()) {
            ScrumRole defaultRole = new ScrumRole(role);
            scrumRoleJpaRepository.save(toScrumRoleEntity(pid, role, defaultRole, createTime));
        }

        SequenceEntity sequence = new SequenceEntity();
        sequence.setProjectId(pid);
        sequence.setReleaseIdx(0L);
        sequence.setSprintIdx(0L);
        sequence.setIssueIdx(0L);
        sequence.setTagIdx(0L);
        sequence.setIncrement(1L);
        sequenceJpaRepository.saveAndFlush(sequence);

        return pid;
    }

    @Transactional
    public long createScrumRole(long projectId, RoleEnum role, ScrumRole scrumRole) {
        long createTime = System.currentTimeMillis();
        ScrumRoleEntity entity = toScrumRoleEntity(projectId, role, scrumRole, createTime);
        return scrumRoleJpaRepository.saveAndFlush(entity).getId();
    }

    @Transactional(readOnly = true)
    public ScrumRole getScrumRole(long projectId, String projectName, RoleEnum role) {
        return scrumRoleJpaRepository.findByProjectIdAndRole(projectId, role.getIndex())
                .map(entity -> toScrumRoleDomain(entity, projectName, role))
                .orElse(null);
    }

    @Transactional
    public boolean updateScrumRole(long projectId, RoleEnum role, ScrumRole scrumRole) {
        Optional<ScrumRoleEntity> opt = scrumRoleJpaRepository.findByProjectIdAndRole(projectId, role.getIndex());
        if (opt.isEmpty()) {
            return false;
        }
        ScrumRoleEntity entity = opt.get();
        entity.setAccessProductBacklog(Boolean.TRUE.equals(scrumRole.getAccessProductBacklog()));
        entity.setAccessReleasePlan(Boolean.TRUE.equals(scrumRole.getAccessReleasePlan()));
        entity.setAccessReport(Boolean.TRUE.equals(scrumRole.getReadReport()));
        entity.setAccessRetrospective(Boolean.TRUE.equals(scrumRole.getAccessRetrospective()));
        entity.setAccessSprintBacklog(Boolean.TRUE.equals(scrumRole.getAccessSprintBacklog()));
        entity.setAccessSprintPlan(Boolean.TRUE.equals(scrumRole.getAccessSprintPlan()));
        entity.setAccessUnplanned(Boolean.TRUE.equals(scrumRole.getAccessUnplannedItem()));
        entity.setAccessTaskboard(Boolean.TRUE.equals(scrumRole.getAccessTaskBoard()));
        entity.setAccessEditProject(Boolean.TRUE.equals(scrumRole.getEditProject()));
        entity.setUpdateTime(System.currentTimeMillis());
        scrumRoleJpaRepository.saveAndFlush(entity);
        return true;
    }

    @Transactional(readOnly = true)
    public ProjectObject get(long id) {
        return projectJpaRepository.findById(id)
                .map(this::toDomain)
                .orElse(null);
    }

    @Transactional(readOnly = true)
    public ProjectObject get(String name) {
        return projectJpaRepository.findByName(name)
                .map(this::toDomain)
                .orElse(null);
    }

    @Transactional(readOnly = true)
    public List<ProjectObject> getAllProjects() {
        return projectJpaRepository.findAll().stream()
                .filter(p -> !"system".equalsIgnoreCase(p.getName()))
                .map(this::toDomain)
                .toList();
    }

    @Transactional
    public boolean update(ProjectObject project) {
        Optional<ProjectEntity> opt = projectJpaRepository.findById(project.getId());
        if (opt.isEmpty()) {
            return false;
        }
        ProjectEntity entity = opt.get();
        entity.setComment(project.getComment());
        entity.setProductOwner(project.getManager() != null ? project.getManager() : "");
        entity.setAttachMaxSize(project.getAttachFileSize());
        entity.setUpdateTime(System.currentTimeMillis());
        projectJpaRepository.saveAndFlush(entity);
        return true;
    }

    @Transactional
    public boolean delete(long id) {
        scrumRoleJpaRepository.deleteByProjectId(id);
        projectRoleJpaRepository.deleteByProjectId(id);
        sequenceJpaRepository.deleteByProjectId(id);
        if (!projectJpaRepository.existsById(id)) {
            return false;
        }
        projectJpaRepository.deleteById(id);
        projectJpaRepository.flush();
        return true;
    }

    private ScrumRoleEntity toScrumRoleEntity(long projectId, RoleEnum role, ScrumRole scrumRole, long time) {
        ScrumRoleEntity entity = new ScrumRoleEntity();
        entity.setProjectId(projectId);
        entity.setRole(role.getIndex());
        entity.setAccessProductBacklog(Boolean.TRUE.equals(scrumRole.getAccessProductBacklog()));
        entity.setAccessReleasePlan(Boolean.TRUE.equals(scrumRole.getAccessReleasePlan()));
        entity.setAccessReport(Boolean.TRUE.equals(scrumRole.getReadReport()));
        entity.setAccessRetrospective(Boolean.TRUE.equals(scrumRole.getAccessRetrospective()));
        entity.setAccessSprintBacklog(Boolean.TRUE.equals(scrumRole.getAccessSprintBacklog()));
        entity.setAccessSprintPlan(Boolean.TRUE.equals(scrumRole.getAccessSprintPlan()));
        entity.setAccessUnplanned(Boolean.TRUE.equals(scrumRole.getAccessUnplannedItem()));
        entity.setAccessTaskboard(Boolean.TRUE.equals(scrumRole.getAccessTaskBoard()));
        entity.setAccessEditProject(Boolean.TRUE.equals(scrumRole.getEditProject()));
        entity.setCreateTime(time);
        entity.setUpdateTime(time);
        return entity;
    }

    private ScrumRole toScrumRoleDomain(ScrumRoleEntity entity, String projectName, RoleEnum role) {
        ScrumRole scrumRole = new ScrumRole();
        scrumRole.setProjectName(projectName);
        scrumRole.setRoleName(role.name());
        scrumRole.setisGuest(RoleEnum.Guest == role);
        scrumRole.setAccessProductBacklog(entity.isAccessProductBacklog());
        scrumRole.setAccessReleasePlan(entity.isAccessReleasePlan());
        scrumRole.setReadReport(entity.isAccessReport());
        scrumRole.setAccessRetrospective(entity.isAccessRetrospective());
        scrumRole.setAccessSprintBacklog(entity.isAccessSprintBacklog());
        scrumRole.setAccessSprintPlan(entity.isAccessSprintPlan());
        scrumRole.setAccessUnplannedItem(entity.isAccessUnplanned());
        scrumRole.setAccessTaskBoard(entity.isAccessTaskboard());
        scrumRole.setEditProject(entity.isAccessEditProject());
        return scrumRole;
    }

    private ProjectObject toDomain(ProjectEntity entity) {
        return new ProjectObject()
                .setId(entity.getId())
                .setName(entity.getName())
                .setComment(entity.getComment())
                .setManager(entity.getProductOwner())
                .setAttachFileSize(entity.getAttachMaxSize())
                .setCreateTime(entity.getCreateTime())
                .setUpdateTime(entity.getUpdateTime());
    }
}
