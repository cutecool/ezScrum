package ntut.csie.ezScrum.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import ntut.csie.ezScrum.dao.consts.ProjectFieldsConsts;
import ntut.csie.ezScrum.dao.consts.ProjectRoleFieldConsts;
import ntut.csie.ezScrum.dao.consts.ScrumRoleFieldConsts;
import ntut.csie.ezScrum.dao.consts.SequenceFieldConsts;
import ntut.csie.ezScrum.dao.enums.RoleEnum;
import ntut.csie.ezScrum.dao.exception.DaoCheckException;
import ntut.csie.ezScrum.dao.vo.ProjectObject;
import ntut.csie.ezScrum.issue.sql.service.core.IQueryValueSet;
import ntut.csie.ezScrum.issue.sql.service.core.PreparedQuery;
import ntut.csie.ezScrum.issue.sql.service.internal.MySQLQuerySet;
import ntut.csie.ezScrum.pic.core.ScrumRole;

public class ProjectDao extends AbstractDao<ProjectObject, ProjectObject> {

	private static Logger logger = LoggerFactory.getLogger(ProjectDao.class);
	private static volatile ProjectDao sInstance = null;

	public static ProjectDao getInstance() {
		if (sInstance == null) {
			synchronized (ProjectDao.class) {
				if (sInstance == null) {
					sInstance = new ProjectDao();
				}
			}
		}
		return sInstance;
	}

	@Override
	public long create(ProjectObject project) throws DaoCheckException {
		try (Connection conn = getConnection()) {
			boolean originalAutoCommit = conn.getAutoCommit();
			conn.setAutoCommit(false);
			try {
				long pid = createProjectData(conn, project);
				if (pid <= 0) {
					conn.rollback();
					throw new DaoCheckException("Failed to create project record for name=" + project.getName());
				}
				createDefaultRole(conn, pid);
				createSequenceData(conn, pid);
				conn.commit();
				return pid;
			} catch (SQLException ex) {
				try {
					conn.rollback();
				} catch (SQLException rollbackEx) {
					ex.addSuppressed(rollbackEx);
				}
				throw new DaoCheckException(ex);
			} finally {
				try {
					conn.setAutoCommit(originalAutoCommit);
				} catch (SQLException ignored) {
				}
			}
		} catch (SQLException ex) {
			throw new DaoCheckException(ex);
		}
	}
	
	private long createProjectData(Connection conn, ProjectObject project) throws SQLException {
		long createTime = System.currentTimeMillis();

		IQueryValueSet valueSet = new MySQLQuerySet();
		valueSet.addTableName(ProjectFieldsConsts.TABLE_NAME);
		valueSet.addInsertValue(ProjectFieldsConsts.NAME, project.getName());
		valueSet.addInsertValue(ProjectFieldsConsts.COMMENT, project.getComment());
		valueSet.addInsertValue(ProjectFieldsConsts.PRODUCT_OWNER, project.getManager() != null ? project.getManager() : "");
		valueSet.addInsertValue(ProjectFieldsConsts.ATTATCH_MAX_SIZE, project.getAttachFileSize());
		valueSet.addInsertValue(ProjectFieldsConsts.CREATE_TIME, createTime);
		valueSet.addInsertValue(ProjectFieldsConsts.UPDATE_TIME, createTime);
		
		PreparedQuery query = valueSet.getPreparedInsertQuery();
		try (PreparedStatement ps = conn.prepareStatement(query.getSql(), Statement.RETURN_GENERATED_KEYS)) {
			query.bind(ps);
			ps.executeUpdate();
			try (ResultSet keys = ps.getGeneratedKeys()) {
				if (keys.next()) {
					return keys.getLong(1);
				}
			}
		}
		return 0L;
	}
	
	private void createDefaultRole(Connection conn, long pid) throws SQLException {
		long createTime = System.currentTimeMillis();
		for (RoleEnum role : RoleEnum.values()) {
			ScrumRole scrumRole = new ScrumRole(role);
			IQueryValueSet valueSet = new MySQLQuerySet();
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

			PreparedQuery query = valueSet.getPreparedInsertQuery();
			try (PreparedStatement ps = conn.prepareStatement(query.getSql())) {
				query.bind(ps);
				ps.executeUpdate();
			}
		}
	}
	
