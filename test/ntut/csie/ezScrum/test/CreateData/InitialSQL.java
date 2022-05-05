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
	private final Path initSqlFile;		// local path for initial_bk.sql
	private final Configuration config;
	private DbHelper dbHelper = null;

	public InitialSQL(Configuration configuration) {
		config = configuration;
		initSqlFile = Paths.get("TestData", "InitialData", "initial_bk.sql");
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
			
		} catch (Exception ex) {
			logger.error("Failed to execute InitialSQL. ex: {}", ex.getMessage(), ex);
		}
		
		logger.error(">>> Finished to execute InitialSQL.");
	}
	
	private void initialTable() throws SQLException, IOException {
		logger.info(">>> Start to initial tables...");
		logger.info(">>> Import sql file: {}", initSqlFile);
		List<String> sqlStats = Files.readAllLines(initSqlFile)
									.stream()
									.filter(sql -> !Strings.isNullOrEmpty(sql))
									.collect(Collectors.toList());
		
		dbHelper.doSQL(sqlStats);
	}
	
	public void clearProjectData() throws SQLException {
		logger.info(">>> Start to clear project data...");
		List<String> sqlStats = Arrays.asList(
				"TRUNCATE `project`;",
				"TRUNCATE `scrum_role`;",
				"TRUNCATE `sequence`;");
		dbHelper.doSQL(sqlStats);
	}
	
	public void clearAccountData() throws SQLException {
		logger.info(">>> Start to clear project data...");
		List<String> sqlStats = Arrays.asList("TRUNCATE `account`;");
		dbHelper.doSQL(sqlStats);
	}
	
	public ResultSet doSqlQuery(String querySql) throws SQLException {
		return dbHelper.doQuerySql(querySql);
	}
	
	public void insertDataToDB(List<String> sqlStats) throws SQLException {
		dbHelper.doSQL(sqlStats);
	}
}
