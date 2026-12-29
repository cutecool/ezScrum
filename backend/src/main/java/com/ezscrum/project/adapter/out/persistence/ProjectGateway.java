package com.ezscrum.project.adapter.out.persistence;

import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import com.ezscrum.account.domain.enums.RoleEnum;
import com.ezscrum.shared.domain.exception.GatewayCheckException;
import com.ezscrum.project.domain.model.ProjectObject;
import com.ezscrum.project.domain.model.ScrumRole;
import com.ezscrum.project.adapter.out.persistence.entity.ProjectEntity;
import com.ezscrum.project.adapter.out.persistence.entity.ScrumRoleEntity;
import com.ezscrum.project.adapter.out.persistence.entity.SequenceEntity;
import com.ezscrum.project.adapter.out.persistence.repository.ProjectPoRepository;
import com.ezscrum.account.adapter.out.persistence.repository.ProjectRolePoRepository;
import com.ezscrum.project.adapter.out.persistence.repository.ScrumRolePoRepository;
import com.ezscrum.project.adapter.out.persistence.repository.SequencePoRepository;

@Repository
public class ProjectGateway {

    private final ProjectPoRepository projectPoRepository;
    private final ScrumRolePoRepository scrumRolePoRepository;
    private final ProjectRolePoRepository projectRolePoRepository;
    private final SequencePoRepository sequencePoRepository;

    public ProjectGateway(ProjectPoRepository projectPoRepository,
                      ScrumRolePoRepository scrumRolePoRepository,
                      ProjectRolePoRepository projectRolePoRepository,
                      SequencePoRepository sequencePoRepository) {
        this.projectPoRepository = projectPoRepository;
        this.scrumRolePoRepository = scrumRolePoRepository;
        this.projectRolePoRepository = projectRolePoRepository;
        this.sequencePoRepository = sequencePoRepository;
    }

    @Transactional(rollbackFor = GatewayCheckException.class)
    public long create(ProjectObject project) throws GatewayCheckException {
        long createTime = System.currentTimeMillis();

        ProjectEntity entity = new ProjectEntity();
        entity.setName(project.getName());
        entity.setComment(project.getComment());
        entity.setProductOwner(project.getManager() != null ? project.getManager() : "");
        entity.setAttachMaxSize(project.getAttachFileSize());
        entity.setCreateTime(createTime);
        entity.setUpdateTime(createTime);

        Long pid = projectPoRepository.saveAndFlush(entity).getId();
        if (pid == null || pid <= 0) {
            throw new GatewayCheckException("Failed to create project record for name=" + project.getName());
        }

        for (RoleEnum role : RoleEnum.values()) {
            ScrumRole defaultRole = new ScrumRole(role);
            scrumRolePoRepository.save(toScrumRoleEntity(pid, role, defaultRole, createTime));
        }

        SequenceEntity sequence = new SequenceEntity();
        sequence.setProjectId(pid);
        sequence.setReleaseIdx(0L);
        sequence.setSprintIdx(0L);
        sequence.setIssueIdx(0L);
        sequence.setTagIdx(0L);
        sequence.setIncrement(1L);
        sequencePoRepository.saveAndFlush(sequence);

        return pid;
    }

    @Transactional
    public long createScrumRole(long projectId, RoleEnum role, ScrumRole scrumRole) {
        long createTime = System.currentTimeMillis();
        ScrumRoleEntity entity = toScrumRoleEntity(projectId, role, scrumRole, createTime);
        return scrumRolePoRepository.saveAndFlush(entity).getId();
    }

    @Transactional(readOnly = true)
    public ScrumRole getScrumRole(long projectId, String projectName, RoleEnum role) {
        return scrumRolePoRepository.findByProjectIdAndRole(projectId, role.getIndex())
                .map(entity -> toScrumRoleDomain(entity, projectName, role))
                .orElse(null);
    }

    @Transactional
    public boolean updateScrumRole(long projectId, RoleEnum role, ScrumRole scrumRole) {
        Optional<ScrumRoleEntity> opt = scrumRolePoRepository.findByProjectIdAndRole(projectId, role.getIndex());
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
        scrumRolePoRepository.saveAndFlush(entity);
        return true;
    }

    @Transactional(readOnly = true)
    public ProjectObject get(long id) {
        return projectPoRepository.findById(id)
                .map(this::toDomain)
                .orElse(null);
    }

    @Transactional(readOnly = true)
    public ProjectObject get(String name) {
        return projectPoRepository.findByName(name)
                .map(this::toDomain)
                .orElse(null);
    }

    @Transactional(readOnly = true)
    public List<ProjectObject> getAllProjects() {
        return projectPoRepository.findAll().stream()
                .filter(p -> !"system".equalsIgnoreCase(p.getName()))
                .map(this::toDomain)
                .toList();
    }

    @Transactional
    public boolean update(ProjectObject project) {
        Optional<ProjectEntity> opt = projectPoRepository.findById(project.getId());
        if (opt.isEmpty()) {
            return false;
        }
        ProjectEntity entity = opt.get();
        entity.setComment(project.getComment());
        entity.setProductOwner(project.getManager() != null ? project.getManager() : "");
        entity.setAttachMaxSize(project.getAttachFileSize());
        entity.setUpdateTime(System.currentTimeMillis());
        projectPoRepository.saveAndFlush(entity);
        return true;
    }

    @Transactional
    public boolean delete(long id) {
        scrumRolePoRepository.deleteByProjectId(id);
        projectRolePoRepository.deleteByProjectId(id);
        sequencePoRepository.deleteByProjectId(id);
        if (!projectPoRepository.existsById(id)) {
            return false;
        }
        projectPoRepository.deleteById(id);
        projectPoRepository.flush();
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
