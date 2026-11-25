package ntut.csie.ezScrum.test.CreateData;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.google.appengine.repackaged.com.google.common.base.Strings;

import ntut.csie.ezScrum.issue.sql.service.core.Configuration;

public class InitialSQL {
	private static Logger logger = LoggerFactory.getLogger(InitialSQL.class);
	private final Path tableSchemaSqlFile;
	private final Path functionsSqlFile;
	private final Configuration config;
	private DbHelper dbHelper = null;

	public InitialSQL(Configuration configuration) {
		config = configuration;
		tableSchemaSqlFile = Paths.get("TestData", "InitialData", "initial_bk.sql");
		functionsSqlFile = Paths.get("TestData", "InitialData", "initial_function.sql");
		dbHelper = new DbHelper(config.getServerUrl(), config.getDBAccount(), config.getDBPassword(), config.getDBName());
	}

	public void exe() {
		try {
			if (!dbHelper.checkDbExist()) {
				dbHelper.createDatabase();
			} else {
				dbHelper.dropDatabase();
				dbHelper.createDatabase();
			}
			
			initialTable();
			initialFunction();
			
		} catch (Exception ex) {
			logger.error("Failed to execute InitialSQL. ex: {}", ex.getMessage(), ex);
		}
		
		logger.error(">>> Finished to execute InitialSQL.");
	}
	
	private void initialTable() throws SQLException, IOException {
		logger.info(">>>>>> Start to initial tables...");
		logger.info(">>>>>> Import sql file: {}", tableSchemaSqlFile);
		List<String> sqlStats = Files.readAllLines(tableSchemaSqlFile)
									.stream()
									.filter(sql -> !Strings.isNullOrEmpty(sql))
									.collect(Collectors.toList());
		
		dbHelper.doSQL(sqlStats);
	}
	
	private void initialFunction() throws SQLException, IOException {
		logger.info(">>>>>> Start to initial functions...");
		logger.info(">>>>>> Import sql file: {}", functionsSqlFile);
		List<String> sqlStats = Files.readAllLines(functionsSqlFile)
									.stream()
									.filter(sql -> !Strings.isNullOrEmpty(sql))
									.collect(Collectors.toList());
		
		dbHelper.doSQL(sqlStats);
	}
	
	public void clearAllData() throws SQLException {
		logger.info(">>> Start to clear project data...");
		List<String> sqlStats = Arrays.asList(
				"TRUNCATE `account`;",
				"TRUNCATE `attach_file`;",
				"TRUNCATE `history`;",
				"TRUNCATE `issue_partner_relation`;",
				"TRUNCATE `project_role`;",
				"TRUNCATE `project`;",
				"TRUNCATE `release`;",
				"TRUNCATE `release_tl_sprint`;",
				"TRUNCATE `retrospective`;",
				"TRUNCATE `scrum_role`;",
				"TRUNCATE `sprint`;",
				"TRUNCATE `story`;",
				"TRUNCATE `story_tag_relation`;",
				"TRUNCATE `tag`;",
				"TRUNCATE `task`;",
				"TRUNCATE `unplanned`;",
				"TRUNCATE `token`;",
				"TRUNCATE `system`;",
				"TRUNCATE `sequence`;");
		dbHelper.doSQL(sqlStats);
	}
	
	public ResultSet doSqlQuery(String querySql) throws SQLException {
		return dbHelper.doQuerySql(querySql);
	}
	
	public void insertDataToDB(List<String> sqlStats) throws SQLException {
		dbHelper.doSQL(sqlStats);
	}
	
