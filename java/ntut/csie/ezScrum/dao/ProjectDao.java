package ntut.csie.ezScrum.dao;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import ntut.csie.ezScrum.issue.sql.service.core.IQueryValueSet;
import ntut.csie.ezScrum.issue.sql.service.internal.MySQLQuerySet;
import ntut.csie.ezScrum.pic.core.ScrumRole;
import ntut.csie.ezScrum.web.dataObject.ProjectObject;
import ntut.csie.ezScrum.web.databaseEnum.ProjectFieldsConsts;
import ntut.csie.ezScrum.web.databaseEnum.RoleEnum;
import ntut.csie.ezScrum.web.databaseEnum.ScrumRoleFieldConsts;
import ntut.csie.ezScrum.web.databaseEnum.SequenceFieldConsts;

public class ProjectDao extends AbstractDAO<ProjectObject, ProjectObject> {

	private static Logger logger = LoggerFactory.getLogger(ProjectDao.class);
	private static ProjectDao sInstance = null;

	public static ProjectDao getInstance() {
		if (sInstance == null) {
			sInstance = new ProjectDao();
		}
		return sInstance;
	}

	@Override
	public long create(ProjectObject project) {
		long pid = createProjectData(project);
		createDefaultRole(pid);
		createSequenceData(pid);
		return pid;
	}
	
	private long createProjectData(ProjectObject project) {
		long createTime = System.currentTimeMillis();

		IQueryValueSet valueSet = new MySQLQuerySet();
		valueSet.addTableName(ProjectFieldsConsts.TABLE_NAME);
		valueSet.addInsertValue(ProjectFieldsConsts.NAME, project.getName());
		valueSet.addInsertValue(ProjectFieldsConsts.COMMENT, project.getComment());
		valueSet.addInsertValue(ProjectFieldsConsts.PRODUCT_OWNER, project.getManager());
		valueSet.addInsertValue(ProjectFieldsConsts.ATTATCH_MAX_SIZE, project.getAttachFileSize());
		valueSet.addInsertValue(ProjectFieldsConsts.CREATE_TIME, createTime);
		valueSet.addInsertValue(ProjectFieldsConsts.UPDATE_TIME, createTime);
		
		String query = valueSet.getInsertQuery();
		return mControl.executeInsert(query);
	}
	
	private void createDefaultRole(long pid) {
		ScrumRole scrumRole;
		for (RoleEnum role : RoleEnum.values()) {
			scrumRole = new ScrumRole(role);
			createScrumRole(pid, role, scrumRole);
		}
	}
	
	private void createSequenceData(long pid) {
		IQueryValueSet valueSet = new MySQLQuerySet();
		valueSet.addTableName(SequenceFieldConsts.TABLE_NAME);
		valueSet.addInsertValue(SequenceFieldConsts.PROJECT_ID, pid);
		valueSet.addInsertValue(SequenceFieldConsts.RELEASE_ID, 0);
		valueSet.addInsertValue(SequenceFieldConsts.SPRINT_ID, 0);
		valueSet.addInsertValue(SequenceFieldConsts.ISSUE_ID, 0);
		valueSet.addInsertValue(SequenceFieldConsts.TAG_ID, 0);
		valueSet.addInsertValue(SequenceFieldConsts.INCREMENT, 1);
		String query = valueSet.getInsertQuery();
		mControl.executeInsert(query);
	}

	public long createScrumRole(long projectId, RoleEnum role, ScrumRole scrumRole) {
		long createTime = System.currentTimeMillis();
		IQueryValueSet valueSet = new MySQLQuerySet();
		valueSet.addTableName(ScrumRoleFieldConsts.TABLE_NAME);
		valueSet.addInsertValue(ScrumRoleFieldConsts.PROJECT_ID, projectId);
		valueSet.addInsertValue(ScrumRoleFieldConsts.ROLE, String.valueOf(role.ordinal()));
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
		String query = valueSet.getInsertQuery();
		return mControl.executeInsert(query);
	}

