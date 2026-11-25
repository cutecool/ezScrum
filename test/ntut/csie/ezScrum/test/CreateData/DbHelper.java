package ntut.csie.ezScrum.test.CreateData;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class DbHelper {
	private static Logger logger = LoggerFactory.getLogger(DbHelper.class);
	private final String connectionUrl;
	private final String dbName;
	private final String userId;
	private final String userPassword;
	
	private Connection connection = null;
	
	public DbHelper(String ip, String userId , String userPwd, String dbName) {
		this.connectionUrl = String.format("jdbc:mysql://%s", ip);
		this.userId = userId;
		this.userPassword = userPwd;
		this.dbName = dbName;
	}
	
	public Connection getConnectionWithDB() throws SQLException {
		DriverManager.registerDriver(new com.mysql.cj.jdbc.Driver());
		String url = String.format("%s/%s?useUnicode=true&characterEncoding=utf8&useSSL=false&allowPublicKeyRetrieval=true", connectionUrl, dbName);
		connection = DriverManager.getConnection(url, userId, userPassword);
	 	return connection;
	}
	
	public Connection getConnectionWithoutDB() throws SQLException {
		DriverManager.registerDriver(new com.mysql.cj.jdbc.Driver());
		String url = String.format("%s?useUnicode=true&characterEncoding=utf8&useSSL=false&allowPublicKeyRetrieval=true", connectionUrl);
		connection = DriverManager.getConnection(url, userId, userPassword);
	 	return connection;
	}
	
	public boolean doSQL(List<String> sqlList) throws SQLException {
		connection = getConnectionWithDB();
		
		boolean isSuccess = false;
		try (Statement statement = connection.createStatement();) {
			for (String sql : sqlList) {
				statement.execute(sql);
			}
		}
		return isSuccess;
	}
	
	public ResultSet doQuerySql(String sql) throws SQLException {
		connection = getConnectionWithDB();
		Statement statement = connection.createStatement();
		return statement.executeQuery(sql);
	}
	
	public boolean checkDbExist() throws SQLException {
		try {
			connection = getConnectionWithDB();
			if (connection != null)
				return true;
		} catch (SQLException ex) {
			String noDbErrorMsg = String.format("Unknown database '%s'", dbName);
			if (ex.getMessage().contains(noDbErrorMsg))
				return false;
		}
		
		throw new SQLException(String.format("Failed to create connection to '%s'", dbName));
	}
	
	public void createDatabase() throws SQLException {
		logger.info(">>> Database is not exist, start to create db [{}]...", dbName);

		try (Connection conn = getConnectionWithoutDB();
			 Statement stmt = conn.createStatement();) {
			stmt.executeUpdate(String.format("CREATE DATABASE %s", dbName));
			logger.info(">>> Database created successfully...");
		} catch (SQLException ex) {
			logger.error("Failed to create database [{}].", dbName);
			throw ex;
		}
	}
	
	public void dropDatabase() throws SQLException {
		logger.info(">>> Database is already exist, start to drop db [{}]...", dbName);
		
		try (Connection conn = getConnectionWithoutDB();
			 Statement stmt = conn.createStatement();) {
			stmt.executeUpdate(String.format("DROP DATABASE %s", dbName));
			logger.info(">>> Database droped successfully...");
		} catch (SQLException ex) {
			logger.error("Failed to drop database [{}].", dbName);
			throw ex;
		}
	}
}