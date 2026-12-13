package ntut.csie.ezScrum.web.action.v180;

import java.io.File;
import java.sql.SQLException;
import java.util.Calendar;
import java.util.Collections;
import java.util.Date;

import ntut.csie.ezScrum.dao.AccountDao;
import ntut.csie.ezScrum.dao.enums.RoleEnum;
import ntut.csie.ezScrum.dao.vo.AccountObject;
import ntut.csie.ezScrum.dao.vo.ProjectObject;
import ntut.csie.ezScrum.dao.vo.SprintObject;
import ntut.csie.ezScrum.dao.vo.StoryObject;
import ntut.csie.ezScrum.dao.vo.TagObject;
import ntut.csie.ezScrum.dao.vo.TaskObject;
import ntut.csie.ezScrum.issue.sql.service.core.Configuration;
import ntut.csie.ezScrum.pic.core.IUserSession;
import ntut.csie.ezScrum.pic.internal.UserSession;
import ntut.csie.ezScrum.test.CreateData.InitialSQL;
import ntut.csie.ezScrum.web.dataInfo.ProjectInfo;
import ntut.csie.ezScrum.web.mapper.ProjectMapper;
import servletunit.struts.MockStrutsTestCase;

/**
 * Shared base class for v1.8.0 backend Action-level integration tests.
 * Uses real MySQL (unit_test DB via Configuration testMode) and Struts MockStrutsTestCase,
 * initializing schema once per JVM and truncating all tables between tests for fast isolation.
 */
public abstract class AbstractV180ActionIntegrationTest extends MockStrutsTestCase {

	private static boolean sSchemaInitialized = false;

	protected Configuration mConfig;
	protected InitialSQL mInitialSql;

	public AbstractV180ActionIntegrationTest(String testName) {
		super(testName);
	}

	@Override
	protected void setUp() throws Exception {
		super.setUp();
		mConfig = new Configuration();
		mConfig.setTestMode(true);
		mConfig.save();

		mInitialSql = new InitialSQL(mConfig);
		if (!sSchemaInitialized) {
			mInitialSql.exe();
			sSchemaInitialized = true;
		} else {
			mInitialSql.clearAllData();
		}

		setContextDirectory(new File(mConfig.getBaseDirPath() + "/WebContent"));
		setServletConfigFile("/WEB-INF/struts-config.xml");
	}

	@Override
	protected void tearDown() throws Exception {
		if (mInitialSql != null) {
			mInitialSql.clearAllData();
		}
		if (mConfig != null) {
			mConfig.setTestMode(false);
			mConfig.save();
		}
		super.tearDown();
	}

	protected void resetRequestForNextAction(String actionPath) {
		clearRequestParameters();
		setRequestPathInfo(actionPath);
		response.reset();
	}

	protected ProjectObject createDbProject(String name, String displayName) {
		ProjectInfo info = new ProjectInfo();
		info.name = name;
		info.displayName = displayName;
		info.common = "Integration test project " + name;
		info.manager = "TestManager";
		info.attachFileSize = 2;
		ProjectMapper mapper = new ProjectMapper();
		long projectId = mapper.createProject(name, info);
		return ProjectObject.get(projectId);
	}

	protected AccountObject createDbAccount(String username, String nickName, String rawPassword, boolean enable) {
		AccountObject account = new AccountObject(username);
		account.setNickName(nickName)
				.setEmail(username + "@example.com")
				.setPassword(rawPassword)
				.setEnable(enable);
		account.save();
		return AccountDao.getInstance().get(username);
	}

	protected AccountObject createSystemAdmin(String username, String nickName, String rawPassword) {
		AccountObject admin = createDbAccount(username, nickName, rawPassword, true);
		admin.createSystemRole();
		return AccountDao.getInstance().get(username);
	}

	protected AccountObject createProjectMember(String username, String nickName, String rawPassword,
			ProjectObject project, RoleEnum role) {
		AccountObject member = createDbAccount(username, nickName, rawPassword, true);
		member.createProjectRole(project.getId(), role);
		return AccountDao.getInstance().get(username);
	}

	protected IUserSession loginSession(AccountObject account) {
		IUserSession session = new UserSession(account);
		request.getSession().setAttribute("UserSession", session);
		return session;
	}

	protected SprintObject createSprint(ProjectObject project, String goal, int startOffsetDays, int intervalWeeks) {
		Calendar start = Calendar.getInstance();
		start.set(Calendar.HOUR_OF_DAY, 0);
		start.set(Calendar.MINUTE, 0);
		start.set(Calendar.SECOND, 0);
		start.set(Calendar.MILLISECOND, 0);
		start.add(Calendar.DAY_OF_MONTH, startOffsetDays);

		Calendar end = (Calendar) start.clone();
		end.add(Calendar.DAY_OF_MONTH, intervalWeeks * 7 - 1);

		SprintObject sprint = new SprintObject(project.getId());
		sprint.setGoal(goal)
				.setInterval(intervalWeeks)
				.setMembers(3)
				.setAvailableHours(120)
				.setFocusFactor(100)
				.setStartDate(start.getTime())
				.setEndDate(end.getTime())
				.setDemoDate(end.getTime())
				.setDemoPlace("Room 1321")
				.setDailyInfo("Daily standup 10:00");
		sprint.save();
		return SprintObject.get(sprint.getId());
	}

	protected StoryObject createStory(ProjectObject project, Long sprintId, String name, int estimate,
			int importance, int value) {
		StoryObject story = new StoryObject();
		story.setProjectId(project.getId())
				.setName(name)
				.setEstimate(estimate)
				.setImportance(importance)
				.setValue(value)
				.setNotes("Notes for " + name)
				.setHowToDemo("Demo for " + name);
		if (sprintId != null) {
			story.setSprintId(sprintId);
		}
		story.save();
		return StoryObject.get(story.getId());
	}

	protected TaskObject createTask(ProjectObject project, StoryObject story, String name,
			double estimate, double remains, double actual) {
		TaskObject task = new TaskObject(project.getId());
		task.setName(name)
				.setEstimate(estimate)
				.setRemains(remains)
				.setActual(actual)
				.setNotes("Task notes for " + name)
				.setStoryId(story.getId());
		task.save();
		return TaskObject.get(task.getId());
	}

	protected TagObject createTag(ProjectObject project, String tagName) {
		TagObject tag = new TagObject();
		tag.setName(tagName).setProjectId(project.getId());
		tag.save();
		return tag;
	}

	protected void executeRawSql(String sql) throws SQLException {
		mInitialSql.insertDataToDB(Collections.singletonList(sql));
	}

	protected Date daysOffset(int offsetDays, int hourOfDay) {
		Calendar cal = Calendar.getInstance();
		cal.add(Calendar.DAY_OF_MONTH, offsetDays);
		cal.set(Calendar.HOUR_OF_DAY, hourOfDay);
		cal.set(Calendar.MINUTE, 0);
		cal.set(Calendar.SECOND, 0);
		cal.set(Calendar.MILLISECOND, 0);
		return cal.getTime();
	}
}
