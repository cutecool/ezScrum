package com.ezscrum.dao;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import javax.sql.DataSource;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.interceptor.TransactionAspectSupport;

import com.ezscrum.dao.consts.ProjectFieldsConsts;
import com.ezscrum.dao.consts.ProjectRoleFieldConsts;
import com.ezscrum.dao.consts.ScrumRoleFieldConsts;
import com.ezscrum.dao.consts.SequenceFieldConsts;
import com.ezscrum.dao.enums.RoleEnum;
import com.ezscrum.dao.exception.DaoCheckException;
import com.ezscrum.dao.support.MySQLQuerySet;
import com.ezscrum.dao.vo.ProjectObject;
import com.ezscrum.dao.vo.ScrumRole;

@Repository
public class ProjectDao extends AbstractDao<ProjectObject, ProjectObject> {

    private static final Logger logger = LoggerFactory.getLogger(ProjectDao.class);

    public ProjectDao(DataSource dataSource) {
        super(dataSource);
    }

    @Override
    @Transactional(rollbackFor = DaoCheckException.class)
    public long create(ProjectObject project) throws DaoCheckException {
        long pid = createProjectData(project);
        if (pid <= 0) {
            throw new DaoCheckException("Failed to create project record for name=" + project.getName());
        }
        createDefaultRole(pid);
        createSequenceData(pid);
        return pid;
    }

    private long createProjectData(ProjectObject project) throws DaoCheckException {
        long createTime = System.currentTimeMillis();

        MySQLQuerySet valueSet = new MySQLQuerySet();
        valueSet.addTableName(ProjectFieldsConsts.TABLE_NAME);
        valueSet.addInsertValue(ProjectFieldsConsts.NAME, project.getName());
        valueSet.addInsertValue(ProjectFieldsConsts.COMMENT, project.getComment());
        valueSet.addInsertValue(ProjectFieldsConsts.PRODUCT_OWNER, project.getManager() != null ? project.getManager() : "");
        valueSet.addInsertValue(ProjectFieldsConsts.ATTATCH_MAX_SIZE, project.getAttachFileSize());
        valueSet.addInsertValue(ProjectFieldsConsts.CREATE_TIME, createTime);
        valueSet.addInsertValue(ProjectFieldsConsts.UPDATE_TIME, createTime);

        return executeInsert(valueSet.getPreparedInsertQuery());
    }

    private void createDefaultRole(long pid) throws DaoCheckException {
        long createTime = System.currentTimeMillis();
        for (RoleEnum role : RoleEnum.values()) {
            ScrumRole scrumRole = new ScrumRole(role);
            MySQLQuerySet valueSet = new MySQLQuerySet();
            valueSet.addTableName(ScrumRoleFieldConsts.TABLE_NAME);
            valueSet.addInsertValue(ScrumRoleFieldConsts.PROJECT_ID, pid);
            valueSet.addInsertValue(ScrumRoleFieldConsts.ROLE, role.getIndex());
            valueSet.addInsertValue(ScrumRoleFieldConsts.ACCESS_PRODUCT_BACKLOG, scrumRole.getAccessProductBacklog());
            valueSet.addInsertValue(ScrumRoleFieldConsts.ACCESS_RELEASE_PLAN, scrumRole.getAccessReleasePlan());
            valueSet.addInsertValue(ScrumRoleFieldConsts.ACCESS_REPORT, scrumRole.getReadReport());
            valueSet.addInsertValue(ScrumRoleFieldConsts.ACCESS_RETROSPECTIVE, scrumRole.getAccessRetrospective());
            valueSet.addInsertValue(ScrumRoleFieldConsts.ACCESS_SPRINT_BACKLOG, scrumRole.getAccessSprintBacklog());
            valueSet.addInsertValue(ScrumRoleFieldConsts.ACCESS_SPRINT_PLAN, scrumRole.getAccessSprintPlan());
            valueSet.addInsertValue(ScrumRoleFieldConsts.ACCESS_UNPLANNED, scrumRole.getAccessUnplannedItem());
            valueSet.addInsertValue(ScrumRoleFieldConsts.ACCESS_TASKBOARD, scrumRole.getAccessTaskBoard());
            valueSet.addInsertValue(ScrumRoleFieldConsts.ACCESS_EDIT_PROJECT, scrumRole.getEditProject());
            valueSet.addInsertValue(ScrumRoleFieldConsts.CREATE_TIME, createTime);
            valueSet.addInsertValue(ScrumRoleFieldConsts.UPDATE_TIME, createTime);

            executeUpdate(valueSet.getPreparedInsertQuery());
        }
    }

