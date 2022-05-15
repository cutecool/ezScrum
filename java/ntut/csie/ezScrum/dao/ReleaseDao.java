package ntut.csie.ezScrum.dao;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import ntut.csie.ezScrum.dao.exception.DaoCheckException;
import ntut.csie.ezScrum.issue.sql.service.core.IQueryValueSet;
import ntut.csie.ezScrum.issue.sql.service.internal.MySQLQuerySet;
import ntut.csie.ezScrum.util.DateUtil;
import ntut.csie.ezScrum.web.dataObject.ReleaseObject;
import ntut.csie.ezScrum.web.databaseEnum.ReleaseFieldConsts;

public class ReleaseDao extends AbstractDao<ReleaseObject, ReleaseObject> {

	private static ReleaseDao sInstance = null;

	public static ReleaseDao getInstance() {
		if (sInstance == null) {
			sInstance = new ReleaseDao();
		}
		return sInstance;
	}

	@Override
	public long create(ReleaseObject release) throws DaoCheckException {
		long currentTime = System.currentTimeMillis();
		long releaseId = SequenceDao.getInstance().increaseReleaseId(release.getProjectId());

		IQueryValueSet valueSet = new MySQLQuerySet();
		valueSet.addTableName(ReleaseFieldConsts.TABLE_NAME);
		valueSet.addInsertValue(ReleaseFieldConsts.RELEASE_ID, releaseId);
		valueSet.addInsertValue(ReleaseFieldConsts.NAME, release.getName());
		valueSet.addInsertValue(ReleaseFieldConsts.DESCRIPTION, release.getDescription());
		valueSet.addInsertValue(ReleaseFieldConsts.START_DATE, release.getStartDateString());
		valueSet.addInsertValue(ReleaseFieldConsts.END_DATE, release.getEndDateString());
		valueSet.addInsertValue(ReleaseFieldConsts.PROJECT_ID, release.getProjectId());
		valueSet.addInsertValue(ReleaseFieldConsts.CREATE_TIME, currentTime);
		valueSet.addInsertValue(ReleaseFieldConsts.UPDATE_TIME, currentTime);

		String query = valueSet.getInsertQuery();
		return mControl.executeInsert(query);
	}

	@Override
	public ReleaseObject get(long id) throws DaoCheckException {
		IQueryValueSet valueSet = new MySQLQuerySet();
		valueSet.addTableName(ReleaseFieldConsts.TABLE_NAME);
		valueSet.addEqualCondition(ReleaseFieldConsts.ID, id);

		String query = valueSet.getSelectQuery();
		ReleaseObject release = null;
		try (ResultSet result = mControl.executeQuery(query)) {
			if (result.next()) {
				release = convert(result);
			}
		} catch (SQLException ex) {
			throw new DaoCheckException(ex);
		}
		return release;
	}

	@Override
	public boolean update(ReleaseObject release) {
		long updateTime = System.currentTimeMillis();
		IQueryValueSet valueSet = new MySQLQuerySet();
		valueSet.addTableName(ReleaseFieldConsts.TABLE_NAME);
		valueSet.addInsertValue(ReleaseFieldConsts.NAME, release.getName());
		valueSet.addInsertValue(ReleaseFieldConsts.DESCRIPTION, release.getDescription());
		valueSet.addInsertValue(ReleaseFieldConsts.START_DATE, release.getStartDateString());
		valueSet.addInsertValue(ReleaseFieldConsts.END_DATE, release.getEndDateString());
		valueSet.addInsertValue(ReleaseFieldConsts.UPDATE_TIME, updateTime);
		valueSet.addEqualCondition(ReleaseFieldConsts.ID, release.getId());
		String query = valueSet.getUpdateQuery();
		
		return mControl.executeUpdate(query);
	}

	@Override
	public boolean delete(long id) {
		IQueryValueSet valueSet = new MySQLQuerySet();
		valueSet.addTableName(ReleaseFieldConsts.TABLE_NAME);
		valueSet.addEqualCondition(ReleaseFieldConsts.ID, id);
		String query = valueSet.getDeleteQuery();
		
		return mControl.executeUpdate(query);
	}
	
	public List<ReleaseObject> getReleasesByProjectId(long projectId) throws DaoCheckException {
		IQueryValueSet valueSet = new MySQLQuerySet();
		valueSet.addTableName(ReleaseFieldConsts.TABLE_NAME);
		valueSet.addEqualCondition(ReleaseFieldConsts.PROJECT_ID, projectId);
		String query = valueSet.getSelectQuery();

		List<ReleaseObject> releases = new ArrayList<>();
		try (ResultSet result = mControl.executeQuery(query)) {
			while (result.next()) {
				releases.add(convert(result));
			}
		} catch (SQLException ex) {
			throw new DaoCheckException(ex);
		}
		return releases;
	}

	public static ReleaseObject convert(ResultSet result) throws SQLException {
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
}