	public void createProjectData() throws SQLException {
		List<String> sqlStats = 
		Arrays.asList(
				"INSERT INTO `project` VALUES(1, 'TEST_PROJECT_1', 'TEST_COMMON_1', 'TEST_MANAGER', 2, 1650806920883, 1650806920883);",
				"INSERT INTO `project` VALUES(2, 'TEST_PROJECT_2', 'TEST_COMMON_2', 'TEST_MANAGER', 2, 1650806920884, 1650806920884);",
				"INSERT INTO `project` VALUES(3, 'TEST_PROJECT_3', 'TEST_COMMON_3', 'TEST_MANAGER', 2, 1650806920885, 1650806920885);",
				"INSERT INTO `sequence` VALUES(1, 0, 0, 0, 0, 1);");
		dbHelper.doSQL(sqlStats);
	}
	
	public void createProjectRoleData() throws SQLException {
		List<String> sqlStats = 
		Arrays.asList(
				"INSERT INTO `project_role` VALUES(1, 2, 2, 4, 1650806920883, 1650806920883);",
				"INSERT INTO `project_role` VALUES(2, 2, 3, 5, 1650806920884, 1650806920884);",
				"INSERT INTO `project_role` VALUES(3, 3, 2, 2, 1650806920885, 1650806920885);");
		dbHelper.doSQL(sqlStats);
	}
	
	public void createSystemData() throws SQLException {
		List<String> sqlStats = 
		Arrays.asList(
				"INSERT INTO `system` VALUES(1, 2, 'user');",
				"INSERT INTO `system` VALUES(2, 3, 'admin,user');",
				"INSERT INTO `system` VALUES(3, 4, 'user');");
		dbHelper.doSQL(sqlStats);
	}
	
	public void createAccountData() throws SQLException {
		List<String> sqlStats = 
		Arrays.asList(
				"INSERT INTO `account` VALUES(1, 'TEST_ACCOUNT_1', 'ACCOUNT1', 'TEST1@test.com', '123', 1, 1650806920883, 1650806920883);",
				"INSERT INTO `account` VALUES(2, 'TEST_ACCOUNT_2', 'ACCOUNT2', 'TEST2@test.com', '123', 0, 1650806920884, 1650806920884);",
				"INSERT INTO `account` VALUES(3, 'TEST_ACCOUNT_3', 'ACCOUNT3', 'TEST3@test.com', '123', 1, 1650806920885, 1650806920885);");
		dbHelper.doSQL(sqlStats);
	}
	
	public void createReleaseData() throws SQLException {
		List<String> sqlStats = 
		Arrays.asList(
				"INSERT INTO `release` VALUES(1, 111, 'TEST_RELEASE_1', 'TEST_DESC_1', '2022-05-01 00:00:00', '2023-05-01 00:00:00', 1, 1650806920883, 1650806920883);",
				"INSERT INTO `release` VALUES(2, 222, 'TEST_RELEASE_2', 'TEST_DESC_2', '2022-05-02 00:00:00', '2023-05-02 00:00:00', 2, 1650806920884, 1650806920884);",
				"INSERT INTO `release` VALUES(3, 333, 'TEST_RELEASE_3', 'TEST_DESC_3', '2022-05-03 00:00:00', '2023-05-03 00:00:00', 1, 1650806920885, 1650806920885);");
		dbHelper.doSQL(sqlStats);
	}
	
	public void createSprintData() throws SQLException {
		List<String> sqlStats = 
		Arrays.asList(
				"INSERT INTO `sprint` VALUES(1, 111, 'TEST_SPRINT_1', 2, 5, 150, 60, '2022-05-01 00:00:00', '2022-05-14 00:00:00', '2022-05-13 09:00:00', 'Room 111', 'DAILY INFO', 1, 1650806920883, 1650806920883);",
				"INSERT INTO `sprint` VALUES(2, 222, 'TEST_SPRINT_2', 3, 6, 200, 70, '2022-05-15 00:00:00', '2022-06-04 00:00:00', '2022-06-13 09:00:00', 'Room 222', 'DAILY INFO', 2, 1650806920884, 1650806920884);",
				"INSERT INTO `sprint` VALUES(3, 333, 'TEST_SPRINT_3', 4, 7, 300, 80, '2022-06-05 00:00:00', '2022-07-02 00:00:00', '2022-07-01 09:00:00', 'Room 333', 'DAILY INFO', 1, 1650806920885, 1650806920885);");
		dbHelper.doSQL(sqlStats);
	}
	