    private void createSequenceData(long pid) throws DaoCheckException {
        MySQLQuerySet valueSet = new MySQLQuerySet();
        valueSet.addTableName(SequenceFieldConsts.TABLE_NAME);
        valueSet.addInsertValue(SequenceFieldConsts.PROJECT_ID, pid);
        valueSet.addInsertValue(SequenceFieldConsts.RELEASE_ID, 0L);
        valueSet.addInsertValue(SequenceFieldConsts.SPRINT_ID, 0L);
        valueSet.addInsertValue(SequenceFieldConsts.ISSUE_ID, 0L);
        valueSet.addInsertValue(SequenceFieldConsts.TAG_ID, 0L);
        valueSet.addInsertValue(SequenceFieldConsts.INCREMENT, 1L);

        executeUpdate(valueSet.getPreparedInsertQuery());
    }

    public long createScrumRole(long projectId, RoleEnum role, ScrumRole scrumRole) {
        long createTime = System.currentTimeMillis();

        MySQLQuerySet valueSet = new MySQLQuerySet();
        valueSet.addTableName(ScrumRoleFieldConsts.TABLE_NAME);
        valueSet.addInsertValue(ScrumRoleFieldConsts.PROJECT_ID, projectId);
        valueSet.addInsertValue(ScrumRoleFieldConsts.ROLE, role.getIndex());
        valueSet.addInsertValue(ScrumRoleFieldConsts.ACCESS_PRODUCT_BACKLOG, scrumRole.getAccessProductBacklog());
        valueSet.addInsertValue(ScrumRoleFieldConsts.ACCESS_RELEASE_PLAN, scrumRole.getAccessReleasePlan());
        valueSet.addInsertValue(ScrumRoleFieldConsts.ACCESS_REPORT, scrumRole.getReadReport());
        valueSet.addInsertValue(ScrumRoleFieldConsts.ACCESS_RETROSPECTIVE, scrumRole.getAccessRetrospective());
        valueSet.addInsertValue(ScrumRoleFieldConsts.ACCESS_SPRINT_BACKLOG, scrumRole.getAccessSprintBacklog());
        valueSet.addInsertValue(ScrumRoleFieldConsts.ACCESS_SPRINT_PLAN, scrumRole.getAccessSprintPlan());
        valueSet.addInsertValue(ScrumRoleFieldConsts.ACCESS_UNPLANNED, scrumRole.getAccessUnplannedItem());
        valueSet.addInsertValue(ScrumRoleFieldConsts.ACCESS_TASKBOARD, scrumRole.getAccessTaskBoard());
        valueSet.addInsertValue(ScrumRoleFieldConsts.ACCESS_EDIT_PROJECT, scrumRole.getEditProject());
        valueSet.addInsertValue(ScrumRoleFieldConsts.CREATE_TIME, createTime);
        valueSet.addInsertValue(ScrumRoleFieldConsts.UPDATE_TIME, createTime);

        return executeInsertSafe(valueSet.getPreparedInsertQuery());
    }

