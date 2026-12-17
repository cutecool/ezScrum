package ntut.csie.ezScrum.issue.sql.service.tool.internal;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.ResultSetMetaData;
import java.sql.SQLException;
import java.sql.Statement;

import javax.sql.DataSource;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import ntut.csie.ezScrum.issue.sql.service.core.Configuration;
import ntut.csie.ezScrum.issue.sql.service.tool.ISQLControl;

public class MySQLControl implements ISQLControl {
	
	private static Logger logger = LoggerFactory.getLogger(MySQLControl.class);
	
	private static final String MYSQL_DRIVER = "com.mysql.cj.jdbc.Driver";

	String mHost;
	String mPort;
	String mDbName;
	String mUser;
	String mPassword;
	Configuration mConfig = null;

	Connection mConnection = null;
	private volatile DataSource mDataSource = null;

	String[] mKeys = new String[0];
	
	public MySQLControl(Configuration config) {
		mConfig = config;
		String serverUrl = config.getServerUrl();
		if (serverUrl != null && serverUrl.contains(":")) {
			int idx = serverUrl.lastIndexOf(':');
			mHost = serverUrl.substring(0, idx).trim();
			mPort = serverUrl.substring(idx + 1).trim();
		} else {
			mHost = serverUrl;
			mPort = "3306";
		}
		mUser = config.getDBAccount();
		mPassword = config.getDBPassword();
		mDbName = config.getDBName();
		loadDriver();
	}

	public MySQLControl(String host, String port, String dbName) {
		mHost = host;
		mPort = port;
		mDbName = dbName;
		loadDriver();
	}

	public void setUser(String user) {
		mUser = user;
	}

	public void setPassword(String password) {
		mPassword = password;
	}

	private DataSource getOrCreateDataSource() {
		if (mDataSource == null) {
			synchronized (this) {
				if (mDataSource == null) {
					mDataSource = ConnectionPoolManager.getInstance()
							.getConnectionPool(MYSQL_DRIVER, getURL(), mUser, mPassword);
				}
			}
		}
		return mDataSource;
	}

	/**
	 * Borrow a fresh Connection from the c3p0 pool.
	 * Callers MUST close the returned Connection (e.g. via try-with-resources) to return it to the pool.
	 */
	public Connection getPooledConnection() throws SQLException {
		try {
			return getOrCreateDataSource().getConnection();
		} catch (SQLException e) {
			logger.warn("Pooled connection checkout failed, recreating pool and retrying once: {}", e.getMessage());
			mDataSource = null;
			ConnectionPoolManager.getInstance().RemoveConnectionPool(getURL());
			return getOrCreateDataSource().getConnection();
		}
	}

	public void connect() {
		try {
			// 只有在Connection為null或者是Connection已經Close的情況下才進行Connection
			if (mConnection == null || mConnection.isClosed())
				mConnection = getPooledConnection();

		} catch (SQLException e) {
			logger.error("Failed to connect to MySQL: {}", e.getMessage(), e);
		}
	}
	
	public void reconnect() {
		try {
			mDataSource = null;
			ConnectionPoolManager.getInstance().RemoveConnectionPool(getURL());
			mConnection = getPooledConnection();
		} catch(SQLException e) {
			logger.error("Failed to reconnect to MySQL: {}", e.getMessage(), e);
		}
	}

	@Override
	public void connectToServer() {
		try {
			mConnection = DriverManager.getConnection(getServerURL(), mUser, mPassword);
		} catch (SQLException e) {
			logger.error("Failed to connect to MySQL server: {}", e.getMessage(), e);
		}
	}

	public String[] getKeys() {
		return mKeys;
	}

	private void setKeys(Statement statement, String query) throws SQLException {
		statement.execute(query, Statement.RETURN_GENERATED_KEYS);
		try (ResultSet keys = statement.getGeneratedKeys()) {
			if (keys.next()) {
				ResultSetMetaData metadata = keys.getMetaData();
				int columnCount = metadata.getColumnCount();
				mKeys = new String[columnCount];
				for (int i = 1; i <= columnCount; i++) {
					mKeys[i - 1] = keys.getString(i);
				}
			} else {
				mKeys = new String[0];
			}
		}
	}
	