	public void create9SprintData() throws SQLException {
		List<String> sqlStats = 
		Arrays.asList(
				"INSERT INTO `sprint` VALUES(1, 111, 'TEST_SPRINT_1', 2, 10, 200, 60, '2021-05-01 00:00:00', '2021-05-14 00:00:00', '2021-05-13 09:00:00', 'Room 111', 'DAILY INFO', 1, 1650806920883, 1650806920883);",
				"INSERT INTO `sprint` VALUES(2, 222, 'TEST_SPRINT_2', 2, 10, 200, 70, '2021-05-15 00:00:00', '2021-05-30 00:00:00', '2021-05-29 09:00:00', 'Room 222', 'DAILY INFO', 1, 1650806920884, 1650806920884);",
				"INSERT INTO `sprint` VALUES(3, 333, 'TEST_SPRINT_3', 2, 10, 200, 60, '2021-06-01 00:00:00', '2021-06-14 00:00:00', '2021-06-13 09:00:00', 'Room 111', 'DAILY INFO', 1, 1650806920885, 1650806920885);",
				"INSERT INTO `sprint` VALUES(4, 444, 'TEST_SPRINT_4', 2, 10, 200, 70, '2021-06-15 00:00:00', '2021-06-30 00:00:00', '2021-06-29 09:00:00', 'Room 222', 'DAILY INFO', 1, 1650806920886, 1650806920886);",
				"INSERT INTO `sprint` VALUES(5, 555, 'TEST_SPRINT_5', 2, 10, 200, 60, '2021-07-01 00:00:00', '2021-07-14 00:00:00', '2021-07-13 09:00:00', 'Room 111', 'DAILY INFO', 1, 1650806920887, 1650806920887);",
				"INSERT INTO `sprint` VALUES(6, 666, 'TEST_SPRINT_6', 2, 10, 200, 70, '2021-07-15 00:00:00', '2021-07-30 00:00:00', '2021-07-29 09:00:00', 'Room 222', 'DAILY INFO', 1, 1650806920888, 1650806920888);",
				"INSERT INTO `sprint` VALUES(7, 777, 'TEST_SPRINT_7', 2, 10, 200, 60, '2021-08-01 00:00:00', '2021-08-14 00:00:00', '2021-08-13 09:00:00', 'Room 111', 'DAILY INFO', 1, 1650806920889, 1650806920889);",
				"INSERT INTO `sprint` VALUES(8, 888, 'TEST_SPRINT_8', 2, 10, 200, 70, '2021-08-15 00:00:00', '2021-08-30 00:00:00', '2021-08-29 09:00:00', 'Room 222', 'DAILY INFO', 1, 1650806920890, 1650806920890);",
				"INSERT INTO `sprint` VALUES(9, 999, 'TEST_SPRINT_9', 2, 10, 200, 70, '2021-09-15 00:00:00', '2021-09-30 00:00:00', '2021-09-29 09:00:00', 'Room 222', 'DAILY INFO', 1, 1650806920891, 1650806920891);");
		dbHelper.doSQL(sqlStats);
	}
	
	public void createStoryData() throws SQLException {
		List<String> sqlStats = 
		Arrays.asList(
				"INSERT INTO `story` VALUES(1, 111, 'TEST_STORY_1', 5, 99, 80, 0, 'TEST_NOTE', 'TEST_DEMO', 1, '1', 1650806920883, 1650806920883);",
				"INSERT INTO `story` VALUES(2, 222, 'TEST_STORY_2', 8, 98, 80, 0, 'TEST_NOTE', 'TEST_DEMO', 2, null, 1650806920884, 1650806920884);",
				"INSERT INTO `story` VALUES(3, 333, 'TEST_STORY_3', 13, 97, 80, 1, 'TEST_NOTE', 'TEST_DEMO', 1, '2', 1650806920885, 1650806920885);");
		dbHelper.doSQL(sqlStats);
	}
	
