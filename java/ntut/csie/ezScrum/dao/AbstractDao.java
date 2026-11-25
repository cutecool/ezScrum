package ntut.csie.ezScrum.dao;

import java.math.BigInteger;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.Date;

import ntut.csie.ezScrum.dao.exception.DaoCheckException;
import ntut.csie.ezScrum.issue.sql.service.core.Configuration;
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
	protected Configuration mConfig;
	protected MySQLControl mControl;

	protected AbstractDao() {
		mConfig = new Configuration();
		mControl = new MySQLControl(mConfig);
		mControl.connect();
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
				result.close();
			} catch (SQLException e) {
				e.printStackTrace();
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