package com.ezscrum.project.application.service;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Set;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.ezscrum.account.adapter.out.persistence.AccountDao;
import com.ezscrum.project.adapter.out.persistence.ProjectDao;
import com.ezscrum.account.domain.enums.RoleEnum;
import com.ezscrum.shared.domain.exception.DaoCheckException;
import com.ezscrum.account.domain.model.AccountObject;
import com.ezscrum.project.domain.model.ProjectObject;
import com.ezscrum.account.domain.model.ProjectRole;
import com.ezscrum.project.domain.model.ScrumRole;
import com.ezscrum.shared.domain.exception.ConflictException;
import com.ezscrum.shared.domain.exception.ResourceNotFoundException;

@Service
public class ProjectService {

    private final ProjectDao projectDao;
    private final AccountDao accountDao;

    public ProjectService(ProjectDao projectDao, AccountDao accountDao) {
        this.projectDao = projectDao;
        this.accountDao = accountDao;
    }

    public record ProjectDto(
            long id,
            String name,
            String comment,
            String manager,
            long attachFileSize,
            long createTime,
            long updateTime
    ) {
        public static ProjectDto from(ProjectObject p) {
            return new ProjectDto(
                    p.getId(),
                    p.getName(),
                    p.getComment(),
                    p.getManager(),
                    p.getAttachFileSize(),
                    p.getCreateTime(),
                    p.getUpdateTime()
            );
        }
    }

    public record ProjectMemberDto(
            long accountId,
            String username,
            String nickName,
            String displayName,
            String email,
            boolean enable,
            List<RoleEnum> roles
    ) {
    }

    public record ScrumRoleDto(
            RoleEnum role,
            boolean accessProductBacklog,
            boolean accessReleasePlan,
            boolean accessSprintPlan,
            boolean accessSprintBacklog,
            boolean accessTaskBoard,
            boolean accessUnplannedItem,
            boolean accessRetrospective,
            boolean readReport,
            boolean editProject
    ) {
        public static ScrumRoleDto from(RoleEnum role, ScrumRole sr) {
            return new ScrumRoleDto(
                    role,
                    Boolean.TRUE.equals(sr.getAccessProductBacklog()),
                    Boolean.TRUE.equals(sr.getAccessReleasePlan()),
                    Boolean.TRUE.equals(sr.getAccessSprintPlan()),
                    Boolean.TRUE.equals(sr.getAccessSprintBacklog()),
                    Boolean.TRUE.equals(sr.getAccessTaskBoard()),
                    Boolean.TRUE.equals(sr.getAccessUnplannedItem()),
                    Boolean.TRUE.equals(sr.getAccessRetrospective()),
                    Boolean.TRUE.equals(sr.getReadReport()),
                    Boolean.TRUE.equals(sr.getEditProject())
            );
        }
    }

    @Transactional(readOnly = true)
    public List<ProjectDto> listVisibleProjects(boolean isSystemAdmin, Set<Long> allowedProjectIds) {
        List<ProjectObject> all = projectDao.getAllProjects();
        if (isSystemAdmin) {
            return all.stream()
                    .sorted(Comparator.comparing(ProjectObject::getName, String.CASE_INSENSITIVE_ORDER))
                    .map(ProjectDto::from)
                    .toList();
        }
        Set<Long> allowedIds = allowedProjectIds != null ? allowedProjectIds : Set.of();
        return all.stream()
                .filter(p -> allowedIds.contains(p.getId()))
                .sorted(Comparator.comparing(ProjectObject::getName, String.CASE_INSENSITIVE_ORDER))
                .map(ProjectDto::from)
                .toList();
    }

    @Transactional(readOnly = true)
    public ProjectDto getProject(long projectId) {
        return ProjectDto.from(requireProject(projectId));
    }

    @Transactional(rollbackFor = DaoCheckException.class)
    public ProjectDto createProject(String name, String comment, String manager, Long attachFileSize) {
        String trimmedName = name.trim();
        if ("system".equalsIgnoreCase(trimmedName)) {
            throw new IllegalArgumentException("Project name 'system' is reserved");
        }
        if (projectDao.get(trimmedName) != null) {
            throw new ConflictException("Project name already exists: " + trimmedName);
        }
        ProjectObject project = new ProjectObject(trimmedName)
                .setComment(comment != null ? comment.trim() : "")
                .setManager(manager != null ? manager.trim() : "")
                .setAttachFileSize(attachFileSize != null && attachFileSize > 0 ? attachFileSize : 2L);
        try {
            long id = projectDao.create(project);
            return ProjectDto.from(requireProject(id));
        } catch (DaoCheckException e) {
            throw new IllegalStateException("Failed to create project: " + e.getMessage(), e);
        }
    }

    @Transactional
    public ProjectDto updateProject(long projectId, String comment, String manager, Long attachFileSize) {
        ProjectObject existing = requireProject(projectId);
        if (comment != null) {
            existing.setComment(comment.trim());
        }
        if (manager != null) {
            existing.setManager(manager.trim());
        }
        if (attachFileSize != null && attachFileSize > 0) {
            existing.setAttachFileSize(attachFileSize);
        }
        projectDao.update(existing);
        return ProjectDto.from(requireProject(projectId));
    }

