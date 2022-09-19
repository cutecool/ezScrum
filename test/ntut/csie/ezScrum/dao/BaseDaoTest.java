package ntut.csie.ezScrum.dao;

import java.math.BigInteger;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import org.junit.AfterClass;
import org.junit.BeforeClass;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import ntut.csie.ezScrum.dao.consts.AccountFieldsConsts;
import ntut.csie.ezScrum.dao.consts.AttachFileConsts;
import ntut.csie.ezScrum.dao.consts.HistoryFieldConsts;
import ntut.csie.ezScrum.dao.consts.ProjectFieldsConsts;
import ntut.csie.ezScrum.dao.consts.ProjectRoleFieldConsts;
import ntut.csie.ezScrum.dao.consts.ReleaseFieldConsts;
import ntut.csie.ezScrum.dao.consts.RetrospectiveFieldConsts;
import ntut.csie.ezScrum.dao.consts.ScrumRoleFieldConsts;
import ntut.csie.ezScrum.dao.consts.SequenceFieldConsts;
import ntut.csie.ezScrum.dao.consts.SprintFieldConsts;
import ntut.csie.ezScrum.dao.consts.StoryFieldConsts;
import ntut.csie.ezScrum.dao.consts.SystemFieldConsts;
import ntut.csie.ezScrum.dao.consts.TagFieldConsts;
import ntut.csie.ezScrum.dao.consts.TaskFieldConsts;
import ntut.csie.ezScrum.dao.consts.TokenFieldConsts;
import ntut.csie.ezScrum.dao.consts.UnplannedFieldConsts;
import ntut.csie.ezScrum.dao.enums.HistoryType;
import ntut.csie.ezScrum.dao.enums.IssueType;
import ntut.csie.ezScrum.dao.enums.RoleEnum;
import ntut.csie.ezScrum.dao.enums.TaskStatus;
import ntut.csie.ezScrum.dao.enums.UnplannedStatus;
import ntut.csie.ezScrum.dao.vo.AccountObject;
import ntut.csie.ezScrum.dao.vo.AttachFileObject;
import ntut.csie.ezScrum.dao.vo.HistoryObject;
import ntut.csie.ezScrum.dao.vo.ProjectObject;
import ntut.csie.ezScrum.dao.vo.ProjectRole;
import ntut.csie.ezScrum.dao.vo.ReleaseObject;
import ntut.csie.ezScrum.dao.vo.RetrospectiveObject;
import ntut.csie.ezScrum.dao.vo.SequenceObject;
import ntut.csie.ezScrum.dao.vo.SprintObject;
import ntut.csie.ezScrum.dao.vo.StoryObject;
import ntut.csie.ezScrum.dao.vo.SystemRole;
import ntut.csie.ezScrum.dao.vo.TagObject;
import ntut.csie.ezScrum.dao.vo.TaskObject;
import ntut.csie.ezScrum.dao.vo.TokenObject;
import ntut.csie.ezScrum.dao.vo.UnplannedObject;
import ntut.csie.ezScrum.issue.sql.service.core.Configuration;
import ntut.csie.ezScrum.issue.sql.service.core.IQueryValueSet;
import ntut.csie.ezScrum.issue.sql.service.internal.MySQLQuerySet;
import ntut.csie.ezScrum.pic.core.ScrumRole;
import ntut.csie.ezScrum.test.CreateData.InitialSQL;
import ntut.csie.ezScrum.util.DateUtil;

public class BaseDaoTest {
	
	private static Logger logger = LoggerFactory.getLogger(BaseDaoTest.class);

	protected static Configuration mConfig;
	protected static InitialSQL initialSql;
	
	@BeforeClass
	public static void beforeClass() {
		mConfig = new Configuration();
		mConfig.setTestMode(true);
		mConfig.setDBName("unit_test");
		mConfig.save();
		
		initialSql = new InitialSQL(mConfig);
		initialSql.exe();
	}
	