	public Long executeInsert(String sql) {
		loggerQuerySql(sql);
		try (Connection conn = getPooledConnection();
				Statement statement = conn.createStatement()) {
			statement.executeUpdate(sql, Statement.RETURN_GENERATED_KEYS);
			try (ResultSet keys = statement.getGeneratedKeys()) {
				if (keys.next()) {
					return keys.getLong(1);
				}
			}
		} catch (SQLException ex) {
			logger.error("Fail to execute insert sql. ex: {}", ex.getMessage(), ex);
		}
		return 0L;
	}
 
	public boolean execute(String query) {
		return execute(query, false);
	}

	public boolean execute(String query, boolean returnKeys) {
		if (mConnection != null) {
			try (Statement statement = mConnection.createStatement()) {
				if (returnKeys) {
					setKeys(statement, query);
				} else {
					return statement.execute(query);
				}
			} catch (SQLException ex) {
				logger.error("Fail to execute sql. ex: {}", ex.getMessage(), ex);
			}
			return false;
		}
		try (Connection conn = getPooledConnection();
				Statement statement = conn.createStatement()) {
			if (returnKeys) {
				setKeys(statement, query);
			} else {
				return statement.execute(query);
			}
		} catch (SQLException ex) {
			logger.error("Fail to execute sql. ex: {}", ex.getMessage(), ex);
		}
		return false;
	}

	/**
	 * for insert, update, delete
	 */
	public boolean executeUpdate(String query) {
		return executeUpdate(query, false);
	}

	/**
	 * for insert, update, delete
	 */
	public boolean executeUpdate(String query, boolean returnKeys) {
		loggerQuerySql(query);
		
		try (Connection conn = getPooledConnection();
				Statement statement = conn.createStatement()) {
			if (returnKeys) {
				setKeys(statement, query);
			} else {
				return statement.executeUpdate(query) > 0;
			}
		} catch (SQLException e) {
			logger.error("Fail to execute update sql. ex: {}", e.getMessage(), e);
		}
		return false;
	}

	public ResultSet executeQuery(String query) {
		loggerQuerySql(query);
		
		if (mConnection == null) {
			connect();
		}
		// Test MySQL connection
		try (Statement statement = mConnection.createStatement()) {
			statement.execute("Select 1;");
		} catch (Exception e) {
			logger.error("Connection check failed, reconnecting: {}", e.getMessage());
			reconnect();
		}
		
		ResultSet result = null;
		try {
			Statement statement = mConnection.createStatement();
			result = statement.executeQuery(query);
		} catch (SQLException e) {
			logger.error("Fail to execute query sql. ex: {}", e.getMessage(), e);
			return null;
		}
		return result;
	}

	public void close() {
		try {
			if (mConnection != null && !mConnection.isClosed()) {
				mConnection.close();
			}
		} catch (SQLException e) {
			System.out.println(e.getMessage());
		}
	}

	private String getURL() {
		return "jdbc:mysql://" + mHost + ":" + mPort + "/" + mDbName
				+ "?useUnicode=true&characterEncoding=utf8&useSSL=false&allowPublicKeyRetrieval=true";
	}

	private String getServerURL() {
		return "jdbc:mysql://" + mHost + ":" + mPort
				+ "?useUnicode=true&characterEncoding=utf8&useSSL=false&allowPublicKeyRetrieval=true";
	}

	private void loadDriver() {
		try {
			Class.forName(MYSQL_DRIVER);
		} catch (Exception e) {
			System.out.println(e.getMessage());
		}
	}

	@Override
	public Connection getconnection() {
		return mConnection;
	}

	private void loggerQuerySql(String sql) {
//		if (logger.isTraceEnabled()) {
			logger.debug("query: {}", sql);
//		}
	}
}