	public void create9StoryData() throws SQLException {
		List<String> sqlStats = 
		Arrays.asList(
				"INSERT INTO `story` VALUES(1, 1, 'TEST_STORY_1', 5, 99, 80, 0, 'TEST_NOTE', 'TEST_DEMO', 1, 1, 1650806920883, 1650806920883);",
				"INSERT INTO `story` VALUES(2, 2, 'TEST_STORY_2', 8, 98, 80, 0, 'TEST_NOTE', 'TEST_DEMO', 1, null, 1650806920884, 1650806920884);",
				"INSERT INTO `story` VALUES(3, 3, 'TEST_STORY_3', 13, 97, 80, 1, 'TEST_NOTE', 'TEST_DEMO', 1, 1, 1650806920885, 1650806920885);",
				"INSERT INTO `story` VALUES(4, 1, 'TEST_STORY_4', 5, 99, 80, 0, 'TEST_NOTE', 'TEST_DEMO', 2, 2, 1650806920883, 1650806920883);",
				"INSERT INTO `story` VALUES(5, 2, 'TEST_STORY_5', 8, 98, 80, 0, 'TEST_NOTE', 'TEST_DEMO', 2, 2, 1650806920884, 1650806920884);",
				"INSERT INTO `story` VALUES(6, 3, 'TEST_STORY_6', 13, 97, 80, 1, 'TEST_NOTE', 'TEST_DEMO', 2, 2, 1650806920885, 1650806920885);",
				"INSERT INTO `story` VALUES(7, 4, 'TEST_STORY_7', 5, 99, 80, 0, 'TEST_NOTE', 'TEST_DEMO', 1, 3, 1650806920883, 1650806920883);",
				"INSERT INTO `story` VALUES(8, 5, 'TEST_STORY_8', 8, 98, 80, 0, 'TEST_NOTE', 'TEST_DEMO', 1, null, 1650806920884, 1650806920884);",
				"INSERT INTO `story` VALUES(9, 6, 'TEST_STORY_9', 13, 97, 80, 1, 'TEST_NOTE', 'TEST_DEMO', 1, 1, 1650806920885, 1650806920885);");
		dbHelper.doSQL(sqlStats);
	}
	
	public void createTaskData() throws SQLException {
		List<String> sqlStats = 
		Arrays.asList(
				"INSERT INTO `task` VALUES(1, 111, 'TEST_TASK_1', 123, 13, 3, 1, 'TEST_NOTE', 50, 1, '1', 1650806920883, 1650806920883);",
				"INSERT INTO `task` VALUES(2, 222, 'TEST_TASK_2', 234, 15, 5, 3, 'TEST_NOTE', 70, 2, null, 1650806920884, 1650806920884);",
				"INSERT INTO `task` VALUES(3, 333, 'TEST_TASK_3', 345, 18, 8, 5, 'TEST_NOTE', 90, 1, '2', 1650806920885, 1650806920885);");
		dbHelper.doSQL(sqlStats);
	}
	