	private void createSequenceData(Connection conn, long pid) throws SQLException {
		IQueryValueSet valueSet = new MySQLQuerySet();
		valueSet.addTableName(SequenceFieldConsts.TABLE_NAME);
		valueSet.addInsertValue(SequenceFieldConsts.PROJECT_ID, pid);
		valueSet.addInsertValue(SequenceFieldConsts.RELEASE_ID, 0L);
		valueSet.addInsertValue(SequenceFieldConsts.SPRINT_ID, 0L);
		valueSet.addInsertValue(SequenceFieldConsts.ISSUE_ID, 0L);
		valueSet.addInsertValue(SequenceFieldConsts.TAG_ID, 0L);
		valueSet.addInsertValue(SequenceFieldConsts.INCREMENT, 1L);

		PreparedQuery query = valueSet.getPreparedInsertQuery();
		try (PreparedStatement ps = conn.prepareStatement(query.getSql())) {
			query.bind(ps);
			ps.executeUpdate();
		}
	}

	public long createScrumRole(long projectId, RoleEnum role, ScrumRole scrumRole) {
		long createTime = System.currentTimeMillis();
		
		IQueryValueSet valueSet = new MySQLQuerySet();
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
		IQueryValueSet valueSet = new MySQLQuerySet();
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
		IQueryValueSet valueSet = new MySQLQuerySet();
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
		IQueryValueSet valueSet = new MySQLQuerySet();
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
		IQueryValueSet valueSet = new MySQLQuerySet();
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
		
		IQueryValueSet valueSet = new MySQLQuerySet();
		valueSet.addTableName(ProjectFieldsConsts.TABLE_NAME);
		valueSet.addInsertValue(ProjectFieldsConsts.COMMENT, project.getComment());
		valueSet.addInsertValue(ProjectFieldsConsts.PRODUCT_OWNER, project.getManager() != null ? project.getManager() : "");
		valueSet.addInsertValue(ProjectFieldsConsts.ATTATCH_MAX_SIZE, project.getAttachFileSize());
		valueSet.addInsertValue(ProjectFieldsConsts.UPDATE_TIME, updateTime);
		valueSet.addEqualCondition(ProjectFieldsConsts.ID, project.getId());

		return executeUpdateSafe(valueSet.getPreparedUpdateQuery());
	}

	@Override
	public boolean delete(long id) {
		try (Connection conn = getConnection()) {
			boolean originalAutoCommit = conn.getAutoCommit();
			conn.setAutoCommit(false);
			try {
				try (PreparedStatement ps = conn.prepareStatement(
						"DELETE FROM `" + ScrumRoleFieldConsts.TABLE_NAME + "` WHERE `" + ScrumRoleFieldConsts.PROJECT_ID + "` = ?")) {
					ps.setLong(1, id);
					ps.executeUpdate();
				}
				try (PreparedStatement ps = conn.prepareStatement(
						"DELETE FROM `" + ProjectRoleFieldConsts.TABLE_NAME + "` WHERE `" + ProjectRoleFieldConsts.PROJECT_ID + "` = ?")) {
					ps.setLong(1, id);
					ps.executeUpdate();
				}
				try (PreparedStatement ps = conn.prepareStatement(
						"DELETE FROM `" + SequenceFieldConsts.TABLE_NAME + "` WHERE `" + SequenceFieldConsts.PROJECT_ID + "` = ?")) {
					ps.setLong(1, id);
					ps.executeUpdate();
				}
				int deleted;
				try (PreparedStatement ps = conn.prepareStatement(
						"DELETE FROM `" + ProjectFieldsConsts.TABLE_NAME + "` WHERE `" + ProjectFieldsConsts.ID + "` = ?")) {
					ps.setLong(1, id);
					deleted = ps.executeUpdate();
				}
				conn.commit();
				return deleted > 0;
			} catch (SQLException ex) {
				try {
					conn.rollback();
				} catch (SQLException rollbackEx) {
					ex.addSuppressed(rollbackEx);
				}
				throw ex;
			} finally {
				try {
					conn.setAutoCommit(originalAutoCommit);
				} catch (SQLException ignored) {
				}
			}
		} catch (SQLException ex) {
			logger.error("Failed to delete project id={}. ex: {}", id, ex.getMessage(), ex);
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