	public ScrumRole getScrumRole(long id, String projectName, RoleEnum role) {
		MySQLQuerySet valueSet = new MySQLQuerySet();
		valueSet.addTableName(ScrumRoleFieldConsts.TABLE_NAME);
		valueSet.addEqualCondition(ScrumRoleFieldConsts.PROJECT_ID, id);
		valueSet.addEqualCondition(ScrumRoleFieldConsts.ROLE, String.valueOf(role.ordinal()));
		String query = valueSet.getSelectQuery();
		try (ResultSet result = mControl.executeQuery(query)) {
			if (result.first()) {
				ScrumRole scrumRole = new ScrumRole();
				scrumRole.setProjectName(projectName);
				scrumRole.setRoleName(role.name());
				scrumRole.setisGuest(RoleEnum.Guest == RoleEnum.valueOf(role.name()));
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
		} catch (SQLException ex) {
			logger.error("Failed to get scrum role data. ex: {}", ex.getMessage(), ex);
		}
		return null;
	}

	public boolean updateScrumRole(long projectId, RoleEnum role, ScrumRole scrumRole) {
		IQueryValueSet valueSet = new MySQLQuerySet();
		valueSet.addTableName(ScrumRoleFieldConsts.TABLE_NAME);
		valueSet.addEqualCondition(ScrumRoleFieldConsts.PROJECT_ID, projectId);
		valueSet.addEqualCondition(ScrumRoleFieldConsts.ROLE, String.valueOf(role.ordinal()));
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
		String query = valueSet.getUpdateQuery();
		return mControl.executeUpdate(query);
	}

	@Override
	public ProjectObject get(long id) {
		IQueryValueSet valueSet = new MySQLQuerySet();
		valueSet.addTableName(ProjectFieldsConsts.TABLE_NAME);
		valueSet.addEqualCondition(ProjectFieldsConsts.ID, id);
		String query = valueSet.getSelectQuery();
		ProjectObject project = null;
		try (ResultSet result = mControl.executeQuery(query)) {
			if (result.next()) {
				project = convertProject(result);
			}
		} catch (SQLException ex) {
			logger.error("Failed to get project data by id. ex: {}", ex.getMessage(), ex);
		}
		return project;
	}
	
	public ProjectObject get(String name) {
		IQueryValueSet valueSet = new MySQLQuerySet();
		valueSet.addTableName(ProjectFieldsConsts.TABLE_NAME);
		valueSet.addTextFieldEqualCondition(ProjectFieldsConsts.NAME, name);
		String query = valueSet.getSelectQuery();

		ProjectObject project = null;
		try (ResultSet result = mControl.executeQuery(query);) {
			if (result.next()) {
				project = convertProject(result);
			}
		} catch (SQLException ex) {
			logger.error("Failed to get project data by name. ex: {}", ex.getMessage(), ex);
		}
		return project;
	}

	public List<ProjectObject> getAllProjects() {
		IQueryValueSet valueSet = new MySQLQuerySet();
		valueSet.addTableName(ProjectFieldsConsts.TABLE_NAME);
		String query = valueSet.getSelectQuery();
		List<ProjectObject> projects = new ArrayList<>();
		try (ResultSet result = mControl.executeQuery(query)) {
			while (result.next()) {
				projects.add(convertProject(result));
			}
		} catch (SQLException ex) {
			logger.error("Failed to get all projects data. ex: {}", ex.getMessage(), ex);
		}
		return projects;
	}
	
	@Override
	public boolean update(ProjectObject project) {
		long updateTime = System.currentTimeMillis();
		IQueryValueSet valueSet = new MySQLQuerySet();
		valueSet.addTableName(ProjectFieldsConsts.TABLE_NAME);
		valueSet.addInsertValue(ProjectFieldsConsts.COMMENT, project.getComment());
		valueSet.addInsertValue(ProjectFieldsConsts.PRODUCT_OWNER, project.getManager());
		valueSet.addInsertValue(ProjectFieldsConsts.ATTATCH_MAX_SIZE, project.getAttachFileSize());
		valueSet.addInsertValue(ProjectFieldsConsts.UPDATE_TIME, updateTime);
		valueSet.addEqualCondition(ProjectFieldsConsts.ID, project.getId());
		String query = valueSet.getUpdateQuery();

		return mControl.executeUpdate(query);
	}

	@Override
	public boolean delete(long id) {
		IQueryValueSet valueSet = new MySQLQuerySet();
		valueSet.addTableName(ProjectFieldsConsts.TABLE_NAME);
		valueSet.addEqualCondition(ProjectFieldsConsts.ID, id);
		String query = valueSet.getDeleteQuery();
		return mControl.executeUpdate(query);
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
