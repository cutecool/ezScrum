package ntut.csie.ezScrum.dao;

import java.math.BigInteger;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.util.Date;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import ntut.csie.ezScrum.dao.exception.DaoCheckException;
import ntut.csie.ezScrum.issue.sql.service.core.Configuration;
import ntut.csie.ezScrum.issue.sql.service.core.PreparedQuery;
import ntut.csie.ezScrum.issue.sql.service.tool.internal.MySQLControl;
import ntut.csie.ezScrum.util.DateUtil;

/**
 * The abstract base DAO class could be extended by any concrete DAO class.
 * 
 * @author samhuang 2014/12/18
 * 
 * @param <T>
 *            DAO Get 回來的資料型態 ex：TaskObject
 * @param <K>
 *            Add 時要傳入的資料型態 ex: HistoryObject, TaskInfo
 */
public abstract class AbstractDao<T, K> {
	private static final Logger baseLogger = LoggerFactory.getLogger(AbstractDao.class);

	protected Configuration mConfig;
	protected MySQLControl mControl;

	@FunctionalInterface
	protected interface ResultSetMapper<R> {
		R map(ResultSet rs) throws SQLException;
	}

	@FunctionalInterface
	protected interface PreparedStatementBinder {
		void bind(PreparedStatement ps) throws SQLException;
	}

	protected AbstractDao() {
		mConfig = new Configuration();
		mControl = new MySQLControl(mConfig);
	}

	/**
	 * Borrow a Connection from the connection pool.
	 * Callers must close it (e.g. try-with-resources) to return it to the pool.
	 */
	protected Connection getConnection() throws SQLException {
		return mControl.getPooledConnection();
	}

	protected <R> R executeQuery(String sql, ResultSetMapper<R> mapper) throws DaoCheckException {
		try (Connection conn = getConnection();
				Statement stmt = conn.createStatement();
				ResultSet rs = stmt.executeQuery(sql)) {
			return mapper.map(rs);
		} catch (SQLException ex) {
			throw new DaoCheckException(ex);
		}
	}

	protected <R> R executePreparedQuery(String sql, PreparedStatementBinder binder, ResultSetMapper<R> mapper)
			throws DaoCheckException {
		try (Connection conn = getConnection();
				PreparedStatement ps = conn.prepareStatement(sql)) {
			if (binder != null) {
				binder.bind(ps);
			}
			try (ResultSet rs = ps.executeQuery()) {
				return mapper.map(rs);
			}
		} catch (SQLException ex) {
			throw new DaoCheckException(ex);
		}
	}

	protected long executePreparedInsert(String sql, PreparedStatementBinder binder) throws DaoCheckException {
		try (Connection conn = getConnection();
				PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
			if (binder != null) {
				binder.bind(ps);
			}
			ps.executeUpdate();
			try (ResultSet keys = ps.getGeneratedKeys()) {
				if (keys.next()) {
					return keys.getLong(1);
				}
			}
			return 0L;
		} catch (SQLException ex) {
			throw new DaoCheckException(ex);
		}
	}

	protected boolean executePreparedUpdate(String sql, PreparedStatementBinder binder) throws DaoCheckException {
		try (Connection conn = getConnection();
				PreparedStatement ps = conn.prepareStatement(sql)) {
			if (binder != null) {
				binder.bind(ps);
			}
			return ps.executeUpdate() > 0;
		} catch (SQLException ex) {
			throw new DaoCheckException(ex);
		}
	}

	protected <R> R executeQuery(PreparedQuery query, ResultSetMapper<R> mapper) throws DaoCheckException {
		return executePreparedQuery(query.getSql(), query::bind, mapper);
	}

	protected long executeInsert(PreparedQuery query) throws DaoCheckException {
		return executePreparedInsert(query.getSql(), query::bind);
	}

	protected long executeInsertSafe(PreparedQuery query) {
		try {
			return executeInsert(query);
		} catch (DaoCheckException ex) {
			baseLogger.error("Failed to execute insert query: {}", query.getSql(), ex);
			return 0L;
		}
	}

	protected boolean executeUpdate(PreparedQuery query) throws DaoCheckException {
		return executePreparedUpdate(query.getSql(), query::bind);
	}

	protected boolean executeUpdateSafe(PreparedQuery query) {
		try {
			return executeUpdate(query);
		} catch (DaoCheckException ex) {
			baseLogger.error("Failed to execute update query: {}", query.getSql(), ex);
			return false;
		}
	}

	// create
	public abstract long create(K infoObject) throws DaoCheckException;

	// read
	public abstract T get(long id) throws DaoCheckException;

	// update
	public abstract boolean update(T dataObject) throws DaoCheckException;

	// delete
	public abstract boolean delete(long id) throws DaoCheckException;
	
	protected void closeResultSet(ResultSet result) {
		if (result != null) {
			try {
				Statement stmt = result.getStatement();
				result.close();
				if (stmt != null && !stmt.isClosed()) {
					stmt.close();
				}
			} catch (SQLException e) {
				baseLogger.warn("Failed to close ResultSet/Statement", e);
			}			
		}
	}
	
	protected Long toLong(BigInteger value) {
		if (value == null)
			return null;
		return value.longValue();
	}
	
	protected Date toDate(java.sql.Date dbDate) {
		return DateUtil.convertDBDateToJavaDate(dbDate);
	}

	protected Date toDate(Timestamp timestamp) {
		if (timestamp == null) {
			return null;
		}
		return new Date(timestamp.getTime());
	}
	
	protected String toDateString(Timestamp timestamp) {
		if (timestamp == null) {
			return "";
		}
		Date date = new Date(timestamp.getTime());
		return DateUtil.dateToString(date);
	}
}