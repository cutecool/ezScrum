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
				"INSERT INTO `project_role` VALUES(1, 2, 2, 3, 1650806920883, 1650806920883);",
				"INSERT INTO `project_role` VALUES(2, 2, 3, 5, 1650806920884, 1650806920884);",
				"INSERT INTO `project_role` VALUES(3, 3, 2, 1, 1650806920885, 1650806920885);");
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
}