	public void create9TaskData() throws SQLException {
		List<String> sqlStats = 
		Arrays.asList(
				"INSERT INTO `task` VALUES(1, 1, 'TEST_TASK_1', 123, 5, 1, 1, 'TEST_NOTE', 50, 1, 1, 1650806920883, 1650806920883);",
				"INSERT INTO `task` VALUES(2, 2, 'TEST_TASK_2', 234, 8, 2, 3, 'TEST_NOTE', 70, 1, null, 1650806920884, 1650806920884);",
				"INSERT INTO `task` VALUES(3, 3, 'TEST_TASK_3', 345, 13, 3, 5, 'TEST_NOTE', 90, 1, 1, 1650806920885, 1650806920885);",
				"INSERT INTO `task` VALUES(4, 1, 'TEST_TASK_4', 123, 5, 1, 1, 'TEST_NOTE', 50, 2, 3, 1650806920883, 1650806920883);",
				"INSERT INTO `task` VALUES(5, 2, 'TEST_TASK_5', 234, 8, 2, 3, 'TEST_NOTE', 70, 2, 3, 1650806920884, 1650806920884);",
				"INSERT INTO `task` VALUES(6, 3, 'TEST_TASK_6', 345, 13, 3, 5, 'TEST_NOTE', 90, 2, 3, 1650806920885, 1650806920885);",
				"INSERT INTO `task` VALUES(7, 4, 'TEST_TASK_7', 123, 5, 1, 1, 'TEST_NOTE', 50, 1, 2, 1650806920883, 1650806920883);",
				"INSERT INTO `task` VALUES(8, 5, 'TEST_TASK_8', 234, 8, 2, 3, 'TEST_NOTE', 70, 1, null, 1650806920884, 1650806920884);",
				"INSERT INTO `task` VALUES(9, 6, 'TEST_TASK_9', 345, 13, 3, 5, 'TEST_NOTE', 90, 1, 1, 1650806920885, 1650806920885);");
		dbHelper.doSQL(sqlStats);
	}
	
	public void createIssuePartnersData() throws SQLException {
		List<String> sqlStats = 
		Arrays.asList(
				"INSERT INTO `issue_partner_relation` VALUES(1, 1, 111, 1, 1);",
				"INSERT INTO `issue_partner_relation` VALUES(2, 1, 111, 1, 2);",
				"INSERT INTO `issue_partner_relation` VALUES(3, 2, 222, 2, 3);",
				"INSERT INTO `issue_partner_relation` VALUES(4, 1, 333, 1, 1);",
				"INSERT INTO `issue_partner_relation` VALUES(5, 1, 444, 2, 4);",
				"INSERT INTO `issue_partner_relation` VALUES(6, 1, 444, 2, 3);",
				"INSERT INTO `issue_partner_relation` VALUES(7, 2, 555, 3, 2);",
				"INSERT INTO `issue_partner_relation` VALUES(8, 1, 666, 4, 1);");
		dbHelper.doSQL(sqlStats);
	}
	
	public void createAttachFileData() throws SQLException {
		List<String> sqlStats = 
		Arrays.asList(
				"INSERT INTO `attach_file` VALUES(1, 1, 111, 1, 'test1.txt', 'THIS_IS_ENCODING_FILE_NAME1', 5, 'text/plain', '123', 1656601087768);",
				"INSERT INTO `attach_file` VALUES(2, 1, 111, 1, 'test2.txt', 'THIS_IS_ENCODING_FILE_NAME2', 5, 'text/plain', '456', 1656601087769);",
				"INSERT INTO `attach_file` VALUES(3, 2, 333, 3, 'test3.txt', 'THIS_IS_ENCODING_FILE_NAME3', 5, 'text/plain', '789', 1656601087770);",
				"INSERT INTO `attach_file` VALUES(4, 1, 444, 1, 'test4.txt', 'THIS_IS_ENCODING_FILE_NAME4', 5, 'text/plain', '159', 1656601087771);");
		dbHelper.doSQL(sqlStats);
	}
	
	public void createRetrospectiveData() throws SQLException {
		List<String> sqlStats = 
		Arrays.asList(
				"INSERT INTO `retrospective` VALUES(1, 111, 'RETROSPECTIVE_1', 'TEST_DESC', 'Good', 'new', 1, 1, 1650806920883, 1650806920883);",
				"INSERT INTO `retrospective` VALUES(2, 222, 'RETROSPECTIVE_2', 'TEST_DESC', 'Good', 'closed', 1, 1, 1650806920884, 1650806920884);",
				"INSERT INTO `retrospective` VALUES(3, 333, 'RETROSPECTIVE_3', 'TEST_DESC', 'Improvement', 'resolved', 2, 2, 1650806920885, 1650806920885);");
		dbHelper.doSQL(sqlStats);
	}
	