    @Transactional
    public void deleteProject(long projectId) {
        requireProject(projectId);
        projectDao.delete(projectId);
    }

    @Transactional(readOnly = true)
    public List<ProjectMemberDto> listMembers(long projectId) {
        requireProject(projectId);
        return accountDao.getProjectMembers(projectId).stream()
                .sorted(Comparator.comparing(AccountObject::getDisplayName, String.CASE_INSENSITIVE_ORDER))
                .map(acc -> toMemberDto(projectId, acc))
                .toList();
    }

    @Transactional(readOnly = true)
    public List<ProjectMemberDto> listWorkers(long projectId) {
        requireProject(projectId);
        return accountDao.getProjectWorkers(projectId).stream()
                .sorted(Comparator.comparing(AccountObject::getDisplayName, String.CASE_INSENSITIVE_ORDER))
                .map(acc -> toMemberDto(projectId, acc))
                .toList();
    }

    @Transactional(readOnly = true)
    public List<ProjectMemberDto> listAvailableAccounts(long projectId) {
        requireProject(projectId);
        Set<Long> memberIds = accountDao.getProjectMembers(projectId).stream()
                .map(AccountObject::getId)
                .collect(java.util.stream.Collectors.toSet());
        return accountDao.getAllAccounts().stream()
                .filter(AccountObject::getEnable)
                .filter(acc -> !memberIds.contains(acc.getId()))
                .sorted(Comparator.comparing(AccountObject::getDisplayName, String.CASE_INSENSITIVE_ORDER))
                .map(acc -> new ProjectMemberDto(
                        acc.getId(),
                        acc.getUsername(),
                        acc.getNickName(),
                        acc.getDisplayName(),
                        acc.getEmail(),
                        acc.getEnable(),
                        List.of()
                ))
                .toList();
    }

    @Transactional
    public List<ProjectMemberDto> addMemberRole(long projectId, long accountId, RoleEnum role) {
        requireProject(projectId);
        if (accountDao.get(accountId) == null) {
            throw new ResourceNotFoundException("Account not found: " + accountId);
        }
        boolean alreadyHas = accountDao.getProjectRoles(accountId).stream()
                .anyMatch(r -> r.getProjectId() == projectId && r.getRole() == role);
        if (!alreadyHas) {
            accountDao.createProjectRole(projectId, accountId, role);
        }
        return listMembers(projectId);
    }

    @Transactional
    public void removeMemberRole(long projectId, long accountId, RoleEnum role) {
        requireProject(projectId);
        accountDao.deleteProjectRole(projectId, accountId, role);
    }

    @Transactional(readOnly = true)
    public List<ScrumRoleDto> listScrumRoles(long projectId) {
        ProjectObject project = requireProject(projectId);
        List<ScrumRoleDto> result = new ArrayList<>();
        for (RoleEnum role : RoleEnum.values()) {
            if (role == RoleEnum.DISABLE) {
                continue;
            }
            ScrumRole sr = projectDao.getScrumRole(projectId, project.getName(), role);
            if (sr == null) {
                sr = new ScrumRole(role);
            }
            result.add(ScrumRoleDto.from(role, sr));
        }
        return result;
    }

    @Transactional
    public ScrumRoleDto updateScrumRole(long projectId, RoleEnum role, ScrumRoleDto dto) {
        ProjectObject project = requireProject(projectId);
        ScrumRole sr = new ScrumRole(role);
        sr.setAccessProductBacklog(dto.accessProductBacklog());
        sr.setAccessReleasePlan(dto.accessReleasePlan());
        sr.setAccessSprintPlan(dto.accessSprintPlan());
        sr.setAccessSprintBacklog(dto.accessSprintBacklog());
        sr.setAccessTaskBoard(dto.accessTaskBoard());
        sr.setAccessUnplannedItem(dto.accessUnplannedItem());
        sr.setAccessRetrospective(dto.accessRetrospective());
        sr.setReadReport(dto.readReport());
        sr.setEditProject(dto.editProject());
        boolean updated = projectDao.updateScrumRole(projectId, role, sr);
        if (!updated) {
            projectDao.createScrumRole(projectId, role, sr);
        }
        ScrumRole reloaded = projectDao.getScrumRole(projectId, project.getName(), role);
        return ScrumRoleDto.from(role, reloaded != null ? reloaded : sr);
    }

    public ProjectObject requireProject(long projectId) {
        ProjectObject project = projectDao.get(projectId);
        if (project == null) {
            throw new ResourceNotFoundException("Project not found: " + projectId);
        }
        return project;
    }

    private ProjectMemberDto toMemberDto(long projectId, AccountObject acc) {
        List<RoleEnum> roles = accountDao.getProjectRoles(acc.getId()).stream()
                .filter(r -> r.getProjectId() == projectId && r.getRole() != null && r.getRole() != RoleEnum.DISABLE)
                .map(ProjectRole::getRole)
                .distinct()
                .toList();
        return new ProjectMemberDto(
                acc.getId(),
                acc.getUsername(),
                acc.getNickName(),
                acc.getDisplayName(),
                acc.getEmail(),
                acc.getEnable(),
                roles
        );
    }
}