	@AfterClass
	public static void afterClass() {
		if (mConfig != null) {
			mConfig.setTestMode(false);
			mConfig.setDBName("test");
			mConfig.save();
		}
	}
	
	protected AccountObject getAccountById(long id) {
		IQueryValueSet valueSet = new MySQLQuerySet();
		valueSet.addTableName(AccountFieldsConsts.TABLE_NAME);
		valueSet.addEqualCondition(AccountFieldsConsts.ID, id);
		String query = valueSet.getSelectQuery();
		
		AccountObject account = new AccountObject();
		try (ResultSet result = initialSql.doSqlQuery(query)) {
			while (result.next()) {
				account.setId(result.getLong(AccountFieldsConsts.ID))
						.setUsername(result.getString(AccountFieldsConsts.ACCOUNT))
						.setNickName(result.getString(AccountFieldsConsts.NICK_NAME))
						.setEmail(result.getString(AccountFieldsConsts.EMAIL))
						.setPassword(result.getString(AccountFieldsConsts.PASSWORD))
						.setEnable(result.getBoolean(AccountFieldsConsts.ENABLE))
						.setCreateTime(result.getLong(AccountFieldsConsts.CREATE_TIME))
						.setUpdateTime(result.getLong(AccountFieldsConsts.UPDATE_TIME));
			}
		} catch (SQLException ex) {
			logger.error("Failed to get account data. ex: {}", ex.getMessage(), ex);
		}
		
		return account;
	}
	
	protected ProjectObject getProjectByName(String name) {
		List<ProjectObject> projects = new ArrayList<>();
		IQueryValueSet valueSet = new MySQLQuerySet();
		valueSet.addTableName(ProjectFieldsConsts.TABLE_NAME);
		String query = valueSet.getSelectQuery();
		try (ResultSet result = initialSql.doSqlQuery(query)) {
			while (result.next()) {
				projects.add(convertProject(result));
			}
		} catch (SQLException ex) {
			logger.error("Failed to get project data. ex: {}", ex.getMessage(), ex);
		}
		
		Optional<ProjectObject> projectOpt = 
				projects.stream()
						.filter(p -> p.getName().equals(name))
						.findAny();
		
		return projectOpt.orElse(null);
	}
	