	public void createUnplannedData() throws SQLException {
		List<String> sqlStats = 
		Arrays.asList(
				"INSERT INTO `unplanned` VALUES(1, 111, 'UNPLANNED_1', 1, 8, 8, 'TEST_NOTE', 'STATUS_UNCHECK', 1, 1, 1650806920883, 1650806920883);",
				"INSERT INTO `unplanned` VALUES(2, 222, 'UNPLANNED_2', 2, 5, 5, 'TEST_NOTE', 'STATUS_CHECK', 1, 1, 1650806920884, 1650806920884);",
				"INSERT INTO `unplanned` VALUES(3, 333, 'UNPLANNED_3', 1, 3, 3, 'TEST_NOTE', 'STATUS_DONE', 2, 2, 1650806920885, 1650806920885);");
		dbHelper.doSQL(sqlStats);
	}
	
	public void create9UnplannedData() throws SQLException {
		List<String> sqlStats = 
		Arrays.asList(
				"INSERT INTO `unplanned` VALUES(1, 1, 'UNPLANNED_1', 123, 5, 1, 'TEST_NOTE', 'STATUS_UNCHECK', 1, 1, 1650806920883, 1650806920883);",
				"INSERT INTO `unplanned` VALUES(2, 2, 'UNPLANNED_2', 234, 8, 2, 'TEST_NOTE', 'STATUS_CHECK', 1, -1, 1650806920884, 1650806920884);",
				"INSERT INTO `unplanned` VALUES(3, 3, 'UNPLANNED_3', 345, 13, 3, 'TEST_NOTE', 'STATUS_DONE', 1, 1, 1650806920885, 1650806920885);",
				"INSERT INTO `unplanned` VALUES(4, 1, 'UNPLANNED_4', 123, 5, 1, 'TEST_NOTE', 'STATUS_UNCHECK', 2, 3, 1650806920883, 1650806920883);",
				"INSERT INTO `unplanned` VALUES(5, 2, 'UNPLANNED_5', 234, 8, 2, 'TEST_NOTE', 'STATUS_CHECK', 2, 3, 1650806920884, 1650806920884);",
				"INSERT INTO `unplanned` VALUES(6, 3, 'UNPLANNED_6', 345, 13, 3, 'TEST_NOTE', 'STATUS_DONE', 2, 3, 1650806920885, 1650806920885);",
				"INSERT INTO `unplanned` VALUES(7, 4, 'UNPLANNED_7', 123, 5, 1, 'TEST_NOTE', 'STATUS_UNCHECK', 1, 2, 1650806920883, 1650806920883);",
				"INSERT INTO `unplanned` VALUES(8, 5, 'UNPLANNED_8', 234, 8, 2, 'TEST_NOTE', 'STATUS_CHECK', 1, -1, 1650806920884, 1650806920884);",
				"INSERT INTO `unplanned` VALUES(9, 6, 'UNPLANNED_9', 345, 13, 3, 'TEST_NOTE', 'STATUS_DONE', 1, 1, 1650806920885, 1650806920885);");
		dbHelper.doSQL(sqlStats);
	}
	
	public void createTagData() throws SQLException {
		List<String> sqlStats = 
		Arrays.asList(
				"INSERT INTO `tag` VALUES(1, 111, 'TEST_TAG_1', 1, 1650806920883, 1650806920883);",
				"INSERT INTO `tag` VALUES(2, 222, 'TEST_TAG_2', 2, 1650806920884, 1650806920884);",
				"INSERT INTO `tag` VALUES(3, 333, 'TEST_TAG_3', 1, 1650806920885, 1650806920885);");
		dbHelper.doSQL(sqlStats);
	}
	