    public ScrumRole getScrumRole(long id, String projectName, RoleEnum role) {
        MySQLQuerySet valueSet = new MySQLQuerySet();
        valueSet.addTableName(ScrumRoleFieldConsts.TABLE_NAME);
        valueSet.addEqualCondition(ScrumRoleFieldConsts.PROJECT_ID, id);
        valueSet.addEqualCondition(ScrumRoleFieldConsts.ROLE, role.getIndex());

        try {
            return executeQuery(valueSet.getPreparedSelectQuery(), result -> {
                if (result.next()) {
                    ScrumRole scrumRole = new ScrumRole();
                    scrumRole.setProjectName(projectName);
                    scrumRole.setRoleName(role.name());
                    scrumRole.setisGuest(RoleEnum.Guest == role);
                    scrumRole.setAccessProductBacklog(result.getBoolean(ScrumRoleFieldConsts.ACCESS_PRODUCT_BACKLOG));
                    scrumRole.setAccessReleasePlan(result.getBoolean(ScrumRoleFieldConsts.ACCESS_RELEASE_PLAN));
                    scrumRole.setReadReport(result.getBoolean(ScrumRoleFieldConsts.ACCESS_REPORT));
                    scrumRole.setAccessRetrospective(result.getBoolean(ScrumRoleFieldConsts.ACCESS_RETROSPECTIVE));
                    scrumRole.setAccessSprintBacklog(result.getBoolean(ScrumRoleFieldConsts.ACCESS_SPRINT_BACKLOG));
                    scrumRole.setAccessSprintPlan(result.getBoolean(ScrumRoleFieldConsts.ACCESS_SPRINT_PLAN));
                    scrumRole.setAccessUnplannedItem(result.getBoolean(ScrumRoleFieldConsts.ACCESS_UNPLANNED));
                    scrumRole.setAccessTaskBoard(result.getBoolean(ScrumRoleFieldConsts.ACCESS_TASKBOARD));
                    scrumRole.setEditProject(result.getBoolean(ScrumRoleFieldConsts.ACCESS_EDIT_PROJECT));
                    return scrumRole;
                }
                return null;
            });
        } catch (DaoCheckException ex) {
            logger.error("Failed to get scrum role data. ex: {}", ex.getMessage(), ex);
        }
        return null;
    }

    public boolean updateScrumRole(long projectId, RoleEnum role, ScrumRole scrumRole) {
        MySQLQuerySet valueSet = new MySQLQuerySet();
        valueSet.addTableName(ScrumRoleFieldConsts.TABLE_NAME);
        valueSet.addEqualCondition(ScrumRoleFieldConsts.PROJECT_ID, projectId);
        valueSet.addEqualCondition(ScrumRoleFieldConsts.ROLE, role.getIndex());
        valueSet.addInsertValue(ScrumRoleFieldConsts.ACCESS_PRODUCT_BACKLOG, scrumRole.getAccessProductBacklog());
        valueSet.addInsertValue(ScrumRoleFieldConsts.ACCESS_RELEASE_PLAN, scrumRole.getAccessReleasePlan());
        valueSet.addInsertValue(ScrumRoleFieldConsts.ACCESS_REPORT, scrumRole.getReadReport());
        valueSet.addInsertValue(ScrumRoleFieldConsts.ACCESS_RETROSPECTIVE, scrumRole.getAccessRetrospective());
        valueSet.addInsertValue(ScrumRoleFieldConsts.ACCESS_SPRINT_BACKLOG, scrumRole.getAccessSprintBacklog());
        valueSet.addInsertValue(ScrumRoleFieldConsts.ACCESS_SPRINT_PLAN, scrumRole.getAccessSprintPlan());
        valueSet.addInsertValue(ScrumRoleFieldConsts.ACCESS_UNPLANNED, scrumRole.getAccessUnplannedItem());
        valueSet.addInsertValue(ScrumRoleFieldConsts.ACCESS_TASKBOARD, scrumRole.getAccessTaskBoard());
        valueSet.addInsertValue(ScrumRoleFieldConsts.ACCESS_EDIT_PROJECT, scrumRole.getEditProject());
        valueSet.addInsertValue(ScrumRoleFieldConsts.UPDATE_TIME, System.currentTimeMillis());

        return executeUpdateSafe(valueSet.getPreparedUpdateQuery());
    }

    @Override
    public ProjectObject get(long id) {
        MySQLQuerySet valueSet = new MySQLQuerySet();
        valueSet.addTableName(ProjectFieldsConsts.TABLE_NAME);
        valueSet.addEqualCondition(ProjectFieldsConsts.ID, id);

        try {
            return executeQuery(valueSet.getPreparedSelectQuery(), result -> {
                if (result.next()) {
                    return convertProject(result);
                }
                return null;
            });
        } catch (DaoCheckException ex) {
            logger.error("Failed to get project data by id. ex: {}", ex.getMessage(), ex);
        }
        return null;
    }