	private ProjectObject convertProject(ResultSet result) throws SQLException {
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
	
	protected ProjectRole getProjectRoleById(long roleId) {
		IQueryValueSet valueSet = new MySQLQuerySet();
		valueSet.addTableName(ProjectRoleFieldConsts.TABLE_NAME);
		valueSet.addEqualCondition(ProjectRoleFieldConsts.ID, roleId);
		String query = valueSet.getSelectQuery();
		
		ProjectRole projectRole = new ProjectRole();
		try (ResultSet result = initialSql.doSqlQuery(query)) {
			while (result.next()) {
				projectRole.setId(result.getLong(ProjectRoleFieldConsts.ID));
				projectRole.setProjectId(result.getLong(ProjectRoleFieldConsts.PROJECT_ID));
				projectRole.setAccountId(result.getLong(ProjectRoleFieldConsts.ACCOUNT_ID));
				int role = result.getInt(ProjectRoleFieldConsts.ROLE);
				projectRole.setRole(RoleEnum.getRoleByIndex(role));
				projectRole.setCreateTime(result.getLong(ProjectRoleFieldConsts.CREATE_TIME));
				projectRole.setUpdateTime(result.getLong(ProjectRoleFieldConsts.UPDATE_TIME));
			}
		} catch (SQLException ex) {
			logger.error("Failed to get project role data. ex: {}", ex.getMessage(), ex);
		}
		
		return projectRole;
	}
	
	protected SystemRole getSystemRoleById(long id) {
		IQueryValueSet valueSet = new MySQLQuerySet();
		valueSet.addTableName(SystemFieldConsts.TABLE_NAME);
		valueSet.addEqualCondition(SystemFieldConsts.ID, id);
		String query = valueSet.getSelectQuery();
		
		SystemRole role = new SystemRole();
		try (ResultSet result = initialSql.doSqlQuery(query)) {
			while (result.next()) {
				role.setId(result.getLong(SystemFieldConsts.ID));
				role.setAccountId(result.getLong(SystemFieldConsts.ACCOUNT_ID));
				role.setRole(result.getString(SystemFieldConsts.ROLE));
			}
		} catch (SQLException ex) {
			logger.error("Failed to get system role data. ex: {}", ex.getMessage(), ex);
		}
		
		return role;
	}
	
	protected List<ScrumRole> getScrumRoleByPid(long pid, String projectName) {
		List<ScrumRole> scrumRoles = new ArrayList<>();
		IQueryValueSet valueSet = new MySQLQuerySet();
		valueSet.addTableName(ScrumRoleFieldConsts.TABLE_NAME);
		valueSet.addEqualCondition(ScrumRoleFieldConsts.PROJECT_ID, pid);
		String query = valueSet.getSelectQuery();
		try (ResultSet result = initialSql.doSqlQuery(query)) {
			for (RoleEnum role : RoleEnum.values()) {
				if (result.next()) {
					scrumRoles.add(convertScrumRole(projectName, role.name(), result));
				}
			}
		} catch (SQLException ex) {
			logger.error("Failed to get scrum role data. ex: {}", ex.getMessage(), ex);
		}
		
		return scrumRoles;
	}
	
	private ScrumRole convertScrumRole(String projectName, String role, ResultSet result) throws SQLException {
		ScrumRole scrumRole = new ScrumRole();
		scrumRole.setProjectName(projectName);
		scrumRole.setRoleName(role);
		scrumRole.setisGuest(RoleEnum.Guest == RoleEnum.valueOf(role));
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
	
	protected SequenceObject getSequenceByPid(long pid) {
		List<SequenceObject> sequences = new ArrayList<>();
		IQueryValueSet valueSet = new MySQLQuerySet();
		valueSet.addTableName(SequenceFieldConsts.TABLE_NAME);
		valueSet.addEqualCondition(SequenceFieldConsts.PROJECT_ID, pid);
		String query = valueSet.getSelectQuery();
		try (ResultSet result = initialSql.doSqlQuery(query)) {
			while (result.next()) {
				sequences.add(convertSequence(result));
			}
		} catch (SQLException ex) {
			logger.error("Failed to get sequence data. ex: {}", ex.getMessage(), ex);
		}
		
		return sequences.get(0);
	}
	
	private SequenceObject convertSequence(ResultSet result) throws SQLException {
		SequenceObject sequence = new SequenceObject();
		sequence.setProjectId(result.getLong(SequenceFieldConsts.PROJECT_ID));
		sequence.setReleaseIndex(result.getLong(SequenceFieldConsts.RELEASE_ID));
		sequence.setSprintIndex(result.getLong(SequenceFieldConsts.SPRINT_ID));
		sequence.setIssueIndex(result.getLong(SequenceFieldConsts.ISSUE_ID));
		sequence.setTagIndex(result.getLong(SequenceFieldConsts.TAG_ID));
		sequence.setIncrement(result.getLong(SequenceFieldConsts.INCREMENT));
		return sequence;
	}
	
	protected ReleaseObject getReleaseById(long id) {
		IQueryValueSet valueSet = new MySQLQuerySet();
		valueSet.addTableName(ReleaseFieldConsts.TABLE_NAME);
		valueSet.addEqualCondition(ReleaseFieldConsts.ID, id);

		String query = valueSet.getSelectQuery();
		ReleaseObject releaseFromDB = null;
		try (ResultSet result = initialSql.doSqlQuery(query)) {
			if (result.next()) {
				releaseFromDB = convert(result);
			}
		} catch (SQLException ex) {
			logger.error("Failed to get release data. ex: {}", ex.getMessage(), ex);
		}
		
		return releaseFromDB;
	}
	
	private ReleaseObject convert(ResultSet result) throws SQLException {
		ReleaseObject release = new ReleaseObject();
		release.setId(result.getLong(ReleaseFieldConsts.ID))
				.setReleaseId(result.getLong(ReleaseFieldConsts.RELEASE_ID))
				.setProjectId(result.getLong(ReleaseFieldConsts.PROJECT_ID))
				.setName(result.getString(ReleaseFieldConsts.NAME))
				.setDescription(result.getString(ReleaseFieldConsts.DESCRIPTION))
				.setStartDate(DateUtil.dateToString(result.getDate(ReleaseFieldConsts.START_DATE)))
				.setDueDate(DateUtil.dateToString(result.getDate(ReleaseFieldConsts.END_DATE)))
				.setCreateTime(result.getLong(ReleaseFieldConsts.CREATE_TIME))
				.setUpdateTime(result.getLong(ReleaseFieldConsts.UPDATE_TIME));
		return release;
	}
	
	protected SprintObject getSprintById(long id) {
		IQueryValueSet valueSet = new MySQLQuerySet();
		valueSet.addTableName(SprintFieldConsts.TABLE_NAME);
		valueSet.addEqualCondition(SprintFieldConsts.ID, id);

		String query = valueSet.getSelectQuery();
		SprintObject sprintFromDB = null;
		try (ResultSet result = initialSql.doSqlQuery(query)) {
			if (result.next()) {
				sprintFromDB = new SprintObject();
				sprintFromDB.setId(result.getLong(SprintFieldConsts.ID))
							.setProjectId(result.getLong(SprintFieldConsts.PROJECT_ID))
							.setSprintId(result.getLong(SprintFieldConsts.SPRINT_ID))
							.setGoal(result.getString(SprintFieldConsts.GOAL))
					        .setInterval(result.getInt(SprintFieldConsts.INTERVAL))
					        .setMembers(result.getInt(SprintFieldConsts.MEMBERS))
					        .setAvailableHours(result.getInt(SprintFieldConsts.AVAILABLE_HOURS))
					        .setFocusFactor(result.getInt(SprintFieldConsts.FOCUS_FACTOR))
					        .setStartDate(DateUtil.convertDBDateToJavaDate(result.getDate(SprintFieldConsts.START_DATE)))
					        .setEndDate(DateUtil.convertDBDateToJavaDate(result.getDate(SprintFieldConsts.END_DATE)))
					        .setDemoDate(DateUtil.convertDBDateToJavaDate(result.getDate(SprintFieldConsts.DEMO_DATE)))
					        .setDemoPlace(result.getString(SprintFieldConsts.DEMO_PLACE))
					        .setDailyInfo(result.getString(SprintFieldConsts.DAILY_INFO))
					        .setCreateTime(result.getLong(SprintFieldConsts.CREATE_TIME))
					        .setUpdateTime(result.getLong(SprintFieldConsts.UPDATE_TIME));
			}
		} catch (SQLException ex) {
			logger.error("Failed to get sprint data. ex: {}", ex.getMessage(), ex);
		}
		
		return sprintFromDB;
	}
	
	protected StoryObject getStoryById(long id) {
		IQueryValueSet valueSet = new MySQLQuerySet();
		valueSet.addTableName(StoryFieldConsts.TABLE_NAME);
		valueSet.addEqualCondition(StoryFieldConsts.ID, id);
		
		String query = valueSet.getSelectQuery();
		StoryObject storyFromDB = null;
		try (ResultSet result = initialSql.doSqlQuery(query)) {
			if (result.next()) {
				storyFromDB = new StoryObject();
				storyFromDB.setId(result.getLong(StoryFieldConsts.ID))
						.setStoryId(result.getLong(StoryFieldConsts.STORY_ID))
						.setProjectId(result.getLong(StoryFieldConsts.PROJECT_ID))
						.setName(result.getString(StoryFieldConsts.NAME))
				        .setStatus(result.getInt(StoryFieldConsts.STATUS))
				        .setEstimate(result.getInt(StoryFieldConsts.ESTIMATION))
				        .setImportance(result.getInt(StoryFieldConsts.IMPORTANCE))
				        .setValue(result.getInt(StoryFieldConsts.VALUE))
				        .setNotes(result.getString(StoryFieldConsts.NOTES))
				        .setHowToDemo(result.getString(StoryFieldConsts.HOW_TO_DEMO))
				        .setSprintId(result.getLong(StoryFieldConsts.SPRINT_ID))
				        .setCreateTime(result.getLong(StoryFieldConsts.CREATE_TIME))
				        .setUpdateTime(result.getLong(StoryFieldConsts.UPDATE_TIME));
			}
		} catch (SQLException ex) {
			logger.error("Failed to get story data. ex: {}", ex.getMessage(), ex);
		}
		
		return storyFromDB;
	}
	
	protected TaskObject getTaskById(long id) {
		IQueryValueSet valueSet = new MySQLQuerySet();
		valueSet.addTableName(TaskFieldConsts.TABLE_NAME);
		valueSet.addEqualCondition(TaskFieldConsts.ID, id);
		
		String query = valueSet.getSelectQuery();
		TaskObject taskFromDB = null;
		try (ResultSet result = initialSql.doSqlQuery(query)) {
			if (result.next()) {
				taskFromDB = new TaskObject();
				taskFromDB.setId(result.getLong(TaskFieldConsts.ID))
						.setTaskId(result.getLong(TaskFieldConsts.TASK_ID))
						.setProjectId(result.getLong(TaskFieldConsts.PROJECT_ID))
						.setName(result.getString(TaskFieldConsts.NAME))
						.setHandlerId(result.getLong(TaskFieldConsts.HANDLER))
						.setEstimate(result.getInt(TaskFieldConsts.ESTIMATION))
						.setRemains(result.getInt(TaskFieldConsts.REMAIN))
						.setActual(result.getInt(TaskFieldConsts.ACTUAL))
						.setStatus(TaskStatus.getStatusByName(result.getString(TaskFieldConsts.STATUS)))
						.setNotes(result.getString(TaskFieldConsts.NOTES))
						.setStoryId(toLong((BigInteger)result.getObject(TaskFieldConsts.STORY_ID)))
						.setCreateTime(result.getLong(TaskFieldConsts.CREATE_TIME))
						.setUpdateTime(result.getLong(TaskFieldConsts.UPDATE_TIME));
			}
		} catch (SQLException ex) {
			logger.error("Failed to get task data. ex: {}", ex.getMessage(), ex);
		}
		return taskFromDB;
	}
	
	protected AttachFileObject getAttachFileById(long id) {
		IQueryValueSet valueSet = new MySQLQuerySet();
		valueSet.addTableName(AttachFileConsts.TABLE_NAME);
		valueSet.addEqualCondition(AttachFileConsts.ID, id);
		
		String query = valueSet.getSelectQuery();
		AttachFileObject attachFileFromDB = null;
		try (ResultSet result = initialSql.doSqlQuery(query)) {
			if (result.next()) {
				attachFileFromDB = new AttachFileObject();
				
				IssueType issueType = IssueType.getTypeByIndex(result.getInt(AttachFileConsts.ISSUE_TYPE));
				attachFileFromDB.setId(result.getLong(AttachFileConsts.ID))
						.setProjectId(result.getLong(AttachFileConsts.PROJECT_ID))
						.setIssueId(result.getLong(AttachFileConsts.ISSUE_ID))
						.setIssueType(issueType)
						.setFileName(result.getString(AttachFileConsts.FILE_NAME))
						.setDiskFile(result.getString(AttachFileConsts.DISK_FILE))
						.setFileSize(result.getLong(AttachFileConsts.FILE_SIZE))
						.setContentType(result.getString(AttachFileConsts.CONTENT_TYPE))
						.setCreateTime(result.getLong(AttachFileConsts.CREATE_TIME));
			}
		} catch (SQLException ex) {
			logger.error("Failed to get attach file data. ex: {}", ex.getMessage(), ex);
		}
		return attachFileFromDB;
	}
	
	protected RetrospectiveObject getRetrospectiveById(long id) {
		IQueryValueSet valueSet = new MySQLQuerySet();
		valueSet.addTableName(RetrospectiveFieldConsts.TABLE_NAME);
		valueSet.addEqualCondition(RetrospectiveFieldConsts.ID, id);
		
		String query = valueSet.getSelectQuery();
		RetrospectiveObject retrospectiveFromDB = null;
		try (ResultSet result = initialSql.doSqlQuery(query)) {
			if (result.next()) {
				retrospectiveFromDB = new RetrospectiveObject();
				retrospectiveFromDB.setId(result.getLong(RetrospectiveFieldConsts.ID))
								 .setRetrospectiveId(result.getLong(RetrospectiveFieldConsts.RETROSPECTIVE_ID))
								 .setProjectId(result.getLong(RetrospectiveFieldConsts.PROJECT_ID))
								 .setName(result.getString(RetrospectiveFieldConsts.NAME))
							     .setDescription(result.getString(RetrospectiveFieldConsts.DESCRIPTION))
							     .setType(result.getString(RetrospectiveFieldConsts.TYPE))
							     .setStatus(result.getString(RetrospectiveFieldConsts.STATUS))
							     .setSprintId(result.getLong(RetrospectiveFieldConsts.SPRINT_ID))
							     .setProjectId(result.getLong(RetrospectiveFieldConsts.PROJECT_ID))
							     .setCreateTime(result.getLong(RetrospectiveFieldConsts.CREATE_TIME))
							     .setUpdateTime(result.getLong(RetrospectiveFieldConsts.UPDATE_TIME));
			}
		} catch (SQLException ex) {
			logger.error("Failed to get retrospective data. ex: {}", ex.getMessage(), ex);
		}
		return retrospectiveFromDB;
	}
	
	protected UnplannedObject getUnplannedById(long id) {
		IQueryValueSet valueSet = new MySQLQuerySet();
		valueSet.addTableName(UnplannedFieldConsts.TABLE_NAME);
		valueSet.addEqualCondition(UnplannedFieldConsts.ID, id);
		
		String query = valueSet.getSelectQuery();
		UnplannedObject unplannedFromDB = null;
		try (ResultSet result = initialSql.doSqlQuery(query)) {
			if (result.next()) {
				unplannedFromDB = new UnplannedObject();
				UnplannedStatus status = UnplannedStatus.getStatusByName(result.getString(UnplannedFieldConsts.STATUS));
				unplannedFromDB.setObjectId(result.getLong(UnplannedFieldConsts.ID))
								.setViewId(result.getLong(UnplannedFieldConsts.UNPLANNED_ID))
								.setProjectObjectId(result.getLong(UnplannedFieldConsts.PROJECT_ID))
								.setName(result.getString(UnplannedFieldConsts.NAME))
								.setHandlerId(result.getLong(UnplannedFieldConsts.HANDLER_ID))
								.setEstimation(result.getInt(UnplannedFieldConsts.ESTIMATION))
								.setActual(result.getInt(UnplannedFieldConsts.ACTUAL))
								.setStatus(status)
								.setNotes(result.getString(UnplannedFieldConsts.NOTES))
								.setSprintObjectId(result.getLong(UnplannedFieldConsts.SPRINT_ID))
								.setCreateTime(result.getLong(UnplannedFieldConsts.CREATE_TIME))
								.setUpdateTime(result.getLong(UnplannedFieldConsts.UPDATE_TIME));
			}
		} catch (SQLException ex) {
			logger.error("Failed to get unplanned data. ex: {}", ex.getMessage(), ex);
		}
		return unplannedFromDB;
	}
	
	protected TagObject getTagById(long id) {
		IQueryValueSet valueSet = new MySQLQuerySet();
		valueSet.addTableName(TagFieldConsts.TABLE_NAME);
		valueSet.addEqualCondition(TagFieldConsts.OBJECT_ID, id);
		
		String query = valueSet.getSelectQuery();
		TagObject tagFromDB = null;
		try (ResultSet result = initialSql.doSqlQuery(query)) {
			if (result.next()) {
				tagFromDB = new TagObject();
				tagFromDB.setObjectId(result.getLong(TagFieldConsts.OBJECT_ID))
						 .setViewId(result.getLong(TagFieldConsts.VIEW_ID))
						 .setProjectId(result.getLong(TagFieldConsts.PROJECT_ID))
						 .setName(result.getString(TagFieldConsts.NAME))
						 .setCreateTime(result.getLong(TagFieldConsts.CREATE_TIME))
						 .setUpdateTime(result.getLong(TagFieldConsts.UPDATE_TIME));
			}
		} catch (SQLException ex) {
			logger.error("Failed to get tag data. ex: {}", ex.getMessage(), ex);
		}
		return tagFromDB;
	}
	
	protected TokenObject getTokenById(long id) {
		IQueryValueSet valueSet = new MySQLQuerySet();
		valueSet.addTableName(TokenFieldConsts.TABLE_NAME);
		valueSet.addEqualCondition(TokenFieldConsts.OBJECT_ID, id);
		
		String query = valueSet.getSelectQuery();
		TokenObject tokenFromDB = null;
		try (ResultSet result = initialSql.doSqlQuery(query)) {
			if (result.next()) {
				tokenFromDB = new TokenObject();
				tokenFromDB.setObjectId(result.getLong(TokenFieldConsts.OBJECT_ID));
				tokenFromDB.setAccountObjectId(result.getLong(TokenFieldConsts.ACCOUNT_OBJECT_ID));
				tokenFromDB.setPublicToken(result.getString(TokenFieldConsts.PUBLIC_TOKEN));
				tokenFromDB.setPrivateToken(result.getString(TokenFieldConsts.PRIVATE_TOKEN));
				tokenFromDB.setPlatformType(result.getString(TokenFieldConsts.PLATFORM_TYPE));
				tokenFromDB.setCreateTime(result.getLong(TokenFieldConsts.CREATE_TIME));
				tokenFromDB.setUpdateTime(result.getLong(TokenFieldConsts.UPDATE_TIME));
			}
		} catch (SQLException ex) {
			logger.error("Failed to get token data. ex: {}", ex.getMessage(), ex);
		}
		return tokenFromDB;
	}
	
	protected HistoryObject getHistoryById(long id) {
		IQueryValueSet valueSet = new MySQLQuerySet();
		valueSet.addTableName(HistoryFieldConsts.TABLE_NAME);
		valueSet.addEqualCondition(HistoryFieldConsts.OBJECT_ID, id);
		
		String query = valueSet.getSelectQuery();
		HistoryObject historyFromDB = null;
		try (ResultSet result = initialSql.doSqlQuery(query)) {
			if (result.next()) {
				historyFromDB = new HistoryObject();
				historyFromDB.setObjectId(result.getLong(HistoryFieldConsts.OBJECT_ID))
						.setIssueObjectId(result.getLong(HistoryFieldConsts.ISSUE_OBJECT_ID))
						.setIssueType(IssueType.getTypeByIndex(result.getInt(HistoryFieldConsts.ISSUE_TYPE)))
						.setHistoryType(HistoryType.getTypeByIndex(result.getInt(HistoryFieldConsts.HISTORY_TYPE)))
						.setNewValue(result.getString(HistoryFieldConsts.NEW_VALUE))
						.setProjectObjectId(result.getLong(HistoryFieldConsts.PROJECT_OBJECT_ID))
						.setAccountObjectId(result.getLong(HistoryFieldConsts.ACCOUNT_OBJECT_ID))
						.setCreateTime(result.getLong(HistoryFieldConsts.CREATE_TIME));
			}
		} catch (SQLException ex) {
			logger.error("Failed to get history data. ex: {}", ex.getMessage(), ex);
		}
		return historyFromDB;
	}
	
	private static Long toLong(BigInteger value) {
		if (value == null)
			return null;
		return value.longValue();
	}
}