	public void create9TagData() throws SQLException {
		List<String> sqlStats = 
		Arrays.asList(
				"INSERT INTO `tag` VALUES(1, 111, 'TEST_TAG_1', 1, 1650806920883, 1650806920883);",
				"INSERT INTO `tag` VALUES(2, 222, 'TEST_TAG_2', 2, 1650806920884, 1650806920884);",
				"INSERT INTO `tag` VALUES(3, 333, 'TEST_TAG_3', 1, 1650806920885, 1650806920885);",
				"INSERT INTO `tag` VALUES(4, 444, 'TEST_TAG_4', 1, 1650806920886, 1650806920886);",
				"INSERT INTO `tag` VALUES(5, 555, 'TEST_TAG_5', 2, 1650806920887, 1650806920887);",
				"INSERT INTO `tag` VALUES(6, 666, 'TEST_TAG_6', 1, 1650806920888, 1650806920888);",
				"INSERT INTO `tag` VALUES(7, 777, 'TEST_TAG_7', 1, 1650806920889, 1650806920889);",
				"INSERT INTO `tag` VALUES(8, 888, 'TEST_TAG_8', 2, 1650806920880, 1650806920880);",
				"INSERT INTO `tag` VALUES(9, 999, 'TEST_TAG_9', 1, 1650806920881, 1650806920881);");
		dbHelper.doSQL(sqlStats);
	}
	
	public void createStoryTagRelationData() throws SQLException {
		List<String> sqlStats = 
		Arrays.asList(
				"INSERT INTO `story_tag_relation` VALUES(1, 1, 111, 1);",
				"INSERT INTO `story_tag_relation` VALUES(2, 2, 222, 2);",
				"INSERT INTO `story_tag_relation` VALUES(3, 3, 333, 1);",
				"INSERT INTO `story_tag_relation` VALUES(4, 4, 333, 1);",
				"INSERT INTO `story_tag_relation` VALUES(5, 3, 444, 1);",
				"INSERT INTO `story_tag_relation` VALUES(6, 4, 444, 1);",
				"INSERT INTO `story_tag_relation` VALUES(7, 5, 555, 2);",
				"INSERT INTO `story_tag_relation` VALUES(8, 6, 222, 2);");
		dbHelper.doSQL(sqlStats);
	}
	
	public void createTokenData() throws SQLException {
		List<String> sqlStats = 
		Arrays.asList(
				"INSERT INTO `token` VALUES(1, 11, 'PUBLIC_KEY', 'PRIVATE_KEY', 'PLATFORM', 1650806920883, 1650806920883);",
				"INSERT INTO `token` VALUES(2, 22, 'PUBLIC_KEY', 'PRIVATE_KEY', 'PLATFORM', 1650806920884, 1650806920884);",
				"INSERT INTO `token` VALUES(3, 33, 'PUBLIC_KEY', 'PRIVATE_KEY', 'PLATFORM', 1650806920885, 1650806920885);",
				"INSERT INTO `token` VALUES(4, 22, 'PUBLIC_KEY', 'PRIVATE_KEY', 'PLATFORM2', 1650806920886, 1650806920886);");
		dbHelper.doSQL(sqlStats);
	}
	
	public void createHistoryData() throws SQLException {
		List<String> sqlStats =
		Arrays.asList(
				"INSERT INTO `history` VALUES(1, 11, 1, 51, null, 1, 123, 1650806920883);",
				"INSERT INTO `history` VALUES(2, 11, 1, 2, '13', 1, 123, 1650806920884);",
				"INSERT INTO `history` VALUES(3, 11, 1, 4, '13', 1, 123, 1650806920885);",
				"INSERT INTO `history` VALUES(4, 12, 2, 50, null, 1, 124, 1650806920883);",
				"INSERT INTO `history` VALUES(5, 12, 2, 1, 'Test', 1, 124, 1650806920884);",
				"INSERT INTO `history` VALUES(6, 13, 3, 52, null, 1, 125, 1650806920885);");
		dbHelper.doSQL(sqlStats);
	}
}