    public ProjectObject get(String name) {
        MySQLQuerySet valueSet = new MySQLQuerySet();
        valueSet.addTableName(ProjectFieldsConsts.TABLE_NAME);
        valueSet.addTextFieldEqualCondition(ProjectFieldsConsts.NAME, name);

        try {
            return executeQuery(valueSet.getPreparedSelectQuery(), result -> {
                if (result.next()) {
                    return convertProject(result);
                }
                return null;
            });
        } catch (DaoCheckException ex) {
            logger.error("Failed to get project data by name. ex: {}", ex.getMessage(), ex);
        }
        return null;
    }

    public List<ProjectObject> getAllProjects() {
        MySQLQuerySet valueSet = new MySQLQuerySet();
        valueSet.addTableName(ProjectFieldsConsts.TABLE_NAME);

        try {
            return executeQuery(valueSet.getPreparedSelectQuery(), result -> {
                List<ProjectObject> projects = new ArrayList<>();
                while (result.next()) {
                    ProjectObject project = convertProject(result);
                    if (!"system".equalsIgnoreCase(project.getName())) {
                        projects.add(project);
                    }
                }
                return projects;
            });
        } catch (DaoCheckException ex) {
            logger.error("Failed to get all projects data. ex: {}", ex.getMessage(), ex);
        }
        return new ArrayList<>();
    }

    @Override
    public boolean update(ProjectObject project) {
        long updateTime = System.currentTimeMillis();

        MySQLQuerySet valueSet = new MySQLQuerySet();
        valueSet.addTableName(ProjectFieldsConsts.TABLE_NAME);
        valueSet.addInsertValue(ProjectFieldsConsts.COMMENT, project.getComment());
        valueSet.addInsertValue(ProjectFieldsConsts.PRODUCT_OWNER, project.getManager() != null ? project.getManager() : "");
        valueSet.addInsertValue(ProjectFieldsConsts.ATTATCH_MAX_SIZE, project.getAttachFileSize());
        valueSet.addInsertValue(ProjectFieldsConsts.UPDATE_TIME, updateTime);
        valueSet.addEqualCondition(ProjectFieldsConsts.ID, project.getId());

        return executeUpdateSafe(valueSet.getPreparedUpdateQuery());
    }

    @Override
    @Transactional
    public boolean delete(long id) {
        try {
            executePreparedUpdate(
                    "DELETE FROM `" + ScrumRoleFieldConsts.TABLE_NAME + "` WHERE `" + ScrumRoleFieldConsts.PROJECT_ID + "` = ?",
                    ps -> ps.setLong(1, id));
            executePreparedUpdate(
                    "DELETE FROM `" + ProjectRoleFieldConsts.TABLE_NAME + "` WHERE `" + ProjectRoleFieldConsts.PROJECT_ID + "` = ?",
                    ps -> ps.setLong(1, id));
            executePreparedUpdate(
                    "DELETE FROM `" + SequenceFieldConsts.TABLE_NAME + "` WHERE `" + SequenceFieldConsts.PROJECT_ID + "` = ?",
                    ps -> ps.setLong(1, id));
            return executePreparedUpdate(
                    "DELETE FROM `" + ProjectFieldsConsts.TABLE_NAME + "` WHERE `" + ProjectFieldsConsts.ID + "` = ?",
                    ps -> ps.setLong(1, id));
        } catch (DaoCheckException ex) {
            logger.error("Failed to delete project id={}. ex: {}", id, ex.getMessage(), ex);
            TransactionAspectSupport.currentTransactionStatus().setRollbackOnly();
            return false;
        }
    }

    public ProjectObject convertProject(ResultSet result) throws SQLException {
        ProjectObject project = new ProjectObject();
        project.setId(result.getLong(ProjectFieldsConsts.ID))
                .setName(result.getString(ProjectFieldsConsts.NAME))
                .setComment(result.getString(ProjectFieldsConsts.COMMENT))
                .setManager(result.getString(ProjectFieldsConsts.PRODUCT_OWNER))
                .setAttachFileSize(result.getLong(ProjectFieldsConsts.ATTATCH_MAX_SIZE))
                .setCreateTime(result.getLong(ProjectFieldsConsts.CREATE_TIME))
                .setUpdateTime(result.getLong(ProjectFieldsConsts.UPDATE_TIME));
        return project;
    }
}
